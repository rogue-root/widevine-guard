package com.widevineguard.app.data

import android.content.Context
import android.content.SharedPreferences

class AppPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var monitorIntervalMinutes: Int
        get() = prefs.getInt(KEY_INTERVAL_MINUTES, 30)
        set(value) = prefs.edit().putInt(KEY_INTERVAL_MINUTES, value).apply()

    var checkOnBoot: Boolean
        get() = prefs.getBoolean(KEY_CHECK_ON_BOOT, true)
        set(value) = prefs.edit().putBoolean(KEY_CHECK_ON_BOOT, value).apply()

    var notifyOnDrop: Boolean
        get() = prefs.getBoolean(KEY_NOTIFY_ON_DROP, true)
        set(value) = prefs.edit().putBoolean(KEY_NOTIFY_ON_DROP, value).apply()

    var notifyOnRestore: Boolean
        get() = prefs.getBoolean(KEY_NOTIFY_ON_RESTORE, true)
        set(value) = prefs.edit().putBoolean(KEY_NOTIFY_ON_RESTORE, value).apply()

    var logRoutineChecks: Boolean
        get() = prefs.getBoolean(KEY_LOG_ROUTINE, false)
        set(value) = prefs.edit().putBoolean(KEY_LOG_ROUTINE, value).apply()

    var customCitComponent: String
        get() = prefs.getString(KEY_CUSTOM_CIT, "").orEmpty()
        set(value) = prefs.edit().putString(KEY_CUSTOM_CIT, value.trim()).apply()

    var lastKnownLevel: String
        get() = prefs.getString(KEY_LAST_LEVEL, "").orEmpty()
        set(value) = prefs.edit().putString(KEY_LAST_LEVEL, value).apply()

    var lastCheckTimeMs: Long
        get() = prefs.getLong(KEY_LAST_CHECK_MS, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_CHECK_MS, value).apply()

    var lastSystemId: String
        get() = prefs.getString(KEY_LAST_SYSTEM_ID, "").orEmpty()
        set(value) = prefs.edit().putString(KEY_LAST_SYSTEM_ID, value).apply()

    companion object {
        private const val PREFS_NAME = "widevine_guard_prefs"
        private const val KEY_INTERVAL_MINUTES = "interval_minutes"
        private const val KEY_CHECK_ON_BOOT = "check_on_boot"
        private const val KEY_NOTIFY_ON_DROP = "notify_on_drop"
        private const val KEY_NOTIFY_ON_RESTORE = "notify_on_restore"
        private const val KEY_LOG_ROUTINE = "log_routine_checks"
        private const val KEY_CUSTOM_CIT = "custom_cit_component"
        private const val KEY_LAST_LEVEL = "last_known_level"
        private const val KEY_LAST_CHECK_MS = "last_check_time_ms"
        private const val KEY_LAST_SYSTEM_ID = "last_system_id"

        val INTERVAL_OPTIONS = listOf(
            0 to "Off",
            15 to "15 min",
            30 to "30 min",
            60 to "1 hour",
            180 to "3 hours",
            360 to "6 hours",
            720 to "12 hours"
        )
    }
}
