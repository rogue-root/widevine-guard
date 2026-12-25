package com.widevineguard.app.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings

object CitLauncher {

    val KNOWN_CIT_PACKAGES = listOf(
        "com.miui.cit",
        "com.xiaomi.cit",
        "com.android.cit",
        "com.longcheertel.cit",
        "com.huaqin.factory"
    )

    private val STREAMING_PACKAGES = listOf(
        "com.netflix.mediaclient" to "Netflix",
        "com.amazon.avod.thirdpartyclient" to "Prime Video",
        "in.startv.hotstar" to "Disney+ Hotstar / JioHotstar",
        "com.disney.disneyplus" to "Disney+",
        "com.wbd.stream" to "Max",
        "com.sonyliv" to "SonyLIV",
        "com.graymatrix.did" to "ZEE5",
        "com.apple.atve.androidtv.appletv" to "Apple TV",
        "com.google.android.youtube" to "YouTube",
        "com.androidfung.drminfo" to "DRM Info"
    )

    fun scanCitPackages(context: Context): CitScanResult {
        val pm = context.packageManager
        val foundPkgs = mutableListOf<String>()
        val activities = mutableListOf<CitActivityInfo>()

        for (pkg in KNOWN_CIT_PACKAGES) {
            try {
                val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(
                        pkg,
                        PackageManager.PackageInfoFlags.of(PackageManager.GET_ACTIVITIES.toLong())
                    )
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(pkg, PackageManager.GET_ACTIVITIES)
                }
                foundPkgs.add(pkg)
                val acts = info.activities ?: emptyArray()
                for (act in acts) {
                    val name = act.name ?: continue
                    val score = scoreActivity(name, act.exported)
                    if (score > 0 || act.exported) {
                        val label = try {
                            act.loadLabel(pm)?.toString().orEmpty()
                        } catch (_: Throwable) {
                            ""
                        }
                        activities.add(
                            CitActivityInfo(
                                packageName = pkg,
                                className = name,
                                label = label,
                                exported = act.exported,
                                priorityScore = score
                            )
                        )
                    }
                }
            } catch (_: PackageManager.NameNotFoundException) {
                // Package not present on this build
            } catch (_: Throwable) {
                // Ignore visibility/security failures
            }
        }

