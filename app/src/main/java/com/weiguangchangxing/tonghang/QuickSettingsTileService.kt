package com.weiguangchangxing.tonghang

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.weiguangchangxing.tonghang.core.FeatureCatalog
import com.weiguangchangxing.tonghang.core.FeatureToggleRepository
import com.weiguangchangxing.tonghang.core.LocalUsageAnalytics

class QuickSettingsTileService : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        updateTileState()
    }

    override fun onClick() {
        super.onClick()
        val featureToggleRepository = FeatureToggleRepository(this)
        val analytics = LocalUsageAnalytics(this)
        if (featureToggleRepository.isEnabled(FeatureCatalog.quickSettingsTile.key)) {
            analytics.trackFeatureUsage(FeatureCatalog.quickSettingsTile.key)
        } else {
            analytics.trackEvent("quick_tile_disabled_tap")
        }
        openMainActivity()
        updateTileState()
    }

    private fun updateTileState() {
        val featureEnabled = FeatureToggleRepository(this).isEnabled(FeatureCatalog.quickSettingsTile.key)
        qsTile?.apply {
            label = "微光同行"
            subtitle = if (featureEnabled) "快捷入口已启用" else "快捷入口已停用"
            state = if (featureEnabled) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            updateTile()
        }
    }

    private fun openMainActivity() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pendingIntent = PendingIntent.getActivity(
                this,
                1001,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            startActivityAndCollapse(pendingIntent)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }
}
