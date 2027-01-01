package com.piprapay.companionplus.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.piprapay.companionplus.data.AppGraph
import com.piprapay.companionplus.data.AppLog
import com.piprapay.companionplus.data.BulkOutcome
import com.piprapay.companionplus.data.PairException
import com.piprapay.companionplus.data.SenderAlias
import kotlinx.coroutines.CancellationException

/**
 * Drains the SMS queue one message per request. The server echoes one JSON response
 * per sms_list item inside its loop (pp-adapter.php sms-transmit-bulk), so multi-item
 * batches produce concatenated, unparsable JSON — batch size 1 sidesteps that.
 *
 * Semantics:
 *  - Accepted / Duplicate          => Synced (server stored a payment row)
 *  - Non-auth server rejection      => Failed (server logged it as invalid — NOT a payment)
 *  - Auth failure                   => retry, capped; re-pairing fixes the token
 *  - Transport/network error        => stays Pending, exponential backoff
 */
class UploadWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val dao = AppGraph.database.smsDao()
        val store = AppGraph.store
        val api = AppGraph.api

        if (!store.captureEnabled()) return Result.success()  // master switch off — drain nothing

        val url = store.serverUrl() ?: return Result.success()
        val token = store.token() ?: return Result.success()
        val whitelist = store.whitelist() ?: return Result.success()

        while (true) {
            val sms = dao.nextPending() ?: break
            val sender = SenderAlias.normalize(sms.sender, whitelist)
            AppLog.log("UPLOAD", "#${sms.id} → server (${sender})", AppLog.LEVEL_INFO)
            val outcome = try {
                api.smsTransmitBulk(url, token, sms.copy(sender = sender))
            } catch (e: CancellationException) {
                throw e  // worker replaced/cancelled — row stays Pending for the next drain
            } catch (e: Exception) {
                AppLog.log("UPLOAD", "#${sms.id} transport error: ${e.message}", AppLog.LEVEL_ERROR)
                // Never fail a payment on a transport error: it stays Pending so
                // WorkManager keeps retrying through long server/network outages.
                store.recordServerContact(false)
                dao.bumpAttempt(sms.id)
                return Result.retry()
            }
            // Any parsed server answer (accepted/rejected/duplicate) proves reachability.
            store.recordServerContact(true)
            when (outcome) {
                is BulkOutcome.Accepted -> {
                    dao.markSynced(sms.id)
                    AppLog.log("UPLOAD", "#${sms.id} synced", AppLog.LEVEL_OK)
                }
                is BulkOutcome.Duplicate -> {
                    dao.markSynced(sms.id)
                    AppLog.log("UPLOAD", "#${sms.id} duplicate — already on server", AppLog.LEVEL_OK)
                }
                is BulkOutcome.Rejected ->
                    if (outcome.authFailure) {
                        AppLog.log("UPLOAD", "#${sms.id} auth failed — retrying", AppLog.LEVEL_ERROR)
                        dao.bumpAttempt(sms.id)
                        if (sms.attempts + 1 >= MAX_ATTEMPTS) dao.markFailed(sms.id)
                        return Result.retry()
                    } else {
                        dao.markFailed(sms.id)
                        AppLog.log("UPLOAD", "#${sms.id} rejected: ${outcome.message}", AppLog.LEVEL_ERROR)
                    }
            }
        }
        return Result.success()
    }

    companion object { const val MAX_ATTEMPTS = 10 }
}
