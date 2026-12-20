package com.example.splittap

import android.content.Intent
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast

class SplitTileService : TileService() {
    override fun onClick() {
        super.onClick()
        if (SplitAccessibilityService.toggle()) {
            qsTile?.state = Tile.STATE_ACTIVE
            qsTile?.updateTile()
        } else {
            Toast.makeText(this, "Activa primero el servicio de accesibilidad de SplitTap.", Toast.LENGTH_LONG).show()
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivityAndCollapse(intent)
        }
    }
}
