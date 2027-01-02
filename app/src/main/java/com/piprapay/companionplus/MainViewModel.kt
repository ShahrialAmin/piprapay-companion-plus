package com.piprapay.companionplus

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.piprapay.companionplus.data.AppGraph
import com.piprapay.companionplus.data.AppLog
import com.piprapay.companionplus.data.AppStore
import com.piprapay.companionplus.data.KeystoreKeyProvider
import com.piprapay.companionplus.data.PipraPayApi
import com.piprapay.companionplus.data.QueuedSms
import com.piprapay.companionplus.data.SmsIngest
import com.piprapay.companionplus.data.appDataStore
import com.piprapay.companionplus.data.urlNeedsDeviceNetwork
import com.piprapay.companionplus.sync.SyncService
import com.piprapay.companionplus.sync.WhitelistRefresher
import com.piprapay.companionplus.ui.theme.ThemeMode
import com.piprapay.companionplus.work.BackfillWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState {
    data object Loading : UiState
    data object Unpaired : UiState
    data class Paired(
        val serverUrl: String,
        val deviceName: String,
        val whitelist: List<String>,
        val adminName: String,
        val adminEmail: String,
        val enabledSenders: Set<String>?,
        val captureEnabled: Boolean,
        val serverLastOk: Long,   // epoch millis of last successful server contact (0 = never)
        val serverLastTry: Long,  // epoch millis of last server contact attempt (0 = never)
        val serverFailKind: String, // "" | "device" | "server" — why the last contact failed
        val deviceOnline: Boolean,  // device has a network interface right now
    ) : UiState
}

data class PairUi(val busy: Boolean = false, val error: String? = null)

/**
 * Single owner of the Senders screen's transient refresh state.
 * Every finished refresh (success OR failure) bumps [eventId] so the UI can show
 * a snackbar even when the same message repeats.
 */
