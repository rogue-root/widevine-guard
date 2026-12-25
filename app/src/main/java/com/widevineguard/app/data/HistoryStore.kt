package com.widevineguard.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryStore(private val context: Context) {

    private val lock = Any()
    private val file: File
        get() = File(context.filesDir, FILE_NAME)

    fun loadAll(): List<HistoryEvent> = synchronized(lock) {
        if (!file.exists()) return emptyList()
        return try {
            val array = JSONArray(file.readText())
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    add(
                        HistoryEvent(
                            timestampMs = obj.optLong("timestampMs", 0L),
                            trigger = obj.optString("trigger", "Unknown"),
                            eventType = obj.optString("eventType", "CHECK"),
                            previousLevel = obj.optString("previousLevel", ""),
                            currentLevel = obj.optString("currentLevel", "UNKNOWN"),
                            systemId = obj.optString("systemId", "N/A"),
                            osDisplay = obj.optString("osDisplay", ""),
                            bootCount = obj.optInt("bootCount", -1),
                            uptimeMinutes = obj.optLong("uptimeMinutes", 0L),
                            batteryPercent = obj.optInt("batteryPercent", -1),
                            networkType = obj.optString("networkType", ""),
                            note = obj.optString("note", "")
                        )
                    )
                }
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun record(event: HistoryEvent) = synchronized(lock) {
        val current = loadAll().toMutableList()
        current.add(0, event)
        val trimmed = if (current.size > MAX_EVENTS) current.take(MAX_EVENTS) else current
        save(trimmed)
    }

    fun clear() = synchronized(lock) {
        if (file.exists()) file.delete()
    }

    fun exportReport(snapshot: WidevineSnapshot?): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val events = loadAll()
        val drops = events.count { it.eventType == "DROP" }
        val restores = events.count { it.eventType == "RESTORED" }

        return buildString {
            appendLine("=== Widevine Guard Diagnostic Report ===")
            appendLine("Generated: ${fmt.format(Date())}")
            if (snapshot != null) {
                appendLine()
                appendLine("[Current Status]")
                appendLine("Security Level: ${snapshot.securityLevel}")
                appendLine("System ID: ${snapshot.systemId}")
                appendLine("HDCP: ${snapshot.hdcpLevel} (Max: ${snapshot.maxHdcpLevel})")
                appendLine("Vendor: ${snapshot.vendor} | Version: ${snapshot.version}")
                appendLine("Device ID Hash: ${snapshot.deviceIdHash}")
                appendLine("Device: ${snapshot.deviceCodename} | ${snapshot.osDisplay}")
                appendLine("Android: ${snapshot.androidVersion} | Patch: ${snapshot.securityPatch}")
                appendLine("Bootloader: ${snapshot.bootloaderStatus}")
                appendLine("Boot Count: ${snapshot.bootCount} | Uptime: ${formatUptime(snapshot.uptimeMinutes)}")
                if (snapshot.errorMessage != null) {
                    appendLine("Error: ${snapshot.errorMessage}")
                }
            }
            appendLine()
            appendLine("[Summary]")
            appendLine("Total events logged: ${events.size}")
            appendLine("Drops to L3: $drops | Restores to L1: $restores")
            appendLine()
            appendLine("[Event Log]")
            if (events.isEmpty()) {
                appendLine("(No events yet)")
            } else {
                for (e in events) {
                    val ts = fmt.format(Date(e.timestampMs))
                    val transition = if (e.previousLevel.isNotBlank() && e.previousLevel != e.currentLevel) {
                        "${e.previousLevel} -> ${e.currentLevel}"
                    } else {
                        e.currentLevel
                    }
                    appendLine("$ts | ${e.eventType} | $transition | SysID=${e.systemId} | Trigger=${e.trigger} | Boot#${e.bootCount} | Up=${formatUptime(e.uptimeMinutes)} | Bat=${e.batteryPercent}% | ${e.networkType}")
                    if (e.note.isNotBlank()) {
                        appendLine("    Note: ${e.note}")
                    }
                }
            }
        }
    }

    private fun save(events: List<HistoryEvent>) {
        val array = JSONArray()
        for (e in events) {
            array.put(
                JSONObject().apply {
                    put("timestampMs", e.timestampMs)
                    put("trigger", e.trigger)
                    put("eventType", e.eventType)
                    put("previousLevel", e.previousLevel)
                    put("currentLevel", e.currentLevel)
                    put("systemId", e.systemId)
                    put("osDisplay", e.osDisplay)
                    put("bootCount", e.bootCount)
                    put("uptimeMinutes", e.uptimeMinutes)
                    put("batteryPercent", e.batteryPercent)
                    put("networkType", e.networkType)
                    put("note", e.note)
                }
            )
        }
        val tmp = File(context.filesDir, "$FILE_NAME.tmp")
        tmp.writeText(array.toString())
        if (!tmp.renameTo(file)) {
            file.writeText(array.toString())
            tmp.delete()
        }
    }

    companion object {
        private const val FILE_NAME = "widevine_history.json"
        private const val MAX_EVENTS = 300

        fun formatUptime(minutes: Long): String {
            if (minutes < 60) return "${minutes}m"
            val hours = minutes / 60
            val remMin = minutes % 60
            if (hours < 24) return "${hours}h ${remMin}m"
            val days = hours / 24
            val remHours = hours % 24
            return "${days}d ${remHours}h"
        }
    }
}
