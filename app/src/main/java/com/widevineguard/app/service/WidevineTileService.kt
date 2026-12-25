package com.widevineguard.app.service

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.widevineguard.app.MainActivity
import com.widevineguard.app.data.CheckTrigger

class WidevineTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        refreshTile()
    }

    override fun onClick() {
        super.onClick()
        val snapshot = WidevineCheckRunner.runCheck(this, CheckTrigger.TILE, forceLog = false)
        updateTileState(snapshot.securityLevel, snapshot.systemId)

        // If Widevine dropped, open the Fix screen right away for 1-tap CIT launch
        if (!snapshot.isL1) {
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(NotificationHelper.EXTRA_ACTION, NotificationHelper.ACTION_OPEN_FIX)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                val pending = PendingIntent.getActivity(
                    this,
                    10,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                startActivityAndCollapse(pending)
            } else {
                @Suppress("DEPRECATION")
                startActivityAndCollapse(intent)
            }
        }
    }

    private fun refreshTile() {
        val snapshot = WidevineCheckRunner.runCheck(this, CheckTrigger.TILE, forceLog = false)
        updateTileState(snapshot.securityLevel, snapshot.systemId)
    }

    private fun updateTileState(level: String, systemId: String) {
        val tile = qsTile ?: return
        val isL1 = level.equals("L1", ignoreCase = true)
        tile.label = if (isL1) "Widevine L1" else "Widevine $level"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = if (isL1) "HD Ready" else "Tap to fix"
        }
        tile.state = if (isL1) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.contentDescription = "Widevine $level, System ID $systemId"
        tile.updateTile()
    }
}
