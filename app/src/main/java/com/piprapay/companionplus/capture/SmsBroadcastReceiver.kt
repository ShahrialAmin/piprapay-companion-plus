package com.piprapay.companionplus.capture

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import com.piprapay.companionplus.data.AppLog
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
        val slot = resolveSlot(context, intent)
        AppLog.log("CAPTURE", "SMS from $sender on SIM slot $slot", AppLog.LEVEL_INFO)
        SmsIngest.store(context, sender, body, timestamp, slot)
    }

    /**
     * SIM slot resolution, most reliable source first:
     *  1. "slot" extra (present in many OEM SMS_RECEIVED broadcasts)
     *  2. TelephonyManager.getSlotIndex(subscriptionId) (API 22+)
     *  3. SubscriptionManager lookup (restricted on API 33+, may throw)
     * Server expects "1"/"2" (Sim1/Sim2 in balance verification).
     */
    private fun resolveSlot(context: Context, intent: Intent): String {
        val slotExtra = intent.getIntExtra("slot", -1)
        if (slotExtra in 0..1) return (slotExtra + 1).toString()

        val subId = intent.getIntExtra("subscription", -1)
        if (subId >= 0) {
            try {
                val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
                val idx = tm.getSlotIndex(subId)
                if (idx in 0..1) return (idx + 1).toString()
            } catch (_: Exception) { /* hidden API on some builds */ }
            try {
                val sub = SubscriptionManager.from(context).getActiveSubscriptionInfo(subId)
                val idx = sub?.simSlotIndex ?: -1
                if (idx in 0..1) return (idx + 1).toString()
            } catch (_: Exception) { /* API 33+ default-dialer restriction */ }
        }
        return "1"  // single-SIM / unknown
    }
}
