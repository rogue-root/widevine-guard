package com.widevineguard.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Launch
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.widevineguard.app.data.AppPreferences
import com.widevineguard.app.data.CitActivityInfo
import com.widevineguard.app.data.CitLauncher
import com.widevineguard.app.data.CitScanResult
import com.widevineguard.app.data.HistoryEvent
import com.widevineguard.app.data.HistoryStore
import com.widevineguard.app.data.StreamingAppInfo
import com.widevineguard.app.data.WidevineSnapshot
import com.widevineguard.app.ui.theme.Amber
import com.widevineguard.app.ui.theme.AmberBg
import com.widevineguard.app.ui.theme.AmberLight
import com.widevineguard.app.ui.theme.Coral
import com.widevineguard.app.ui.theme.CoralBg
import com.widevineguard.app.ui.theme.CoralLight
import com.widevineguard.app.ui.theme.Emerald
import com.widevineguard.app.ui.theme.EmeraldBg
import com.widevineguard.app.ui.theme.EmeraldLight
import com.widevineguard.app.ui.theme.Sky
import com.widevineguard.app.ui.theme.SlateBg
import com.widevineguard.app.ui.theme.SlateBorder
import com.widevineguard.app.ui.theme.SlateCard
import com.widevineguard.app.ui.theme.SlateCardAlt
import com.widevineguard.app.ui.theme.SlateSurface
import com.widevineguard.app.ui.theme.TextPrimary
import com.widevineguard.app.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AppTab(val label: String, val icon: ImageVector) {
    STATUS("Status", Icons.Rounded.Shield),
    FIX("Fix Tools", Icons.Rounded.Build),
    HISTORY("History", Icons.Rounded.History),
    MONITOR("Monitor", Icons.Rounded.Tune)
}

data class WidevineGuardUiState(
    val selectedTab: AppTab,
    val snapshot: WidevineSnapshot?,
    val history: List<HistoryEvent>,
    val citScan: CitScanResult,
    val streamingApps: List<StreamingAppInfo>,
    val statusBanner: String?,
    val hasNotificationPermission: Boolean,
    val accessibilityEnabled: Boolean,
    val intervalMinutes: Int,
    val checkOnBoot: Boolean,
    val notifyOnDrop: Boolean,
    val notifyOnRestore: Boolean,
    val logRoutineChecks: Boolean,
    val customCitComponent: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidevineGuardScreen(
    state: WidevineGuardUiState,
    onSelectTab: (AppTab) -> Unit,
    onDismissBanner: () -> Unit,
    onCheckNow: () -> Unit,
    onOpenCit: () -> Unit,
    onGuidedAutoFix: () -> Unit,
    onOpenAboutTablet: () -> Unit,
    onTestCitComponent: (String) -> Unit,
    onPinCitComponent: (String) -> Unit,
    onRescanCit: () -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onLaunchApp: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onShareReport: () -> Unit,
    onCopyReport: () -> Unit,
    onClearHistory: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onSetInterval: (Int) -> Unit,
    onToggleCheckOnBoot: (Boolean) -> Unit,
    onToggleNotifyOnDrop: (Boolean) -> Unit,
    onToggleNotifyOnRestore: (Boolean) -> Unit,
    onToggleLogRoutine: (Boolean) -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenSelfAppInfo: () -> Unit
) {
    Scaffold(
        containerColor = SlateBg,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SlateSurface,
                    titleContentColor = TextPrimary
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = if (state.snapshot?.isL1 == true) EmeraldLight else AmberLight,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Widevine Guard",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = state.snapshot?.let { "${it.deviceCodename} • ${it.osDisplay}" }
                                    ?: "DRM Monitor & CIT Assistant",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onCheckNow) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Check Now",
                            tint = TextPrimary
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = SlateSurface) {
                AppTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = state.selectedTab == tab,
                        onClick = { onSelectTab(tab) },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 980.dp)
            ) {
                if (state.statusBanner != null) {
                    BannerNotice(
                        message = state.statusBanner,
                        onDismiss = onDismissBanner
                    )
                }

                when (state.selectedTab) {
                    AppTab.STATUS -> StatusTab(
                        state = state,
                        onCheckNow = onCheckNow,
                        onOpenCit = onOpenCit,
                        onGoToFixTab = { onSelectTab(AppTab.FIX) }
                    )
                    AppTab.FIX -> FixToolsTab(
                        state = state,
                        onOpenCit = onOpenCit,
                        onGuidedAutoFix = onGuidedAutoFix,
                        onOpenAboutTablet = onOpenAboutTablet,
                        onTestCitComponent = onTestCitComponent,
                        onPinCitComponent = onPinCitComponent,
                        onRescanCit = onRescanCit,
                        onOpenAppInfo = onOpenAppInfo,
                        onLaunchApp = onLaunchApp,
                        onCopyText = onCopyText,
                        onOpenAccessibilitySettings = onOpenAccessibilitySettings
                    )
                    AppTab.HISTORY -> HistoryTab(
                        history = state.history,
                        onShareReport = onShareReport,
                        onCopyReport = onCopyReport,
                        onClearHistory = onClearHistory
                    )
                    AppTab.MONITOR -> MonitorTab(
                        state = state,
                        onRequestNotificationPermission = onRequestNotificationPermission,
                        onSetInterval = onSetInterval,
                        onToggleCheckOnBoot = onToggleCheckOnBoot,
                        onToggleNotifyOnDrop = onToggleNotifyOnDrop,
                        onToggleNotifyOnRestore = onToggleNotifyOnRestore,
                        onToggleLogRoutine = onToggleLogRoutine,
                        onPinCitComponent = onPinCitComponent,
                        onOpenSelfAppInfo = onOpenSelfAppInfo
                    )
                }
            }
        }
    }
}

