package off.kys.screengrip

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.transitions.SlideTransition
import off.kys.screengrip.domain.usecase.CheckPermissionsUseCase
import off.kys.screengrip.presentation.home.HomeScreen
import off.kys.screengrip.presentation.permissions.PermissionsScreen
import off.kys.screengrip.ui.theme.ScreenGripTheme
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    
    private val checkPermissionsUseCase: CheckPermissionsUseCase by inject()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val initialScreen = if (checkPermissionsUseCase().allRequiredGranted) {
            HomeScreen()
        } else {
            PermissionsScreen()
        }
        
        setContent {
            ScreenGripTheme {
                Navigator(initialScreen) { navigator ->
                    SlideTransition(navigator)
                }
            }
        }
    }
}
