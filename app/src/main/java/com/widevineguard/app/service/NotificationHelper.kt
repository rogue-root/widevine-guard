package com.widevineguard.app.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.widevineguard.app.MainActivity
import com.widevineguard.app.R
import com.widevineguard.app.data.WidevineSnapshot

object NotificationHelper {

    const val CHANNEL_ALERTS = "widevine_alerts"
    const val CHANNEL_STATUS = "widevine_status"
    const val EXTRA_ACTION = "extra_action"
    const val ACTION_OPEN_FIX = "open_fix"
    const val ACTION_RECHECK = "recheck"

    private const val NOTIF_ID_DROP = 1001
    private const val NOTIF_ID_RESTORE = 1002

    fun ensureChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        val alertChannel = NotificationChannel(
            CHANNEL_ALERTS,
            "Widevine Drop Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Alerts immediately when Widevine drops from L1 to L3."
        }

        val statusChannel = NotificationChannel(
            CHANNEL_STATUS,
            "Widevine Restored",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Notifies when Widevine L1 is restored."
        }

        manager.createNotificationChannel(alertChannel)
        manager.createNotificationChannel(statusChannel)
    }

    fun canPostNotifications(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun showDropNotification(context: Context, snapshot: WidevineSnapshot, previousLevel: String) {
        if (!canPostNotifications(context)) return
        ensureChannels(context)

        val openAppIntent = PendingIntent.getActivity(
            context,
            1,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_ACTION, ACTION_OPEN_FIX)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val recheckIntent = PendingIntent.getActivity(
            context,
            2,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_ACTION, ACTION_RECHECK)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val text = buildString {
            append("Dropped from ${previousLevel.ifBlank { "L1" }} to ${snapshot.securityLevel}. ")
            append("System ID: ${snapshot.systemId}. ")
            append("Tap Fix Now to refresh certificate in CIT.")
        }

        val notif = NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setSmallIcon(R.drawable.ic_notif_shield)
            .setContentTitle("Widevine L1 dropped to ${snapshot.securityLevel}")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent)
            .addAction(0, "Fix Now", openAppIntent)
            .addAction(0, "Re-check", recheckIntent)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIF_ID_DROP, notif)
        NotificationManagerCompat.from(context).cancel(NOTIF_ID_RESTORE)
    }

    fun showRestoredNotification(context: Context, snapshot: WidevineSnapshot) {
        if (!canPostNotifications(context)) return
        ensureChannels(context)

        val openAppIntent = PendingIntent.getActivity(
            context,
            3,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_ACTION, ACTION_OPEN_FIX)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val text = "Widevine is back to L1 (System ID: ${snapshot.systemId}). " +
            "If Netflix or Prime Video stays SD, open Fix tools to clear app data."

        val notif = NotificationCompat.Builder(context, CHANNEL_STATUS)
            .setSmallIcon(R.drawable.ic_tile_shield)
            .setContentTitle("Widevine L1 restored")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIF_ID_RESTORE, notif)
        NotificationManagerCompat.from(context).cancel(NOTIF_ID_DROP)
    }
}
