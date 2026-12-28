package com.piprapay.companionplus.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.piprapay.companionplus.data.AppGraph
import com.piprapay.companionplus.data.BulkOutcome
import com.piprapay.companionplus.data.SenderAlias

/**
 * Drains the SMS queue one message per request. The server echoes one JSON response
 * per sms_list item inside its loop (pp-adapter.php sms-transmit-bulk), so multi-item
 * batches produce concatenated, unparsable JSON — batch size 1 sidesteps that.
 */
class UploadWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val dao = AppGraph.database.smsDao()
        val store = AppGraph.store
        val api = AppGraph.api

        val url = store.serverUrl() ?: return Result.success()   // unpaired — nothing to do
        val token = store.token() ?: return Result.success()     // token cleared — user must re-pair
        val whitelist = store.whitelist() ?: return Result.success()

        while (true) {
            val sms = dao.nextPending() ?: break
            val sender = SenderAlias.normalize(sms.sender, whitelist)
            val outcome = try {
                api.smsTransmitBulk(url, token, sms.copy(sender = sender))
            } catch (e: Exception) {
                // transport/network failure — keep pending, back off
                dao.bumpAttempt(sms.id)
                if (sms.attempts + 1 >= MAX_ATTEMPTS) dao.markFailed(sms.id)
                return Result.retry()
            }
            when (outcome) {
                is BulkOutcome.Accepted -> dao.markSynced(sms.id)
                is BulkOutcome.Duplicate -> dao.markSynced(sms.id)   // server already has this trx — dedup done
                is BulkOutcome.Rejected ->
                    if (outcome.authFailure) {
                        // token invalid: retry until the user re-pairs, capped at MAX_ATTEMPTS
                        dao.bumpAttempt(sms.id)
                        if (sms.attempts + 1 >= MAX_ATTEMPTS) dao.markFailed(sms.id)
                        return Result.retry()
                    } else {
                        // server logged the SMS (invalid-message rows appear in admin review) — delivered
                        dao.markSynced(sms.id)
                    }
            }
        }
        return Result.success()
    }

    companion object { const val MAX_ATTEMPTS = 10 }
}
