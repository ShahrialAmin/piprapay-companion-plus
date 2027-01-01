package com.piprapay.companionplus.sync

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.ConnectivityManager
import android.net.Network
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.piprapay.companionplus.R
import com.piprapay.companionplus.data.AppGraph
import com.piprapay.companionplus.data.AppLog
import com.piprapay.companionplus.data.SmsIngest
import com.piprapay.companionplus.data.urlNeedsDeviceNetwork
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Persistent dataSync foreground service (targetSdk 34: no 6-hour cap, and
 * BOOT_COMPLETED start is allowed). Keeps the process alive so the inbox
 * observer and SMS receiver are never evicted, and tightens the server
 * liveness cadence to 5 minutes (inside the 6-minute Connected window).
 */
class SyncService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var connectivityManager: ConnectivityManager? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    override fun onCreate() {
        super.onCreate()
        ensureChannel()
        startInForeground("Connecting…")
        AppLog.log("SERVICE", "started — payment sync active", AppLog.LEVEL_INFO)
        watchConnectivity()
    }

    /**
     * Real-time connectivity: the moment the device loses its network, mark the
     * server unreachable and update the notification — no waiting for the 5-minute
     * tick. When the network returns, probe and drain the queue immediately.
     */
    private fun watchConnectivity() {
        runCatching {
            val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val callback = object : ConnectivityManager.NetworkCallback() {
                override fun onLost(network: Network) {
                    scope.launch {
                        AppGraph.store.setDeviceOnline(false)
                        val url = AppGraph.store.serverUrl()
                        if (url != null && !urlNeedsDeviceNetwork(url)) {
                            // Loopback server (localhost/emulator host) — it may still be
                            // perfectly reachable without any network interface. Probe it.
                            probeAndRecord()
                        } else {
                            AppGraph.store.recordServerContact(false, deviceOffline = true)
                            updateNotification(false, deviceOffline = true)
                            AppLog.log("NETWORK", "device offline — payments will queue locally", AppLog.LEVEL_ERROR)
                        }
                    }
                }

                override fun onAvailable(network: Network) {
                    scope.launch {
                        AppGraph.store.setDeviceOnline(true)
                        probeAndRecord()
                        SmsIngest.enqueueUpload(this@SyncService)  // drain the queue right away
                    }
                }
            }
            cm.registerDefaultNetworkCallback(callback)
            connectivityManager = cm
            networkCallback = callback
        }.onFailure {
            AppLog.log("SERVICE", "connectivity monitor unavailable: ${it.message}", AppLog.LEVEL_INFO)
        }
    }

    private suspend fun probeAndRecord() {
        val store = AppGraph.store
        val url = store.serverUrl() ?: return
        val token = store.token() ?: return
        val ok = runCatching { AppGraph.api.accountInformation(url, token) }.isSuccess
        val deviceOffline = !ok && !hasDeviceNetwork() && urlNeedsDeviceNetwork(url)
        store.recordServerContact(ok, deviceOffline)
        updateNotification(ok, deviceOffline)
    }

    /** True unless the device clearly has no network interface at all. */
    private fun hasDeviceNetwork(): Boolean = runCatching {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        cm.activeNetwork != null
    }.getOrDefault(true) // can't tell -> assume online and let HTTP decide

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            scope.cancel()  // kill the 5-min heartbeat loop immediately
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            AppLog.log("SERVICE", "stopped — SMS reading off", AppLog.LEVEL_INFO)
            return START_NOT_STICKY
        }
        scope.launch {
            while (isActive) {
                tick()
                delay(5 * 60_000L)
            }
        }
        return START_STICKY
    }

    private suspend fun tick() {
        val store = AppGraph.store
        val url = store.serverUrl() ?: run { stopSelf(); return }
        val token = store.token() ?: run { stopSelf(); return }
        // Master switch: if the user turned SMS reading off, the service stops entirely.
        if (!store.captureEnabled()) { stopSelf(); return }
        var reachable = false
        try {
            val admin = AppGraph.api.accountInformation(url, token)
            store.saveAdmin(admin.fullname, admin.email)
            reachable = true
        } catch (_: Exception) { /* liveness is best-effort; WorkManager covers retries */ }
        val hasNet = hasDeviceNetwork()
        val deviceOffline = !reachable && !hasNet && urlNeedsDeviceNetwork(url)
        store.setDeviceOnline(hasNet)
        store.recordServerContact(reachable, deviceOffline)
        if (reachable) {
            // Auto-refresh the whitelist so admin edits show up without a manual refresh.
            // Failures here are routine while the server is flaky — log, never crash.
            runCatching { WhitelistRefresher.refresh() }
                .onFailure { AppLog.log("SENDERS", "auto-refresh failed: ${it.message}", AppLog.LEVEL_ERROR) }
        }
        SmsIngest.enqueueUpload(this)
        updateNotification(reachable, deviceOffline)
    }

    private fun updateNotification(reachable: Boolean, deviceOffline: Boolean = false) {
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(
            NOTIFICATION_ID,
            buildNotification(
                when {
                    reachable -> "Payment sync active"
                    deviceOffline -> "No internet — payments are queued"
                    else -> "Server unreachable — payments are queued"
                },
            ),
        )
    }

    private fun startInForeground(text: String) {
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            buildNotification(text),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
        )
    }

    private fun buildNotification(text: String): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentText(text)
            .setOngoing(true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()

    private fun ensureChannel() {
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Payment sync", NotificationManager.IMPORTANCE_LOW)
            )
        }
    }

    override fun onDestroy() {
        runCatching { networkCallback?.let { connectivityManager?.unregisterNetworkCallback(it) } }
        networkCallback = null
        connectivityManager = null
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "payment_sync"
        private const val NOTIFICATION_ID = 42
        const val ACTION_STOP = "com.piprapay.companionplus.STOP_SYNC"

        fun start(context: Context) {
            context.startForegroundService(Intent(context, SyncService::class.java))
        }

        fun stop(context: Context) {
            context.startService(
                Intent(context, SyncService::class.java).setAction(ACTION_STOP)
            )
        }
    }
}
