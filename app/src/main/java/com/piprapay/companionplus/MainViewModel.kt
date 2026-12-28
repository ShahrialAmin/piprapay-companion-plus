package com.piprapay.companionplus

import android.app.Application
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.piprapay.companionplus.data.AppGraph
import com.piprapay.companionplus.data.AppStore
import com.piprapay.companionplus.data.KeystoreKeyProvider
import com.piprapay.companionplus.data.PipraPayApi
import com.piprapay.companionplus.data.QueuedSms
import com.piprapay.companionplus.data.appDataStore
import com.piprapay.companionplus.sync.SyncService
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
    ) : UiState
}

data class PairUi(val busy: Boolean = false, val error: String? = null)

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val store = AppStore(app.appDataStore, KeystoreKeyProvider.cipher)
    private val api = PipraPayApi()

    val uiState: StateFlow<UiState> = store.state
        .map { s ->
            if (s.hasToken && s.serverUrl != null)
                UiState.Paired(s.serverUrl, s.deviceName, s.whitelist, s.adminName, s.adminEmail, s.enabledSenders)
            else UiState.Unpaired
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val recentMessages: StateFlow<List<QueuedSms>> = AppGraph.database.smsDao().observeRecent()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _pairUi = MutableStateFlow(PairUi())
    val pairUi: StateFlow<PairUi> = _pairUi.asStateFlow()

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

    fun toggleSender(key: String, enabled: Boolean) = viewModelScope.launch {
        val current = store.enabledSenders()
        val whitelist = store.whitelist().orEmpty()
        val next = (current ?: whitelist.toSet()).toMutableSet()
        if (enabled) next.add(key) else next.remove(key)
        store.setEnabledSenders(next)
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