data class SendersUi(
    val busy: Boolean = false,
    val message: String? = null,
    val isError: Boolean = false,
    val eventId: Int = 0,
)

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val store = AppStore(app.appDataStore, KeystoreKeyProvider.cipher)
    private val api = PipraPayApi()

    val uiState: StateFlow<UiState> = store.state
        .map { s ->
            if (s.hasToken && s.serverUrl != null)
                UiState.Paired(
                    s.serverUrl, s.deviceName, s.whitelist, s.adminName, s.adminEmail,
                    s.enabledSenders, s.captureEnabled, s.serverLastOk, s.serverLastTry,
                    s.serverFailKind, s.deviceOnline,
                )
            else UiState.Unpaired
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val recentMessages: StateFlow<List<QueuedSms>> = AppGraph.database.smsDao().observeRecent()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _pairUi = MutableStateFlow(PairUi())
    val pairUi: StateFlow<PairUi> = _pairUi.asStateFlow()

    private val _sendersUi = MutableStateFlow(SendersUi())
    val sendersUi: StateFlow<SendersUi> = _sendersUi.asStateFlow()

    // Hot flow from DataStore: theme changes apply instantly, no restart needed.
    val themeMode: StateFlow<ThemeMode> = store.state
        .map { runCatching { ThemeMode.valueOf(it.themeMode) }.getOrDefault(ThemeMode.AUTO) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, ThemeMode.AUTO)

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch {
        store.setThemeMode(mode.name)
        AppLog.log("SETTINGS", "theme → ${mode.label}")
    }

    fun pair(urlInput: String, otpInput: String) {
        if (_pairUi.value.busy) return
        _pairUi.value = PairUi(busy = true, error = null)
        viewModelScope.launch {
            try {
                val (url, otp) = splitQrInput(urlInput, otpInput)
                val normalizedUrl = PipraPayApi.normalizeUrl(url)
                val deviceName = deviceName()
                val token = api.login(normalizedUrl, otp, deviceName)
                val senders = api.senders(normalizedUrl, token)
                store.save(normalizedUrl, token, senders, deviceName)
                store.recordServerContact(true)  // pairing succeeded — server is reachable
                store.setDeviceOnline(true)
                // Import the existing inbox so historical payments are captured too.
                androidx.work.WorkManager.getInstance(getApplication()).enqueueUniqueWork(
                    "inbox-backfill",
                    androidx.work.ExistingWorkPolicy.REPLACE,
                    androidx.work.OneTimeWorkRequestBuilder<BackfillWorker>().build(),
                )
                _pairUi.value = PairUi(busy = false)
            } catch (e: Exception) {
                _pairUi.value = PairUi(busy = false, error = e.message ?: "Pairing failed")
            }
        }
    }

    fun unpair() = viewModelScope.launch {
        store.clear()
        SyncService.stop(getApplication())
    }

    /**
     * Queues a composed test message through the real pipeline and returns a
     * human-readable outcome (or null = queued, will sync via worker).
     */
    suspend fun simulatePayment(sender: String, message: String): String? {
        val context = getApplication<Application>()
        return try {
            val queued = SmsIngest.store(context, sender, message, System.currentTimeMillis(), "1")
            if (queued) {
                SmsIngest.enqueueUpload(context)
                AppLog.log("SIMULATE", "test payment queued from $sender", AppLog.LEVEL_OK)
                "Queued — check Messages"
            } else {
                AppLog.log("SIMULATE", "not queued — duplicate SMS or capture switch off ($sender)", AppLog.LEVEL_ERROR)
                "Not queued — duplicate SMS or the capture switch is off"
            }
        } catch (e: Exception) {
            AppLog.log("SIMULATE", "failed: ${e.message}", AppLog.LEVEL_ERROR)
            "Failed: ${e.message}"
        }
    }

    /** Manual sync: kick the upload worker immediately (WorkManager KEEP — safe to spam). */
    fun syncNow() = viewModelScope.launch {
        SmsIngest.enqueueUpload(getApplication())
    }

    /** Re-queues every failed message so the worker retries them with fresh logic. */
    fun retryFailed() = viewModelScope.launch {
        val n = AppGraph.database.smsDao().retryAllFailed()
        AppLog.log("RETRY", "$n failed messages re-queued", AppLog.LEVEL_OK)
        if (n > 0) SmsIngest.enqueueUpload(getApplication())
    }

    /** Re-runs the inbox import; used by the manual "Import inbox" button. */
    fun importInbox() = viewModelScope.launch {
        val work = androidx.work.OneTimeWorkRequestBuilder<BackfillWorker>().build()
        androidx.work.WorkManager.getInstance(getApplication()).enqueueUniqueWork(
            "inbox-backfill",
            androidx.work.ExistingWorkPolicy.REPLACE,
            work,
        )
    }

    /**
     * Re-fetches the sender whitelist from the server (admin may have edited it).
     * Busy + error are owned by [sendersUi] so the Senders screen can show real
     * progress and surface failures instead of swallowing them.
     */
    fun refreshSenders() = viewModelScope.launch {
        if (_sendersUi.value.busy) return@launch
        _sendersUi.value = SendersUi(busy = true)
        fun result(message: String, isError: Boolean) {
            val id = _sendersUi.value.eventId + 1
            _sendersUi.value = SendersUi(message = message, isError = isError, eventId = id)
        }
        // Device has no network AND the server isn't loopback -> fail instantly
        // with visible feedback instead of waiting for OkHttp's connect timeout.
        // A localhost server stays reachable even with Wi-Fi/data off, so it is
        // always given a real attempt.
        val url = store.serverUrl()
        if (url != null && !deviceHasNetwork() && urlNeedsDeviceNetwork(url)) {
            AppLog.log("SENDERS", "refresh skipped — device offline", AppLog.LEVEL_ERROR)
            store.recordServerContact(false, deviceOffline = true)
            store.setDeviceOnline(false)
            result("No internet — can't reach the server", isError = true)
            return@launch
        }
        try {
            WhitelistRefresher.refresh()
            AppLog.log("SENDERS", "whitelist refreshed from server", AppLog.LEVEL_OK)
            result("Whitelist updated from server", isError = false)
        } catch (e: Exception) {
            AppLog.log("SENDERS", "refresh failed: ${e.message}", AppLog.LEVEL_ERROR)
            result(e.message?.ifBlank { null } ?: "Could not reach the server", isError = true)
        }
    }

    /** Called by the UI once a refresh result has been shown (snackbar dismissed). */
    fun clearSendersError() {
        val cur = _sendersUi.value
        if (cur.message != null) _sendersUi.value = cur.copy(message = null)
    }

    private var lastProbeAt = 0L

    /** True unless the device clearly has no network interface at all. */
    private fun deviceHasNetwork(): Boolean = runCatching {
        val cm = getApplication<Application>()
            .getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        cm.activeNetwork != null
    }.getOrDefault(true) // can't tell -> assume online and let HTTP decide

    /**
     * Immediate reachability probe — records whether the server is reachable right
     * now. Called whenever the app comes back to the foreground so the status dot
     * reflects reality instead of staying stale for up to 5 minutes. Throttled to
     * one probe per 30 s unless [force] (the Settings tooltip's "Check now").
     */
    fun probeServerNow(force: Boolean = false) = viewModelScope.launch {
        val now = System.currentTimeMillis()
        if (!force && now - lastProbeAt < 30_000) return@launch
        lastProbeAt = now
        val url = store.serverUrl() ?: return@launch
        val token = store.token() ?: return@launch
        val online = deviceHasNetwork()
        store.setDeviceOnline(online)
        // No network interface AND a non-loopback server -> certainly unreachable;
        // skip the doomed HTTP call. Loopback (localhost) servers are always probed.
        if (!online && urlNeedsDeviceNetwork(url)) {
            store.recordServerContact(false, deviceOffline = true)
            return@launch
        }
        val ok = runCatching { AppGraph.api.accountInformation(url, token) }.isSuccess
        store.recordServerContact(ok)
    }

    fun toggleSender(key: String, enabled: Boolean) = viewModelScope.launch {
        val current = store.enabledSenders()
        val whitelist = store.whitelist().orEmpty()
        val next = (current ?: whitelist.toSet()).toMutableSet()
        if (enabled) next.add(key) else next.remove(key)
        store.setEnabledSenders(next)
    }

    /** MASTER switch: capture + upload + heartbeat + foreground service, one toggle. */
    fun setSyncEnabled(enabled: Boolean) = viewModelScope.launch {
        store.setCaptureEnabled(enabled)
        AppLog.log("SETTINGS", "PipraPay sync ${if (enabled) "ON" else "OFF"}", AppLog.LEVEL_OK)
        if (enabled) SyncService.start(getApplication()) else SyncService.stop(getApplication())
    }

    /**
     * Admin's Connect-Device modal shows QR text as "baseUrl----otp".
     * Pasting that whole string into the OTP field also works.
     */
    private fun splitQrInput(urlIn: String, otpIn: String): Pair<String, String> =
        if (otpIn.contains("----")) {
            val parts = otpIn.split("----", limit = 2).map { it.trim() }
            (urlIn.trim().ifEmpty { parts.getOrNull(0).orEmpty() }) to parts.getOrNull(1).orEmpty()
        } else {
            urlIn.trim() to otpIn.trim()
        }

    private fun deviceName(): String = "${Build.MANUFACTURER} ${Build.MODEL}".trim()
}
