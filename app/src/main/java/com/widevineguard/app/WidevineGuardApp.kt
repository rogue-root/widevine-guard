package com.widevineguard.app

import android.app.Application
import com.widevineguard.app.data.AppPreferences
import com.widevineguard.app.service.NotificationHelper
import com.widevineguard.app.service.WidevineCheckWorker

class WidevineGuardApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannels(this)
        val prefs = AppPreferences(this)
        WidevineCheckWorker.syncSchedule(this, prefs.monitorIntervalMinutes)
    }
}
