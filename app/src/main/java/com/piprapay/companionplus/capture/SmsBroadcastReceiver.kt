package com.piprapay.companionplus.capture

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.telephony.SubscriptionManager
import com.piprapay.companionplus.data.SmsIngest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Primary capture path. SMS_RECEIVED is a protected broadcast (system-only sender),
 * so exported=true cannot be triggered by other apps.
 */
class SmsBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val appContext = context.applicationContext
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try { ingest(appContext, intent) } finally { pending.finish() }
        }
    }

    private suspend fun ingest(context: Context, intent: Intent) {
        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
        val sender = messages.firstOrNull()?.originatingAddress ?: return
        val body = messages.joinToString("") { it.displayMessageBody.orEmpty() }
        if (body.isBlank()) return
        val timestamp = messages.maxOf { it.timestampMillis }
        SmsIngest.store(context, sender, body, timestamp, simSlot(context, intent))
    }

    /** Server expects "1"/"2" (maps to Sim1/Sim2 in balance verification). Best-effort; falls back to "1". */
    private fun simSlot(context: Context, intent: Intent): String {
        val subId = intent.getIntExtra("subscription", -1)
        if (subId < 0) return "1"
        return try {
            val sub = SubscriptionManager.from(context).getActiveSubscriptionInfo(subId)
            ((sub?.simSlotIndex ?: 0) + 1).toString()
        } catch (_: Exception) {
            "1"  // READ_PHONE_STATE not granted — single-SIM default
        }
    }

    companion object {
        private const val TAG = "SmsReceiver"
    }
}
