package com.piprapay.companionplus.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.piprapay.companionplus.data.AppGraph

/**
 * Liveness call (account-information). Our server patch touches updated_date here,
 * which drives the Devices page Connected/Disconnected badge. Best-effort.
 */
class HeartbeatWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val store = AppGraph.store
        val url = store.serverUrl() ?: return Result.success()
        val token = store.token() ?: return Result.success()
        return try {
            AppGraph.api.accountInformation(url, token)
            Result.success()
        } catch (_: Exception) {
            if (runAttemptCount < 3) Result.retry() else Result.success()
        }
    }
}
