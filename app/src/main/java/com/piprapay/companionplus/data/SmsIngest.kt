package com.piprapay.companionplus.data

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkRequest
import com.piprapay.companionplus.work.UploadWorker
import com.piprapay.companionplus.data.AppLog
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

/** Single ingest point for both capture paths (broadcast receiver + inbox observer). */
object SmsIngest {

    suspend fun store(context: Context, sender: String, message: String, timestamp: Long, simSlot: String) {
        if (message.isBlank()) return
        val graph = AppGraph
        if (!graph.store.captureEnabled()) return  // SMS reading master switch off
        val whitelist = graph.store.whitelist() ?: return  // not paired yet
        val key = SenderAlias.normalize(sender, whitelist)
        // Security: capture ONLY messages whose sender is in the server whitelist.
        // Anything else (personal SMS, OTPs, promotions) never enters the app.
        if (whitelist.none { it.lowercase() == key }) {
            AppLog.log("CAPTURE", "skipped non-whitelisted sender: $sender", AppLog.LEVEL_INFO)
            return
        }
        val enabled = graph.store.enabledSenders()
        if (enabled != null && key !in enabled) return  // user disabled this sender
        val hash = MessageDigest.getInstance("SHA-256")
            .digest("$sender|$message|$timestamp".encodeToByteArray())
            .joinToString("") { "%02x".format(it) }
        val parsed = SmsParser.parse(message)
        val inserted = graph.database.smsDao().insert(
            QueuedSms(
                contentHash = hash,
                sender = sender,
                message = message,
                simSlot = simSlot,
                timestamp = timestamp,
                amount = parsed.amount,
                payerNumber = parsed.payerNumber,
                trxId = parsed.trxId,
            )
        )
        if (inserted != -1L) {
            AppLog.log("CAPTURE", "queued #$inserted from $sender", AppLog.LEVEL_OK)
            enqueueUpload(context)
        }
    }

    /**
     * REPLACE: each trigger (new SMS, manual sync, 5-minute heartbeat) starts a
     * fresh drain, so a worker stuck in long exponential backoff never delays a
     * new payment. Resending is safe — the server drops duplicates by TrxID and
     * the response is mapped to Synced.
     */
    fun enqueueUpload(context: Context) {
        WorkManager.getInstance(context).enqueueUniqueWork(
            "sms-upload",
            ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<UploadWorker>()
                .setConstraints(
                    Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
                )
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, WorkRequest.MIN_BACKOFF_MILLIS, TimeUnit.MILLISECONDS)
                .build()
        )
    }
}