@Composable
private fun BannerNotice(message: String, onDismiss: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        color = SlateCardAlt,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = Sky,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss",
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun StatusTab(
    state: WidevineGuardUiState,
    onCheckNow: () -> Unit,
    onOpenCit: () -> Unit,
    onGoToFixTab: () -> Unit
) {
    val snap = state.snapshot
    val drops = state.history.count { it.eventType == "DROP" }
    val restores = state.history.count { it.eventType == "RESTORED" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            HeroStatusCard(
                snapshot = snap,
                onCheckNow = onCheckNow,
                onOpenCit = onOpenCit,
                onGoToFixTab = onGoToFixTab
            )
        }

        // Diagnostic warnings if anything notable is found
        if (snap != null && snap.bootloaderStatus.contains("Unlocked", ignoreCase = true)) {
            item {
                WarningCard(
                    title = "Unlocked bootloader detected",
                    body = "On Xiaomi Pad 6, an unlocked bootloader frequently prevents Widevine L1 from sticking after updates or reboots."
                )
            }
        }
        if (snap != null && (snap.systemId == "0" || snap.systemId == "N/A")) {
            item {
                WarningCard(
                    title = "System ID is ${snap.systemId}",
                    body = "A zero or missing System ID usually indicates a provisioning/TEE sync failure. Try refreshing the certificate in CIT and rebooting."
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MiniStatCard(
                    label = "Drops Logged",
                    value = drops.toString(),
                    accent = if (drops > 0) CoralLight else EmeraldLight,
                    modifier = Modifier.weight(1f)
                )
                MiniStatCard(
                    label = "Restores",
                    value = restores.toString(),
                    accent = EmeraldLight,
                    modifier = Modifier.weight(1f)
                )
                MiniStatCard(
                    label = "Boot Count",
                    value = if (snap != null && snap.bootCount >= 0) "#${snap.bootCount}" else "—",
                    accent = Sky,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (snap != null) {
            item {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val isWide = maxWidth >= 600.dp
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            DrmDetailsCard(snap, Modifier.weight(1f))
                            DeviceDetailsCard(snap, Modifier.weight(1f))
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            DrmDetailsCard(snap, Modifier.fillMaxWidth())
                            DeviceDetailsCard(snap, Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "How Widevine Guard Helps",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Widevine L1 keys live in Qualcomm's hardware TEE, so non-root apps cannot rewrite them silently. This app catches L1 → L3 drops automatically (including right after reboot), logs the context so you can spot the trigger, and gets you into CIT + streaming app resets in seconds.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroStatusCard(
    snapshot: WidevineSnapshot?,
    onCheckNow: () -> Unit,
    onOpenCit: () -> Unit,
    onGoToFixTab: () -> Unit
) {
    val isL1 = snapshot?.isL1 == true
    val isError = snapshot == null || snapshot.errorMessage != null || snapshot.securityLevel == "ERROR"
    val bgColor = when {
        isL1 -> EmeraldBg
        isError -> AmberBg
        else -> CoralBg
    }
    val accent = when {
        isL1 -> EmeraldLight
        isError -> AmberLight
        else -> CoralLight
    }
    val headline = when {
        snapshot == null -> "Checking Widevine…"
        isL1 -> "Widevine L1 — Active"
        snapshot.isL3 -> "Dropped to Widevine L3"
        else -> "Widevine ${snapshot.securityLevel}"
    }
    val subtitle = when {
        snapshot == null -> "Querying MediaDrm HAL"
        isL1 -> "Full HD / HDR streaming ready (System ID ${snapshot.systemId})"
        snapshot.isL3 -> "Streaming apps are capped at SD (480p). Refresh certificate in CIT and reboot."
        else -> snapshot.errorMessage ?: snapshot.description
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = bgColor),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isL1) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = headline,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            if (snapshot != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Last checked: ${formatTimestamp(snapshot.timestampMs)} • Uptime: ${HistoryStore.formatUptime(snapshot.uptimeMinutes)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f)
                )
            }

            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = if (isL1) onCheckNow else onOpenCit,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = Color(0xFF0B1120)
                    )
                ) {
                    Icon(
                        imageVector = if (isL1) Icons.Rounded.Refresh else Icons.Rounded.Build,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(if (isL1) "Check Now" else "Fix in CIT")
                }

                OutlinedButton(
                    onClick = if (isL1) onGoToFixTab else onCheckNow,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                ) {
                    Text(if (isL1) "Fix Tools" else "Re-check")
                }
            }
        }
    }
}

@Composable
private fun WarningCard(title: String, body: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = AmberBg.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Amber.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = AmberLight,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = AmberLight
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
private fun MiniStatCard(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun DrmDetailsCard(snap: WidevineSnapshot, modifier: Modifier = Modifier) {
    DetailCard("Widevine DRM Info", modifier) {
        DetailRow("Security Level", snap.securityLevel, highlight = if (snap.isL1) EmeraldLight else CoralLight)
        DetailRow("System ID", snap.systemId)
        DetailRow("HDCP Level", snap.hdcpLevel)
        DetailRow("Max HDCP", snap.maxHdcpLevel)
        DetailRow("Vendor", snap.vendor)
        DetailRow("Version", snap.version)
        DetailRow("Device ID Hash", snap.deviceIdHash, mono = true)
    }
}

@Composable
private fun DeviceDetailsCard(snap: WidevineSnapshot, modifier: Modifier = Modifier) {
    DetailCard("Device & HyperOS", modifier) {
        DetailRow("Codename", snap.deviceCodename)
        DetailRow("OS Build", snap.osDisplay)
        DetailRow("Android", snap.androidVersion)
        DetailRow("Security Patch", snap.securityPatch)
        DetailRow("Bootloader", snap.bootloaderStatus)
        DetailRow("Battery", if (snap.batteryPercent >= 0) "${snap.batteryPercent}%${if (snap.isCharging) " (Charging)" else ""}" else "Unknown")
        DetailRow("Network", snap.networkType)
    }
}

@Composable
private fun DetailCard(title: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    highlight: Color = TextPrimary,
    mono: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default,
            color = highlight,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FixToolsTab(
    state: WidevineGuardUiState,
    onOpenCit: () -> Unit,
    onGuidedAutoFix: () -> Unit,
    onOpenAboutTablet: () -> Unit,
    onTestCitComponent: (String) -> Unit,
    onPinCitComponent: (String) -> Unit,
    onRescanCit: () -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onLaunchApp: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onOpenAccessibilitySettings: () -> Unit
) {
    val bestComponent = state.customCitComponent.ifBlank {
        state.citScan.activities.firstOrNull()?.componentString
    }
    val adbLaunchCmd = remember(bestComponent) { CitLauncher.buildAdbLaunchCommand(bestComponent) }
    val adbClearCmd = remember(state.streamingApps) { CitLauncher.buildAdbClearStreamingCommand(state.streamingApps) }
    val adbLogcatCmd = "adb logcat -c && adb logcat | grep -iE \"widevine|mediadrm|oemcrypto|cit\""

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Step 1: CIT Refresh
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Step 1 — Refresh Widevine Certificate in CIT",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Inside CIT, open Security Certificates update → Widevine Certification Update → wait for success → Reboot your Pad 6.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(onClick = onOpenCit) {
                            Icon(Icons.Rounded.Build, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Open CIT")
                        }
                        OutlinedButton(onClick = onGuidedAutoFix) {
                            Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (state.accessibilityEnabled) "Guided Auto-Fix" else "Enable Auto-Fix")
                        }
                        OutlinedButton(onClick = onOpenAboutTablet) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("About Tablet")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (state.accessibilityEnabled) {
                                "Optional CIT Assistant: Enabled (only active for 20s when triggered)"
                            } else {
                                "Optional CIT Assistant: Off (tap Enable Auto-Fix if you want 1-tap menu navigation)"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.accessibilityEnabled) EmeraldLight else TextSecondary,
                            modifier = Modifier.weight(1f)
                        )
                        if (state.accessibilityEnabled) {
                            TextButton(onClick = onOpenAccessibilitySettings) {
                                Text("Manage")
                            }
                        }
                    }
                }
            }
        }

        // Step 2: Streaming apps reset
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Step 2 — Reset Streaming App Cache After Reboot",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Android blocks non-root apps from clearing other apps' data silently. Tap App Info → Storage → Clear data for each app that still plays SD.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    val installedApps = state.streamingApps.filter { it.installed }
                    if (installedApps.isEmpty()) {
                        Text(
                            text = "No supported streaming apps detected on this device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    } else {
                        installedApps.forEachIndexed { idx, app ->
                            if (idx > 0) HorizontalDivider(color = SlateBorder.copy(alpha = 0.5f))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = app.displayName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = app.packageName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                                TextButton(onClick = { onOpenAppInfo(app.packageName) }) {
                                    Text("App Info")
                                }
                                IconButton(onClick = { onLaunchApp(app.packageName) }) {
                                    Icon(
                                        Icons.Rounded.Launch,
                                        contentDescription = "Open ${app.displayName}",
                                        tint = Sky,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Step 3: CIT Scanner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Detected CIT Activities",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = if (state.citScan.foundPackages.isEmpty()) {
                                    "No standard CIT packages visible on this build."
                                } else {
                                    "Found: ${state.citScan.foundPackages.joinToString(", ")}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        TextButton(onClick = onRescanCit) {
                            Text("Rescan")
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    val preview = state.citScan.activities.take(10)
                    if (preview.isEmpty()) {
                        Text(
                            text = "If CIT is hidden or non-exported, use About Tablet → Detailed info & specs → tap Kernel version 5×, or run the ADB command below.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    } else {
                        preview.forEachIndexed { idx, act ->
                            if (idx > 0) HorizontalDivider(color = SlateBorder.copy(alpha = 0.5f))
                            CitActivityRow(
                                info = act,
                                isPinned = state.customCitComponent == act.componentString,
                                onTest = { onTestCitComponent(act.componentString) },
                                onPin = {
                                    val next = if (state.customCitComponent == act.componentString) "" else act.componentString
                                    onPinCitComponent(next)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Step 4: Copyable ADB Helper Commands
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Terminal, contentDescription = null, tint = Sky, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Optional PC / ADB Commands",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                    CommandSnippet("Launch CIT directly (even if non-exported)", adbLaunchCmd) {
                        onCopyText("ADB launch command", adbLaunchCmd)
                    }
                    CommandSnippet("Clear streaming app data in one step", adbClearCmd) {
                        onCopyText("ADB clear command", adbClearCmd)
                    }
                    CommandSnippet("Capture Widevine / DRM errors in logcat", adbLogcatCmd) {
                        onCopyText("ADB logcat command", adbLogcatCmd)
                    }
                }
            }
        }
    }
}

@Composable
private fun CitActivityRow(
    info: CitActivityInfo,
    isPinned: Boolean,
    onTest: () -> Unit,
    onPin: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = info.className.substringAfterLast('.'),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (info.exported) EmeraldBg else SlateCardAlt)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (info.exported) "Exported" else "Locked",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (info.exported) EmeraldLight else TextSecondary
                    )
                }
            }
            Text(
                text = info.componentString,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = onPin) {
            Icon(
                imageVector = Icons.Rounded.PushPin,
                contentDescription = "Pin",
                tint = if (isPinned) EmeraldLight else TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
        TextButton(onClick = onTest) {
            Text("Try")
        }
    }
}

@Composable
private fun CommandSnippet(label: String, command: String, onCopy: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SlateBg)
            .border(1.dp, SlateBorder, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = "Copy",
                tint = Sky,
                modifier = Modifier
                    .size(18.dp)
                    .clickable { onCopy() }
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = command,
            style = MaterialTheme.typography.bodySmall,
            fontFamily = FontFamily.Monospace,
            color = EmeraldLight
        )
    }
}

