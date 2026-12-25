package com.widevineguard.app.data

data class WidevineSnapshot(
    val timestampMs: Long,
    val securityLevel: String,          // "L1", "L2", "L3", "ERROR", "UNAVAILABLE"
    val systemId: String,
    val vendor: String,
    val description: String,
    val version: String,
    val algorithms: String,
    val hdcpLevel: String,
    val maxHdcpLevel: String,
    val deviceIdHash: String,
    val osDisplay: String,
    val deviceCodename: String,
    val androidVersion: String,
    val securityPatch: String,
    val bootloaderStatus: String,
    val bootCount: Int,
    val uptimeMinutes: Long,
    val batteryPercent: Int,
    val isCharging: Boolean,
    val networkType: String,
    val errorMessage: String? = null
) {
    val isL1: Boolean get() = securityLevel.equals("L1", ignoreCase = true)
    val isL3: Boolean get() = securityLevel.equals("L3", ignoreCase = true)
    val isHealthy: Boolean get() = isL1
}

enum class CheckTrigger(val label: String) {
    MANUAL("Manual"),
    APP_OPEN("App Open"),
    SCHEDULED("Scheduled"),
    BOOT("After Reboot"),
    TILE("Quick Tile"),
    NOTIFICATION("Notification")
}

data class HistoryEvent(
    val timestampMs: Long,
    val trigger: String,
    val eventType: String,              // "DROP", "RESTORED", "INITIAL", "CHECK", "ERROR"
    val previousLevel: String,
    val currentLevel: String,
    val systemId: String,
    val osDisplay: String,
    val bootCount: Int,
    val uptimeMinutes: Long,
    val batteryPercent: Int,
    val networkType: String,
    val note: String = ""
)

data class CitActivityInfo(
    val packageName: String,
    val className: String,
    val label: String,
    val exported: Boolean,
    val priorityScore: Int
) {
    val componentString: String get() = "$packageName/$className"
}

data class CitScanResult(
    val foundPackages: List<String>,
    val activities: List<CitActivityInfo>
)

data class LaunchResult(
    val success: Boolean,
    val openedFallbackSettings: Boolean,
    val componentUsed: String?,
    val message: String
)

data class StreamingAppInfo(
    val packageName: String,
    val displayName: String,
    val installed: Boolean
)
