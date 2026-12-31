package com.piprapay.companionplus.work

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object Scheduling {

    /**
     * 15 minutes is WorkManager's minimum periodic interval. The server's Connected
     * window is 6 minutes, so the badge can flap between heartbeats — the future
     * foreground service replaces this with a tighter loop.
     */
    fun scheduleHeartbeat(context: Context) {
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "server-heartbeat",
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<HeartbeatWorker>(15, TimeUnit.MINUTES).build()
        )
    }
}
