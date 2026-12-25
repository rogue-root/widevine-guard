package com.widevineguard.app

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import com.widevineguard.app.data.AppPreferences
import com.widevineguard.app.data.CheckTrigger
import com.widevineguard.app.data.CitLauncher
import com.widevineguard.app.data.CitScanResult
import com.widevineguard.app.data.HistoryEvent
import com.widevineguard.app.data.HistoryStore
import com.widevineguard.app.data.StreamingAppInfo
import com.widevineguard.app.data.WidevineSnapshot
import com.widevineguard.app.service.NotificationHelper
import com.widevineguard.app.service.WidevineAccessibilityService
import com.widevineguard.app.service.WidevineCheckRunner
import com.widevineguard.app.service.WidevineCheckWorker
import com.widevineguard.app.ui.AppTab
import com.widevineguard.app.ui.WidevineGuardUiState
import com.widevineguard.app.ui.WidevineGuardScreen
import com.widevineguard.app.ui.theme.WidevineGuardTheme

class MainActivity : ComponentActivity() {

    private lateinit var prefs: AppPreferences
    private lateinit var historyStore: HistoryStore

    private var selectedTab by mutableStateOf(AppTab.STATUS)
    private var snapshot by mutableStateOf<WidevineSnapshot?>(null)
    private var history by mutableStateOf<List<HistoryEvent>>(emptyList())
    private var citScan by mutableStateOf(CitScanResult(emptyList(), emptyList()))
    private var streamingApps by mutableStateOf<List<StreamingAppInfo>>(emptyList())
    private var statusBanner by mutableStateOf<String?>(null)
    private var hasNotifPermission by mutableStateOf(false)
    private var accessibilityEnabled by mutableStateOf(false)

