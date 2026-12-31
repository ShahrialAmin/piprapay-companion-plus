package com.piprapay.companionplus.capture

import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Telephony
import com.piprapay.companionplus.data.SmsIngest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Fallback capture path: watches the inbox for broadcasts vendor firmware
 * (MIUI/ColorOS) skipped. Dedup in the queue makes double-capture harmless.
 */
class SmsInboxObserver(context: Context) : ContentObserver(Handler(Looper.getMainLooper())) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun register() {
        appContext.contentResolver.registerContentObserver(Telephony.Sms.Inbox.CONTENT_URI, true, this)
    }

    override fun onChange(selfChange: Boolean, uri: Uri?) {
        scope.launch {
            delay(500)  // debounce — one message can fire several change notifications
            captureRecent()
        }
    }

    private suspend fun captureRecent() {
        val resolver = appContext.contentResolver
        val cursor = resolver.query(
            Telephony.Sms.Inbox.CONTENT_URI,
            arrayOf(
                Telephony.Sms.Inbox.ADDRESS,
                Telephony.Sms.Inbox.BODY,
                Telephony.Sms.Inbox.DATE,
                Telephony.Sms.SUBSCRIPTION_ID,
            ),
            null,
            null,
            "${Telephony.Sms.Inbox.DATE} DESC"
        ) ?: return
        cursor.use { c ->
            val iAddress = c.getColumnIndexOrThrow(Telephony.Sms.Inbox.ADDRESS)
            val iBody = c.getColumnIndexOrThrow(Telephony.Sms.Inbox.BODY)
            val iDate = c.getColumnIndexOrThrow(Telephony.Sms.Inbox.DATE)
            while (c.moveToNext() && c.position < 20) {
                val body = c.getString(iBody) ?: continue
                val slot = SimSlot.fromCursor(appContext, c)
                SmsIngest.store(appContext, c.getString(iAddress) ?: "", body, c.getLong(iDate), slot)
            }
        }
    }
}