        val sorted = activities.sortedWith(
            compareByDescending<CitActivityInfo> { it.exported }
                .thenByDescending { it.priorityScore }
                .thenBy { it.className }
        )
        return CitScanResult(foundPkgs, sorted)
    }

    private fun scoreActivity(className: String, exported: Boolean): Int {
        val lower = className.lowercase()
        var score = 0
        if (lower.contains("widevine")) score += 100
        if (lower.contains("cert")) score += 70
        if (lower.contains("drm")) score += 60
        if (lower.contains("keyinstall") || lower.contains("securitykey")) score += 60
        if (lower.contains("security")) score += 35
        if (lower.contains("citlauncher") || lower.contains("citmain") || lower.contains("citactivity")) score += 50
        if (lower.contains("mainactivity") || lower.contains("homepage")) score += 30
        if (lower.endsWith(".cit")) score += 40
        if (exported) score += 20
        return score
    }

    fun launchCit(context: Context, customComponent: String = ""): LaunchResult {
        val candidates = mutableListOf<ComponentName>()

        // 1. User-pinned component first
        parseComponent(customComponent)?.let { candidates.add(it) }

        // 2. Discovered exported activities (ranked)
        val scan = scanCitPackages(context)
        scan.activities.filter { it.exported }.forEach {
            val cn = ComponentName(it.packageName, it.className)
            if (cn !in candidates) candidates.add(cn)
        }

        // 3. Common known Xiaomi/MIUI CIT entry points
        val hardcoded = listOf(
            "com.miui.cit" to "com.miui.cit.ui.CitLauncherActivity",
            "com.miui.cit" to "com.miui.cit.CitMainActivity",
            "com.miui.cit" to "com.miui.cit.ui.MainActivity",
            "com.miui.cit" to "com.miui.cit.ui.KeyInstallActivity",
            "com.xiaomi.cit" to "com.xiaomi.cit.ui.CitLauncherActivity",
            "com.android.cit" to "com.android.cit.CitSplashActivity",
            "com.android.cit" to "com.android.cit.CitMainActivity"
        )
        for ((pkg, cls) in hardcoded) {
            val cn = ComponentName(pkg, cls)
            if (cn !in candidates) candidates.add(cn)
        }

        for (cn in candidates) {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                component = cn
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val started = tryStartActivity(context, intent)
            if (started) {
                return LaunchResult(
                    success = true,
                    openedFallbackSettings = false,
                    componentUsed = "${cn.packageName}/${cn.className}",
                    message = "Opened ${cn.className.substringAfterLast('.')}"
                )
            }
        }

        // 4. Fallback: About Tablet settings so user can tap Kernel Version 5×
        val aboutIntent = Intent(Settings.ACTION_DEVICE_INFO_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val openedAbout = tryStartActivity(context, aboutIntent)
        return if (openedAbout) {
            LaunchResult(
                success = false,
                openedFallbackSettings = true,
                componentUsed = null,
                message = "HyperOS blocked direct CIT launch (non-exported). Opened About Tablet — go to Detailed info & specs → tap Kernel version 5×."
            )
        } else {
            LaunchResult(
                success = false,
                openedFallbackSettings = false,
                componentUsed = null,
                message = "Could not open CIT or About Tablet settings on this build."
            )
        }
    }

    fun launchSpecificComponent(context: Context, componentString: String): LaunchResult {
        val cn = parseComponent(componentString)
            ?: return LaunchResult(false, false, null, "Invalid component format. Use package/activity.")
        val intent = Intent().apply {
            component = cn
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return if (tryStartActivity(context, intent)) {
            LaunchResult(true, false, componentString, "Launched ${cn.shortClassName}")
        } else {
            LaunchResult(
                false,
                false,
                componentString,
                "Blocked by HyperOS (activity is not exported). Use the ADB command below or About Tablet fallback."
            )
        }
    }

    fun openAboutTablet(context: Context): Boolean {
        return tryStartActivity(
            context,
            Intent(Settings.ACTION_DEVICE_INFO_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    fun openAppInfo(context: Context, packageName: String): Boolean {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return tryStartActivity(context, intent)
    }

    fun launchApp(context: Context, packageName: String): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return tryStartActivity(context, launchIntent)
    }

    fun openAccessibilitySettings(context: Context): Boolean {
        return tryStartActivity(
            context,
            Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    fun getInstalledStreamingApps(context: Context): List<StreamingAppInfo> {
        val pm = context.packageManager
        return STREAMING_PACKAGES.map { (pkg, name) ->
            val installed = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(pkg, 0)
                }
                true
            } catch (_: Throwable) {
                false
            }
            StreamingAppInfo(pkg, name, installed)
        }.sortedByDescending { it.installed }
    }

    fun buildAdbLaunchCommand(bestComponent: String?): String {
        val target = bestComponent?.takeIf { it.isNotBlank() }
            ?: "com.miui.cit/.ui.CitLauncherActivity"
        return "adb shell am start -n $target"
    }

    fun buildAdbClearStreamingCommand(apps: List<StreamingAppInfo>): String {
        val targets = apps.filter {
            it.installed && it.packageName != "com.androidfung.drminfo" && it.packageName != "com.google.android.youtube"
        }
        return if (targets.isEmpty()) {
            "adb shell pm clear com.netflix.mediaclient"
        } else {
            targets.joinToString("\n") { "adb shell pm clear ${it.packageName}" }
        }
    }

    private fun parseComponent(raw: String): ComponentName? {
        val trimmed = raw.trim()
        if (!trimmed.contains("/")) return null
        val parts = trimmed.split("/", limit = 2)
        val pkg = parts[0].trim()
        var cls = parts[1].trim()
        if (pkg.isBlank() || cls.isBlank()) return null
        if (cls.startsWith(".")) cls = pkg + cls
        return ComponentName(pkg, cls)
    }

    private fun tryStartActivity(context: Context, intent: Intent): Boolean {
        return try {
            context.startActivity(intent)
            true
        } catch (_: Throwable) {
            false
        }
    }
}