@Composable
private fun HistoryTab(
    history: List<HistoryEvent>,
    onShareReport: () -> Unit,
    onCopyReport: () -> Unit,
    onClearHistory: () -> Unit
) {
    val drops = history.count { it.eventType == "DROP" }
    val restores = history.count { it.eventType == "RESTORED" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Drop & Restore Timeline",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${history.size} events • $drops drop(s) • $restores restore(s)",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = onShareReport) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Share Report")
                        }
                        OutlinedButton(onClick = onCopyReport) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Copy")
                        }
                        if (history.isNotEmpty()) {
                            IconButton(onClick = onClearHistory) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = "Clear Log",
                                    tint = CoralLight
                                )
                            }
                        }
                    }
                }
            }
        }

        if (history.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateCard),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "No events recorded yet. Widevine Guard logs initial checks, drops, restores, boot checks, and System ID changes automatically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(history) { event ->
                HistoryEventCard(event)
            }
        }
    }
}

@Composable
private fun HistoryEventCard(event: HistoryEvent) {
    val badgeColor = when (event.eventType) {
        "DROP" -> CoralLight
        "RESTORED" -> EmeraldLight
        "ERROR" -> AmberLight
        else -> Sky
    }
    val badgeBg = when (event.eventType) {
        "DROP" -> CoralBg
        "RESTORED" -> EmeraldBg
        "ERROR" -> AmberBg
        else -> SlateCardAlt
    }
    val transition = if (event.previousLevel.isNotBlank() && event.previousLevel != event.currentLevel) {
        "${event.previousLevel} → ${event.currentLevel}"
    } else {
        event.currentLevel
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(badgeBg)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = event.eventType,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = badgeColor
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = transition,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                }
                Text(
                    text = formatTimestamp(event.timestampMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Trigger: ${event.trigger} • SysID: ${event.systemId} • Boot #${event.bootCount} • Up ${HistoryStore.formatUptime(event.uptimeMinutes)}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Text(
                text = "${event.osDisplay} • Battery ${if (event.batteryPercent >= 0) "${event.batteryPercent}%" else "?"} • ${event.networkType}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary.copy(alpha = 0.85f)
            )
            if (event.note.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = event.note,
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberLight
                )
            }
        }
    }
}

