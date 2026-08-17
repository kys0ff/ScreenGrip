package off.kys.screengrip.domain.usecase

import android.content.Context
import off.kys.screengrip.domain.model.ScreenConfig
import off.kys.screengrip.service.ScreenGripService

class ApplyScreenConfigUseCase(private val context: Context) {
    operator fun invoke(config: ScreenConfig?, active: Boolean) {
        if (active && config != null) {
            ScreenGripService.start(context, config)
        } else {
            ScreenGripService.stop(context)
        }
    }
}
