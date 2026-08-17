package off.kys.screengrip.domain.usecase

import off.kys.screengrip.data.repository.ScreenConfigRepository
import off.kys.screengrip.domain.model.ScreenConfig
import kotlinx.coroutines.flow.Flow

class SaveConfigUseCase(private val repository: ScreenConfigRepository) {
    suspend operator fun invoke(config: ScreenConfig) = repository.saveConfig(config)
}

class GetConfigUseCase(private val repository: ScreenConfigRepository) {
    operator fun invoke(): Flow<ScreenConfig> = repository.screenConfigFlow
}
