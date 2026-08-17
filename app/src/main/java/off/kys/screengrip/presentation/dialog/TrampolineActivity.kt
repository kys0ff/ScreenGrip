package off.kys.screengrip.presentation.dialog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import off.kys.screengrip.domain.usecase.GetConfigUseCase
import off.kys.screengrip.domain.usecase.SaveConfigUseCase
import off.kys.screengrip.service.ScreenGripService
import off.kys.screengrip.ui.theme.ScreenGripTheme
import org.koin.android.ext.android.inject

class TrampolineActivity : ComponentActivity() {

    private val getConfigUseCase: GetConfigUseCase by inject()
    private val saveConfigUseCase: SaveConfigUseCase by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Make activity transparent
        window.setBackgroundDrawableResource(android.R.color.transparent)

        setContent {
            ScreenGripTheme {
                val config by getConfigUseCase().collectAsState(initial = null)

                config?.let { initialConfig ->
                    OptionsDialogContent(
                        initialConfig = initialConfig,
                        onApply = { newConfig ->
                            lifecycleScope.launch {
                                saveConfigUseCase(newConfig)
                                ScreenGripService.start(this@TrampolineActivity, newConfig)
                                finish()
                            }
                        },
                        onCancel = {
                            finish()
                        }
                    )
                }
            }
        }
    }
}
