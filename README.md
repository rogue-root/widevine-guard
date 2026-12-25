# Widevine Guard

An Android utility built for the **Xiaomi Pad 6 (`pipa` / HyperOS & MIUI)** to monitor Widevine L1 → L3 drops, log the context behind each drop, and speed up recovery in CIT.

## What It Does
- **Live DRM Inspector**: Reads Widevine `securityLevel` (`L1`/`L3`), `systemId`, HDCP level, vendor, version, device ID hash, HyperOS/MIUI version, bootloader lock state, boot count, uptime, battery, and network.
- **Background Monitor & Post-Boot Check**: Periodic checks via `WorkManager` plus a 25-second post-reboot check (`BOOT_COMPLETED`) to catch drops that happen on startup.
- **Drop Alerts & Quick Settings Tile**: High-priority notifications when L1 drops to L3, and a `Widevine` tile for HyperOS Control Center showing live status.
- **CIT Quick-Fix Assistant**: Scans installed Xiaomi CIT packages/activities, supports pinning a custom component, provides an optional opt-in 20-second Accessibility helper (*Guided Auto-Fix*), falls back cleanly to **About Tablet**, lists installed streaming apps with 1-tap *App Info* shortcuts, and generates copyable ADB commands.
- **Diagnostic Timeline & Export**: Stores up to 300 events locally and exports a shareable report.

> **Hardware Limit:** Widevine L1 keys live inside Qualcomm's hardware-backed TEE. A non-root third-party app cannot silently rewrite L1 certificates in the background—this app detects drops immediately, helps identify the trigger, and streamlines recovery.

## Install on Xiaomi Pad 6
**Option A — Copy & install the APK directly**
1. Copy `app/build/outputs/apk/debug/app-debug.apk` to your Xiaomi Pad 6.
2. Tap it in File Manager and allow installing from that source when prompted.

**Option B — Install via ADB**
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Recommended HyperOS Setup (Important)
1. Open **Widevine Guard → Monitor → Allow** to enable drop alerts.
2. Tap **Open Widevine Guard App Info** → set **Battery saver** to **No restrictions**, and enable **Autostart** (if shown) so HyperOS does not kill background checks.
3. Swipe down **Control Center → Edit** and add the **Widevine** tile.

## Standard L1 Recovery Flow
1. Tap **Fix in CIT** (or **About Tablet → Detailed info & specs → tap Kernel version 5×**).
2. Open **Security Certificates update → Widevine Certification Update**.
3. Wait for success and **reboot** the tablet.
4. Open **Widevine Guard → Fix Tools → App Info** for Netflix / Prime Video / Hotstar and **Clear data** if playback is still SD.

## Rebuild from Source
Make sure JDK 17 and Android SDK (API 34) are installed and `ANDROID_HOME` / `JAVA_HOME` are configured (or open the project in Android Studio):
```bash
./gradlew assembleDebug
```
On Windows PowerShell:
```powershell
.\gradlew.bat assembleDebug
```
