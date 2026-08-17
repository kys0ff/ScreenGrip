package off.kys.screengrip.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.service.quicksettings.TileService
import androidx.core.app.NotificationCompat
import off.kys.screengrip.MainActivity
import off.kys.screengrip.R
import off.kys.screengrip.domain.model.ScreenConfig
import org.koin.android.ext.android.inject

class ScreenGripService : Service() {

    private val overlayManager: OverlayManager by inject()

    companion object {
        private const val CHANNEL_ID = "screen_grip_channel"
        private const val NOTIFICATION_ID = 1001
        const val ACTION_STOP = "off.kys.screengrip.ACTION_STOP"

        var isRunning = false
            private set

        fun start(context: Context, config: ScreenConfig) {
            val intent = Intent(context, ScreenGripService::class.java).apply {
                putExtra("keepScreenOn", config.keepScreenOn)
                putExtra("blockTouch", config.blockTouch)
                putExtra("brightnessOverrideEnabled", config.brightnessOverrideEnabled)
                putExtra("brightnessLevel", config.brightnessLevel)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, ScreenGripService::class.java))
        }
    }

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        TileService.requestListeningState(this, ComponentName(this, ScreenGripTileService::class.java))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        val config = ScreenConfig(
            keepScreenOn = intent?.getBooleanExtra("keepScreenOn", false) ?: false,
            blockTouch = intent?.getBooleanExtra("blockTouch", false) ?: false,
            brightnessOverrideEnabled = intent?.getBooleanExtra("brightnessOverrideEnabled", false)
                ?: false,
            brightnessLevel = intent?.getFloatExtra("brightnessLevel", 0.5f) ?: 0.5f
        )

        createNotificationChannel()
        val notification = createNotification()
        startForeground(NOTIFICATION_ID, notification)

        overlayManager.showOverlay(config)

        return START_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        val stopIntent = Intent(this, ScreenGripService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this, 0, stopIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val mainIntent = Intent(this, MainActivity::class.java)
        val mainPendingIntent = PendingIntent.getActivity(
            this, 0, mainIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(getString(R.string.notification_content))
            .setSmallIcon(R.drawable.baseline_bunny_24)
            .setContentIntent(mainPendingIntent)
            .addAction(0, getString(R.string.notification_action_stop), stopPendingIntent)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        overlayManager.removeOverlay()
        isRunning = false
        TileService.requestListeningState(this, ComponentName(this, ScreenGripTileService::class.java))
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
