package com.piprapay.companionplus.work

import android.content.Context
import android.provider.Telephony
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.piprapay.companionplus.data.AppGraph
import com.piprapay.companionplus.data.SmsIngest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

/**
 * One-shot inbox import when pairing completes (or the user presses "Import inbox").
 * Reads existing MFS messages so historical payments are not lost.
 */
class BackfillWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val context = applicationContext
        val store = AppGraph.store
        if (store.serverUrl() == null || store.token() == null) return Result.success()

        val before = AppGraph.database.smsDao().observeRecent().first().maxOfOrNull { it.id } ?: 0L

        val cursor = context.contentResolver.query(
            Telephony.Sms.Inbox.CONTENT_URI,
            arrayOf(
                Telephony.Sms.Inbox._ID,
                Telephony.Sms.Inbox.ADDRESS,
                Telephony.Sms.Inbox.BODY,
                Telephony.Sms.Inbox.DATE,
            ),
            null, null, "${Telephony.Sms.Inbox.DATE} DESC"
        ) ?: return Result.success()

        var imported = 0
        cursor.use { c ->
            val iAddress = c.getColumnIndexOrThrow(Telephony.Sms.Inbox.ADDRESS)
            val iBody = c.getColumnIndexOrThrow(Telephony.Sms.Inbox.BODY)
            val iDate = c.getColumnIndexOrThrow(Telephony.Sms.Inbox.DATE)
            while (c.moveToNext()) {
                val body = c.getString(iBody) ?: continue
                val sender = c.getString(iAddress) ?: continue
                // Ingest re-checks whitelist/toggles/dedup; silently skips anything not applicable.
                SmsIngest.store(context, sender, body, c.getLong(iDate), "0")
                imported++
                if (imported >= 500) return@use  // guard: very large inboxes
            }
        }

        val added = AppGraph.database.smsDao().countAfter(before)
        if (added > 0) SmsIngest.enqueueUpload(context)
        return Result.success()
    }
}
