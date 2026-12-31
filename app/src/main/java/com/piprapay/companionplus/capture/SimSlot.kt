package com.piprapay.companionplus.capture

import android.content.Context
import android.database.Cursor
import android.provider.Telephony
import android.telephony.SubscriptionManager

/**
 * Resolves the SIM slot ("1" or "2") for an inbox row or broadcast extra.
 * The server uses the slot for balance verification (1 => Sim1, 2 => Sim2),
 * so sending the real slot avoids false "awaiting-review" records on dual-SIM phones.
 */
object SimSlot {

    const val DEFAULT = "1"

    /** Maps a subscription id (Telephony `sub_id`) to the server slot "1"/"2". */
    fun fromSubscription(context: Context, subscriptionId: Int): String {
        if (subscriptionId < 0) return DEFAULT
        val slotIndex = try {
            SubscriptionManager.getSlotIndex(subscriptionId)
        } catch (_: Exception) {
            -1
        }
        if (slotIndex in 0..1) return (slotIndex + 1).toString()
        val fallback = try {
            context.getSystemService(SubscriptionManager::class.java)
                ?.getActiveSubscriptionInfo(subscriptionId)?.simSlotIndex ?: -1
        } catch (_: Exception) {
            -1
        }
        return if (fallback in 0..1) (fallback + 1).toString() else DEFAULT
    }

    /** Reads `sub_id` from an inbox cursor row; falls back to "1" when the column is missing. */
    fun fromCursor(context: Context, cursor: Cursor): String {
        val index = cursor.getColumnIndex(Telephony.Sms.SUBSCRIPTION_ID)
        if (index < 0) return DEFAULT
        return fromSubscription(context, cursor.getInt(index))
    }
}
