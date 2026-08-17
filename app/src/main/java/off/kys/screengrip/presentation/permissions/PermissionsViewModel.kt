package off.kys.screengrip.presentation.permissions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import off.kys.screengrip.domain.usecase.CheckPermissionsUseCase

class PermissionsViewModel(
    private val checkPermissionsUseCase: CheckPermissionsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(checkPermissionsUseCase())
    val uiState: StateFlow<CheckPermissionsUseCase.PermissionStatus> = _uiState.asStateFlow()

    fun refreshPermissions() {
        viewModelScope.launch {
            _uiState.value = checkPermissionsUseCase()
        }
    }
}
