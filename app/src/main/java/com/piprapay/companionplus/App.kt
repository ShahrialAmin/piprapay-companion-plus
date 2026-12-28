package com.piprapay.companionplus

import android.app.Application
import com.piprapay.companionplus.BuildConfig
import com.piprapay.companionplus.capture.SmsInboxObserver
import com.piprapay.companionplus.data.AppGraph
import com.piprapay.companionplus.data.AppLog
import com.piprapay.companionplus.work.Scheduling

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        AppGraph.init(this)
        AppLog.init(this)
        AppLog.installCrashHandler()
        SmsInboxObserver(this).register()
        Scheduling.scheduleHeartbeat(this)
        AppLog.log("APP", "process started (v${BuildConfig.VERSION_NAME})", AppLog.LEVEL_INFO)
    }
}
