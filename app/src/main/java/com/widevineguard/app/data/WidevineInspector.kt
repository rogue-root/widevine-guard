package com.widevineguard.app.data

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.MediaDrm
import android.media.UnsupportedSchemeException
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import java.security.MessageDigest
import java.util.UUID

object WidevineInspector {

    // Official Google Widevine DRM scheme UUID
    private val WIDEVINE_UUID = UUID(-0x121074568629b532L, -0x5c37d8232ae2de13L)

    fun inspect(context: Context): WidevineSnapshot {
        val now = System.currentTimeMillis()
        val osDisplay = getOsDisplay()
        val codename = Build.DEVICE ?: "unknown"
        val androidVer = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
        val patch = Build.VERSION.SECURITY_PATCH ?: "unknown"
        val bootloader = getBootloaderStatus()
        val bootCount = getBootCount(context)
        val uptimeMin = SystemClock.elapsedRealtime() / 60_000L
        val (batteryPct, charging) = getBatteryInfo(context)
        val network = getNetworkType(context)

        var drm: MediaDrm? = null
        return try {
            drm = MediaDrm(WIDEVINE_UUID)
            val level = safeProp(drm, "securityLevel").ifBlank { "UNKNOWN" }.uppercase()
            val systemId = safeProp(drm, "systemId").ifBlank { "N/A" }
            val vendor = safeProp(drm, MediaDrm.PROPERTY_VENDOR).ifBlank { "N/A" }
            val desc = safeProp(drm, MediaDrm.PROPERTY_DESCRIPTION).ifBlank { "N/A" }
            val version = safeProp(drm, MediaDrm.PROPERTY_VERSION).ifBlank { "N/A" }
            val algos = safeProp(drm, MediaDrm.PROPERTY_ALGORITHMS).ifBlank { "N/A" }
            val hdcp = safeProp(drm, "hdcpLevel").ifBlank { "N/A" }
            val maxHdcp = safeProp(drm, "maxHdcpLevel").ifBlank { "N/A" }
            val idHash = safeDeviceIdHash(drm)

            WidevineSnapshot(
                timestampMs = now,
                securityLevel = level,
                systemId = systemId,
                vendor = vendor,
                description = desc,
                version = version,
                algorithms = algos,
                hdcpLevel = hdcp,
                maxHdcpLevel = maxHdcp,
                deviceIdHash = idHash,
                osDisplay = osDisplay,
                deviceCodename = codename,
                androidVersion = androidVer,
                securityPatch = patch,
                bootloaderStatus = bootloader,
                bootCount = bootCount,
                uptimeMinutes = uptimeMin,
                batteryPercent = batteryPct,
                isCharging = charging,
                networkType = network
            )
        } catch (e: UnsupportedSchemeException) {
            WidevineSnapshot(
                timestampMs = now,
                securityLevel = "UNAVAILABLE",
                systemId = "N/A",
                vendor = "N/A",
                description = "Widevine scheme not supported",
                version = "N/A",
                algorithms = "N/A",
                hdcpLevel = "N/A",
                maxHdcpLevel = "N/A",
                deviceIdHash = "N/A",
                osDisplay = osDisplay,
                deviceCodename = codename,
                androidVersion = androidVer,
                securityPatch = patch,
                bootloaderStatus = bootloader,
                bootCount = bootCount,
                uptimeMinutes = uptimeMin,
                batteryPercent = batteryPct,
                isCharging = charging,
                networkType = network,
                errorMessage = e.message ?: "UnsupportedSchemeException"
            )
        } catch (t: Throwable) {
            WidevineSnapshot(
                timestampMs = now,
                securityLevel = "ERROR",
                systemId = "N/A",
                vendor = "N/A",
                description = "MediaDrm query failed",
                version = "N/A",
                algorithms = "N/A",
                hdcpLevel = "N/A",
                maxHdcpLevel = "N/A",
                deviceIdHash = "N/A",
                osDisplay = osDisplay,
                deviceCodename = codename,
                androidVersion = androidVer,
                securityPatch = patch,
                bootloaderStatus = bootloader,
                bootCount = bootCount,
                uptimeMinutes = uptimeMin,
                batteryPercent = batteryPct,
                isCharging = charging,
                networkType = network,
                errorMessage = "${t.javaClass.simpleName}: ${t.message ?: "unknown error"}"
            )
        } finally {
            try {
                drm?.close()
            } catch (_: Throwable) {
                // Ignore close failures
            }
        }
    }

    private fun safeProp(drm: MediaDrm, key: String): String {
        return try {
            drm.getPropertyString(key)?.trim().orEmpty()
        } catch (_: Throwable) {
            ""
        }
    }

    private fun safeDeviceIdHash(drm: MediaDrm): String {
        return try {
            val bytes = drm.getPropertyByteArray(MediaDrm.PROPERTY_DEVICE_UNIQUE_ID)
            if (bytes.isEmpty()) return "N/A"
            val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
            digest.take(6).joinToString("") { "%02X".format(it) }
        } catch (_: Throwable) {
            "N/A"
        }
    }

    @SuppressLint("PrivateApi")
    private fun getSystemProperty(key: String): String {
        return try {
            val clazz = Class.forName("android.os.SystemProperties")
            val method = clazz.getMethod("get", String::class.java, String::class.java)
            (method.invoke(null, key, "") as? String)?.trim().orEmpty()
        } catch (_: Throwable) {
            ""
        }
    }

    private fun getOsDisplay(): String {
        val hyperOsName = getSystemProperty("ro.mi.os.version.name")
        val hyperOsInc = getSystemProperty("ro.mi.os.version.incremental")
        val miuiName = getSystemProperty("ro.miui.ui.version.name")
        val buildInc = getSystemProperty("ro.build.version.incremental")

        return when {
            hyperOsName.isNotBlank() && hyperOsInc.isNotBlank() -> "HyperOS $hyperOsName ($hyperOsInc)"
            hyperOsName.isNotBlank() -> "HyperOS $hyperOsName"
            hyperOsInc.isNotBlank() -> "HyperOS $hyperOsInc"
            miuiName.isNotBlank() && buildInc.isNotBlank() -> "MIUI $miuiName ($buildInc)"
            miuiName.isNotBlank() -> "MIUI $miuiName"
            else -> Build.DISPLAY ?: "Unknown OS"
        }
    }

    private fun getBootloaderStatus(): String {
        return when (getSystemProperty("ro.boot.flash.locked")) {
            "1" -> "Locked"
            "0" -> "Unlocked"
            else -> when (getSystemProperty("ro.boot.verifiedbootstate").lowercase()) {
                "green" -> "Locked (green)"
                "orange" -> "Unlocked (orange)"
                "yellow" -> "Custom key (yellow)"
                else -> "Unknown"
            }
        }
    }

    private fun getBootCount(context: Context): Int {
        return try {
            Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, -1)
        } catch (_: Throwable) {
            -1
        }
    }

    private fun getBatteryInfo(context: Context): Pair<Int, Boolean> {
        return try {
            val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
            val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val pct = if (level >= 0 && scale > 0) (level * 100 / scale) else -1
            val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            pct to charging
        } catch (_: Throwable) {
            -1 to false
        }
    }

    private fun getNetworkType(context: Context): String {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return "Unknown"
            val network = cm.activeNetwork ?: return "Offline"
            val caps = cm.getNetworkCapabilities(network) ?: return "Offline"
            when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
                else -> "Connected"
            }
        } catch (_: Throwable) {
            "Unknown"
        }
    }
}