@Composable
private fun MonitorTab(
    state: WidevineGuardUiState,
    onRequestNotificationPermission: () -> Unit,
    onSetInterval: (Int) -> Unit,
    onToggleCheckOnBoot: (Boolean) -> Unit,
    onToggleNotifyOnDrop: (Boolean) -> Unit,
    onToggleNotifyOnRestore: (Boolean) -> Unit,
    onToggleLogRoutine: (Boolean) -> Unit,
    onPinCitComponent: (String) -> Unit,
    onOpenSelfAppInfo: () -> Unit
) {
    var citInput by remember(state.customCitComponent) { mutableStateOf(state.customCitComponent) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!state.hasNotificationPermission) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AmberBg),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = AmberLight)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Enable Drop Alerts",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                "Allow notifications so Widevine Guard warns you immediately when L1 drops to L3.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = onRequestNotificationPermission) {
                            Text("Allow")
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Background Check Interval",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Checking MediaDrm is lightweight and uses negligible battery.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppPreferences.INTERVAL_OPTIONS.forEach { (mins, label) ->
                            FilterChip(
                                selected = state.intervalMinutes == mins,
                                onClick = { onSetInterval(mins) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Monitoring Rules",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(8.dp))
                    SwitchRow(
                        title = "Check after reboot",
                        subtitle = "Runs 25 seconds after startup to catch post-boot L3 drops",
                        checked = state.checkOnBoot,
                        onCheckedChange = onToggleCheckOnBoot
                    )
                    HorizontalDivider(color = SlateBorder.copy(alpha = 0.5f))
                    SwitchRow(
                        title = "Alert on drop to L3",
                        subtitle = "High-priority notification with Fix Now action",
                        checked = state.notifyOnDrop,
                        onCheckedChange = onToggleNotifyOnDrop
                    )
                    HorizontalDivider(color = SlateBorder.copy(alpha = 0.5f))
                    SwitchRow(
                        title = "Notify when L1 is restored",
                        subtitle = "Reminds you to clear streaming app data if needed",
                        checked = state.notifyOnRestore,
                        onCheckedChange = onToggleNotifyOnRestore
                    )
                    HorizontalDivider(color = SlateBorder.copy(alpha = 0.5f))
                    SwitchRow(
                        title = "Log routine unchanged checks",
                        subtitle = "Off by default to keep the timeline focused on drops/restores",
                        checked = state.logRoutineChecks,
                        onCheckedChange = onToggleLogRoutine
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Custom CIT Activity Override",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Optional: pin a specific component (package/activity) found in Fix Tools.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = citInput,
                        onValueChange = { citInput = it },
                        placeholder = { Text("com.miui.cit/.ui.CitLauncherActivity") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onPinCitComponent(citInput) }) {
                            Text("Save")
                        }
                        OutlinedButton(onClick = {
                            citInput = ""
                            onPinCitComponent("")
                        }) {
                            Text("Clear")
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "HyperOS Reliability Tip",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Sky
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "HyperOS aggressively kills background workers. For reliable drop detection and post-boot checks, open Widevine Guard's App Info, set Battery saver to 'No restrictions', and enable 'Autostart' if shown.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(onClick = onOpenSelfAppInfo) {
                        Text("Open Widevine Guard App Info")
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Quick Settings Tile",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = EmeraldLight
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Swipe down HyperOS Control Center → Edit → add the 'Widevine' tile for a live L1 / L3 indicator and 1-tap check.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

private fun formatTimestamp(ms: Long): String {
    if (ms <= 0L) return "Never"
    val fmt = SimpleDateFormat("MMM d, HH:mm:ss", Locale.getDefault())
    return fmt.format(Date(ms))
}
