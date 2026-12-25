package com.widevineguard.app.service

import android.content.ComponentName
import android.content.Context
import android.service.quicksettings.TileService
import com.widevineguard.app.data.AppPreferences
import com.widevineguard.app.data.CheckTrigger
import com.widevineguard.app.data.HistoryEvent
import com.widevineguard.app.data.HistoryStore
import com.widevineguard.app.data.WidevineInspector
import com.widevineguard.app.data.WidevineSnapshot

object WidevineCheckRunner {

    fun runCheck(
        context: Context,
        trigger: CheckTrigger,
        forceLog: Boolean = false
    ): WidevineSnapshot {
        val prefs = AppPreferences(context)
        val store = HistoryStore(context)
        val previousLevel = prefs.lastKnownLevel
        val previousSysId = prefs.lastSystemId

        val snapshot = WidevineInspector.inspect(context)
        val currentLevel = snapshot.securityLevel

        val isInitial = previousLevel.isBlank()
        val isDrop = !isInitial &&
            previousLevel.equals("L1", ignoreCase = true) &&
            !currentLevel.equals("L1", ignoreCase = true) &&
            currentLevel != "ERROR" &&
            currentLevel != "UNAVAILABLE"

        val isRestore = !isInitial &&
            !previousLevel.equals("L1", ignoreCase = true) &&
            currentLevel.equals("L1", ignoreCase = true)

        val sysIdChanged = previousSysId.isNotBlank() &&
            previousSysId != snapshot.systemId &&
            snapshot.systemId != "N/A"

        val shouldLog = isInitial ||
            isDrop ||
            isRestore ||
            sysIdChanged ||
            snapshot.errorMessage != null ||
            forceLog ||
            prefs.logRoutineChecks

        if (shouldLog) {
            val eventType = when {
                snapshot.errorMessage != null -> "ERROR"
                isInitial -> "INITIAL"
                isDrop -> "DROP"
                isRestore -> "RESTORED"
                else -> "CHECK"
            }
            val note = buildString {
                if (sysIdChanged) append("System ID changed ($previousSysId → ${snapshot.systemId}). ")
                if (snapshot.errorMessage != null) append(snapshot.errorMessage)
            }.trim()

            store.record(
                HistoryEvent(
                    timestampMs = snapshot.timestampMs,
                    trigger = trigger.label,
                    eventType = eventType,
                    previousLevel = previousLevel,
                    currentLevel = currentLevel,
                    systemId = snapshot.systemId,
                    osDisplay = snapshot.osDisplay,
                    bootCount = snapshot.bootCount,
                    uptimeMinutes = snapshot.uptimeMinutes,
                    batteryPercent = snapshot.batteryPercent,
                    networkType = snapshot.networkType,
                    note = note
                )
            )
        }

        prefs.lastKnownLevel = currentLevel
        prefs.lastCheckTimeMs = snapshot.timestampMs
        if (snapshot.systemId != "N/A") {
            prefs.lastSystemId = snapshot.systemId
        }

        if (isDrop && prefs.notifyOnDrop) {
            NotificationHelper.showDropNotification(context, snapshot, previousLevel)
        } else if (isRestore && prefs.notifyOnRestore) {
            NotificationHelper.showRestoredNotification(context, snapshot)
        } else if (isInitial && !snapshot.isL1 && prefs.notifyOnDrop && trigger == CheckTrigger.BOOT) {
            NotificationHelper.showDropNotification(context, snapshot, "L1")
        }

        // Ask Quick Settings tile to refresh its label/state
        try {
            TileService.requestListeningState(
                context,
                ComponentName(context, WidevineTileService::class.java)
            )
        } catch (_: Throwable) {
            // Safe to ignore
        }

        return snapshot
    }
}
