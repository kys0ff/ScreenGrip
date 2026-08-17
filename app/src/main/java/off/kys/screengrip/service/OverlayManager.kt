package off.kys.screengrip.service

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import off.kys.screengrip.domain.model.ScreenConfig

class OverlayManager(private val context: Context) {
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var overlayView: View? = null

    fun showOverlay(config: ScreenConfig) {
        if (overlayView != null) {
            removeOverlay()
        }

        val params = WindowManager.LayoutParams().apply {
            width = WindowManager.LayoutParams.MATCH_PARENT
            height = WindowManager.LayoutParams.MATCH_PARENT
            type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            }
            
            flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
            
            if (config.keepScreenOn) {
                flags = flags or WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            }
            
            if (!config.blockTouch) {
                // If we don't block touch, we should be NOT_TOUCHABLE
                flags = flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
            }
            
            format = PixelFormat.TRANSLUCENT
            gravity = Gravity.CENTER
        }

        val view = View(context).apply {
            if (config.brightnessOverrideEnabled) {
                // Dimming logic: the more dim we want, the more opaque the black background
                // brightnessLevel is 0.02 to 1.0.
                // 1.0 = fully transparent (no dimming)
                // 0.02 = almost fully opaque black
                val alpha = (1f - config.brightnessLevel).coerceIn(0f, 0.98f)
                setBackgroundColor(Color.argb((alpha * 255).toInt(), 0, 0, 0))
            } else {
                setBackgroundColor(Color.TRANSPARENT)
            }
        }

        try {
            windowManager.addView(view, params)
            overlayView = view
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun removeOverlay() {
        overlayView?.let {
            try {
                windowManager.removeView(it)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            overlayView = null
        }
    }
}
