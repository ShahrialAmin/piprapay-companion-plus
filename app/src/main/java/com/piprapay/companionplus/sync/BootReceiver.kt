package com.piprapay.companionplus.sync

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.piprapay.companionplus.data.AppGraph
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Restores the persistent sync service after reboot (targetSdk 34 allows dataSync from BOOT_COMPLETED). */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in BOOT_ACTIONS) return
        val appContext = context.applicationContext
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val store = AppGraph.store
                if (store.serverUrl() != null && store.captureEnabled()) {
                    SyncService.start(appContext)
                }
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        /** Some OEM firmwares send QUICKBOOT_POWERON instead of BOOT_COMPLETED. */
        private val BOOT_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            "android.intent.action.QUICKBOOT_POWERON",
        )
    }
}
