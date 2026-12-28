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
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

/** Single ingest point for both capture paths (broadcast receiver + inbox observer). */
object SmsIngest {

    suspend fun store(context: Context, sender: String, message: String, timestamp: Long, simSlot: String) {
        if (message.isBlank()) return
        val graph = AppGraph
        val hash = MessageDigest.getInstance("SHA-256")
            .digest("$sender|$message|$timestamp".encodeToByteArray())
            .joinToString("") { "%02x".format(it) }
        val inserted = graph.database.smsDao().insert(
            QueuedSms(
                contentHash = hash,
                sender = sender,
                message = message,
                simSlot = simSlot,
                timestamp = timestamp,
            )
        )
        if (inserted != -1L) enqueueUpload(context)
    }

    /** KEEP: a queued/running drain covers newly inserted rows — the worker empties the whole queue. */
    fun enqueueUpload(context: Context) {
        WorkManager.getInstance(context).enqueueUniqueWork(
            "sms-upload",
            ExistingWorkPolicy.KEEP,
            OneTimeWorkRequestBuilder<UploadWorker>()
                .setConstraints(
                    Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
                )
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, WorkRequest.MIN_BACKOFF_MILLIS, TimeUnit.MILLISECONDS)
                .build()
        )
    }
}
