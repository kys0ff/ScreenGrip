package off.kys.screengrip.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import off.kys.screengrip.domain.model.ScreenConfig
import off.kys.screengrip.domain.usecase.CheckPermissionsUseCase
import off.kys.screengrip.domain.usecase.GetConfigUseCase
import off.kys.screengrip.domain.usecase.SaveConfigUseCase

data class HomeUiState(
    val config: ScreenConfig = ScreenConfig(),
    val permissionsGranted: Boolean = false
)

class HomeViewModel(
    getConfigUseCase: GetConfigUseCase,
    private val saveConfigUseCase: SaveConfigUseCase,
    private val checkPermissionsUseCase: CheckPermissionsUseCase
) : ViewModel() {

    private val _permissionsGranted = MutableStateFlow(checkPermissionsUseCase().allRequiredGranted)

    val uiState: StateFlow<HomeUiState> = combine(
        getConfigUseCase(),
        _permissionsGranted
    ) { config, granted ->
        HomeUiState(config, granted)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    fun refreshPermissions() {
        _permissionsGranted.value = checkPermissionsUseCase().allRequiredGranted
    }

    fun saveConfig(config: ScreenConfig) {
        viewModelScope.launch {
            saveConfigUseCase(config)
        }
    }
}