    private var intervalMinutes by mutableIntStateOf(30)
    private var checkOnBoot by mutableStateOf(true)
    private var notifyOnDrop by mutableStateOf(true)
    private var notifyOnRestore by mutableStateOf(true)
    private var logRoutineChecks by mutableStateOf(false)
    private var customCitComponent by mutableStateOf("")

    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted || NotificationHelper.canPostNotifications(this)
        if (granted) {
            toast("Drop alerts enabled")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        prefs = AppPreferences(this)
        historyStore = HistoryStore(this)
        loadPrefsIntoState()
        handleIncomingIntent(intent)
        refreshAll(CheckTrigger.APP_OPEN, forceLog = false)

        setContent {
            WidevineGuardTheme {
                WidevineGuardScreen(
                    state = WidevineGuardUiState(
                        selectedTab = selectedTab,
                        snapshot = snapshot,
                        history = history,
                        citScan = citScan,
                        streamingApps = streamingApps,
                        statusBanner = statusBanner,
                        hasNotificationPermission = hasNotifPermission,
                        accessibilityEnabled = accessibilityEnabled,
                        intervalMinutes = intervalMinutes,
                        checkOnBoot = checkOnBoot,
                        notifyOnDrop = notifyOnDrop,
                        notifyOnRestore = notifyOnRestore,
                        logRoutineChecks = logRoutineChecks,
                        customCitComponent = customCitComponent
                    ),
                    onSelectTab = { selectedTab = it },
                    onDismissBanner = { statusBanner = null },
                    onCheckNow = {
                        val s = refreshAll(CheckTrigger.MANUAL, forceLog = true)
                        toast("Checked: Widevine ${s.securityLevel}")
                    },
                    onOpenCit = {
                        val result = CitLauncher.launchCit(this, customCitComponent)
                        statusBanner = result.message
                    },
                    onGuidedAutoFix = {
                        if (!WidevineAccessibilityService.isServiceEnabled(this)) {
                            statusBanner = "Enable 'Widevine Guard CIT Assistant' in Accessibility settings first. It stays idle until you tap Guided Auto-Fix (20s window)."
                            CitLauncher.openAccessibilitySettings(this)
                        } else {
                            WidevineAccessibilityService.armOneShotSession(20_000L)
                            val result = CitLauncher.launchCit(this, customCitComponent)
                            statusBanner = if (result.success) {
                                "Assistant armed for 20s — searching CIT menu for Widevine update…"
                            } else {
                                "${result.message} (Assistant armed for 20s once you enter CIT.)"
                            }
                        }
                    },
                    onOpenAboutTablet = {
                        if (!CitLauncher.openAboutTablet(this)) {
                            toast("Could not open About Tablet settings")
                        }
                    },
                    onTestCitComponent = { component ->
                        val result = CitLauncher.launchSpecificComponent(this, component)
                        statusBanner = result.message
                    },
                    onPinCitComponent = { component ->
                        customCitComponent = component.trim()
                        prefs.customCitComponent = customCitComponent
                        toast(if (customCitComponent.isBlank()) "Cleared pinned CIT component" else "Pinned CIT component")
                    },
                    onRescanCit = {
                        citScan = CitLauncher.scanCitPackages(this)
                        streamingApps = CitLauncher.getInstalledStreamingApps(this)
                        toast("Scanned ${citScan.foundPackages.size} CIT package(s)")
                    },
                    onOpenAppInfo = { pkg ->
                        if (!CitLauncher.openAppInfo(this, pkg)) toast("Unable to open App Info")
                    },
                    onLaunchApp = { pkg ->
                        if (!CitLauncher.launchApp(this, pkg)) toast("Unable to launch app")
                    },
                    onCopyText = { label, text ->
                        copyToClipboard(label, text)
                    },
                    onShareReport = {
                        val report = historyStore.exportReport(snapshot)
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Widevine Guard Diagnostic Report")
                            putExtra(Intent.EXTRA_TEXT, report)
                        }
                        startActivity(Intent.createChooser(shareIntent, "Share Diagnostic Report"))
                    },
                    onCopyReport = {
                        copyToClipboard("Widevine Report", historyStore.exportReport(snapshot))
                    },
                    onClearHistory = {
                        historyStore.clear()
                        history = emptyList()
                        toast("Event log cleared")
                    },
                    onRequestNotificationPermission = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            hasNotifPermission = NotificationHelper.canPostNotifications(this)
                        }
                    },
                    onSetInterval = { mins ->
                        intervalMinutes = mins
                        prefs.monitorIntervalMinutes = mins
                        WidevineCheckWorker.syncSchedule(this, mins)
                        toast(if (mins <= 0) "Background monitor paused" else "Checking every $mins min")
                    },
                    onToggleCheckOnBoot = { enabled ->
                        checkOnBoot = enabled
                        prefs.checkOnBoot = enabled
                    },
                    onToggleNotifyOnDrop = { enabled ->
                        notifyOnDrop = enabled
                        prefs.notifyOnDrop = enabled
                    },
                    onToggleNotifyOnRestore = { enabled ->
                        notifyOnRestore = enabled
                        prefs.notifyOnRestore = enabled
                    },
                    onToggleLogRoutine = { enabled ->
                        logRoutineChecks = enabled
                        prefs.logRoutineChecks = enabled
                    },
                    onOpenAccessibilitySettings = {
                        CitLauncher.openAccessibilitySettings(this)
                    },
                    onOpenSelfAppInfo = {
                        CitLauncher.openAppInfo(this, packageName)
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingIntent(intent)
        refreshAll(CheckTrigger.NOTIFICATION, forceLog = false)
    }

    override fun onResume() {
        super.onResume()
        hasNotifPermission = NotificationHelper.canPostNotifications(this)
        accessibilityEnabled = WidevineAccessibilityService.isServiceEnabled(this)
        // Re-check Widevine quietly on resume so returning from CIT/reboot reflects immediately
        snapshot = WidevineCheckRunner.runCheck(this, CheckTrigger.APP_OPEN, forceLog = false)
        history = historyStore.loadAll()
        streamingApps = CitLauncher.getInstalledStreamingApps(this)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        val action = intent?.getStringExtra(NotificationHelper.EXTRA_ACTION) ?: return
        when (action) {
            NotificationHelper.ACTION_OPEN_FIX -> selectedTab = AppTab.FIX
            NotificationHelper.ACTION_RECHECK -> {
                selectedTab = AppTab.STATUS
                refreshAll(CheckTrigger.NOTIFICATION, forceLog = true)
            }
        }
    }

    private fun loadPrefsIntoState() {
        intervalMinutes = prefs.monitorIntervalMinutes
        checkOnBoot = prefs.checkOnBoot
        notifyOnDrop = prefs.notifyOnDrop
        notifyOnRestore = prefs.notifyOnRestore
        logRoutineChecks = prefs.logRoutineChecks
        customCitComponent = prefs.customCitComponent
    }

    private fun refreshAll(trigger: CheckTrigger, forceLog: Boolean): WidevineSnapshot {
        val s = WidevineCheckRunner.runCheck(this, trigger, forceLog = forceLog)
        snapshot = s
        history = historyStore.loadAll()
        citScan = CitLauncher.scanCitPackages(this)
        streamingApps = CitLauncher.getInstalledStreamingApps(this)
        hasNotifPermission = NotificationHelper.canPostNotifications(this)
        accessibilityEnabled = WidevineAccessibilityService.isServiceEnabled(this)
        return s
    }

    private fun copyToClipboard(label: String, text: String) {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
        toast("Copied $label")
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
