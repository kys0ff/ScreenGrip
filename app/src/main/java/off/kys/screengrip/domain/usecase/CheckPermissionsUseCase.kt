package off.kys.screengrip.domain.usecase

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat

class CheckPermissionsUseCase(private val context: Context) {
    
    data class PermissionStatus(
        val writeSettings: Boolean,
        val overlay: Boolean,
        val notifications: Boolean,
        val foregroundService: Boolean,
        val allRequiredGranted: Boolean
    )

    operator fun invoke(): PermissionStatus {
        val writeSettings = Settings.System.canWrite(context)
        val overlay = Settings.canDrawOverlays(context)
        
        val notifications = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context, 
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        // Foreground service permission is granted at install time for minSdk 23, 
        // but needs declaration. Just checking if declared is enough for 'required' check.
        val foregroundService = true 

        val allRequiredGranted = writeSettings && overlay && notifications

        return PermissionStatus(
            writeSettings = writeSettings,
            overlay = overlay,
            notifications = notifications,
            foregroundService = foregroundService,
            allRequiredGranted = allRequiredGranted
        )
    }
}
