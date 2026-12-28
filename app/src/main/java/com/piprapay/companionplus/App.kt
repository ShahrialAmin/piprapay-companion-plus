package com.piprapay.companionplus

import android.app.Application
import com.piprapay.companionplus.capture.SmsInboxObserver
import com.piprapay.companionplus.data.AppGraph
import com.piprapay.companionplus.work.Scheduling

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        AppGraph.init(this)
        SmsInboxObserver(this).register()
        Scheduling.scheduleHeartbeat(this)
    }
}
