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

/**
 * Pure dedupe key: sender + body, deliberately WITHOUT the timestamp — the two
 * capture paths see different timestamps for the same SMS (broadcast
 * `timestampMillis` vs the inbox provider's stored date), and a timestamp in
 * the key queues the same payment twice. TrxID-level dedupe in [SmsIngest.store]
 * covers near-identical bodies. Unit tested in DuplicateCaptureTest.
 */
fun contentHash(sender: String, message: String): String =
    MessageDigest.getInstance("SHA-256")
        .digest("$sender|$message".encodeToByteArray())
        .joinToString("") { "%02x".format(it) }

/** Single ingest point for both capture paths (broadcast receiver + inbox observer). */
object SmsIngest {

    /**
     * Queues one captured SMS. Returns true only when a NEW row was inserted —
     * duplicate captures (same content or same TrxID) return false.
     */
    suspend fun store(context: Context, sender: String, message: String, timestamp: Long, simSlot: String): Boolean {
        if (message.isBlank()) return false
        val graph = AppGraph
        if (!graph.store.captureEnabled()) return false  // SMS reading master switch off
        val whitelist = graph.store.whitelist() ?: return false  // not paired yet
        val key = SenderAlias.normalize(sender, whitelist)
        // Security: capture ONLY messages whose sender is in the server whitelist.
        // Anything else (personal SMS, OTPs, promotions) never enters the app.
        if (whitelist.none { it.lowercase() == key }) {
            AppLog.log("CAPTURE", "skipped non-whitelisted sender: $sender", AppLog.LEVEL_INFO)
            return false
        }
        val enabled = graph.store.enabledSenders()
        if (enabled != null && key !in enabled) return false  // user disabled this sender
        val parsed = SmsParser.parse(message)
        val dao = graph.database.smsDao()
        // TrxID dedupe: the same payment reaching us via both capture paths (or a
        // carrier redelivery / inbox rescan) carries ONE TrxID — keep exactly one
        // row regardless of timestamp or encoding differences.
        val trx = parsed.trxId
        if (!trx.isNullOrBlank() && dao.existsByTrxId(trx)) {
            AppLog.log("CAPTURE", "skipped duplicate TrxID $trx from $sender", AppLog.LEVEL_INFO)
            return false
        }
        val inserted = dao.insert(
            QueuedSms(
                contentHash = contentHash(sender, message),
                sender = sender,
                message = message,
                simSlot = simSlot,
                timestamp = timestamp,
                amount = parsed.amount,
                payerNumber = parsed.payerNumber,
                trxId = parsed.trxId,
            )
        )
        if (inserted == -1L) {
            // Unique contentHash index caught an identical body — second copy lost.
            AppLog.log("CAPTURE", "skipped duplicate content from $sender", AppLog.LEVEL_INFO)
            return false
        }
        AppLog.log("CAPTURE", "queued #$inserted from $sender", AppLog.LEVEL_OK)
        enqueueUpload(context)
        return true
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
