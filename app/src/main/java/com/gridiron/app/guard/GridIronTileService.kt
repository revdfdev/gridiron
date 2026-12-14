package com.gridiron.app.guard

import android.app.PendingIntent
import android.content.Intent
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.core.service.quicksettings.PendingIntentActivityWrapper
import androidx.core.service.quicksettings.TileServiceCompat
import com.gridiron.app.R
import com.gridiron.app.data.GridIronRepository
import com.gridiron.app.data.ModeSwitchResult
import com.gridiron.app.data.PhoneMode
import com.gridiron.app.ui.main.MainActivity

class GridIronTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        refreshTile()
    }

    override fun onClick() {
        super.onClick()
        val repo = GridIronRepository.getInstance(applicationContext)
        val state = repo.currentState()

        if (state.activeMode == PhoneMode.KIDS || !state.hasPin) {
            openMainApp()
            return
        }

        val nextMode = when (state.activeMode) {
            PhoneMode.NORMAL -> PhoneMode.BUSY
            PhoneMode.BUSY -> PhoneMode.KIDS
            PhoneMode.HARDCORE -> PhoneMode.NORMAL
            PhoneMode.KIDS -> PhoneMode.NORMAL
        }

        val result = repo.switchMode(nextMode)
        if (result != ModeSwitchResult.Success) {
            openMainApp()
        } else {
            SystemEffectsController.syncForState(this, repo.currentState())
            refreshTile()
        }
    }

    private fun refreshTile() {
        val tile = qsTile ?: return
        val state = GridIronRepository.getInstance(applicationContext).currentState()
        tile.label = getString(R.string.tile_label)
        tile.subtitle = when (state.activeMode) {
            PhoneMode.NORMAL -> getString(R.string.mode_normal)
            PhoneMode.BUSY -> getString(R.string.mode_busy)
            PhoneMode.HARDCORE -> getString(R.string.mode_hardcore)
            PhoneMode.KIDS -> getString(R.string.mode_kids)
        }
        tile.state = if (state.activeMode == PhoneMode.NORMAL) {
            Tile.STATE_INACTIVE
        } else {
            Tile.STATE_ACTIVE
        }
        tile.updateTile()
    }

    private fun openMainApp() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val wrapper = PendingIntentActivityWrapper(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT,
            false,
        )
        TileServiceCompat.startActivityAndCollapse(this, wrapper)
    }
}
