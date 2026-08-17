package off.kys.screengrip.service

import android.content.Intent
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import off.kys.screengrip.data.repository.ScreenConfigRepository
import off.kys.screengrip.presentation.dialog.TrampolineActivity
import org.koin.android.ext.android.inject

class ScreenGripTileService : TileService() {

    private val repository: ScreenConfigRepository by inject()
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onClick() {
        if (ScreenGripService.isRunning) {
            ScreenGripService.stop(this)
            updateTileState(false)
            return
        }

        serviceScope.launch {
            val config = repository.screenConfigFlow.first()

            if (!config.hasSavedConfig || !config.alwaysUseSavedConfig) {
                // Open dialog
                val intent =
                    Intent(this@ScreenGripTileService, TrampolineActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }

                @Suppress("DEPRECATION", "StartActivityAndCollapseDeprecated")
                startActivityAndCollapse(intent)
            } else {
                // Apply immediately
                ScreenGripService.start(this@ScreenGripTileService, config)
                updateTileState(true)
            }
        }
    }

    override fun onStartListening() {
        super.onStartListening()
        updateTileState(ScreenGripService.isRunning)
    }

    private fun updateTileState(active: Boolean) {
        val tile = qsTile ?: return
        tile.state = if (active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.updateTile()
    }
}
