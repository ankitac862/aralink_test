package com.aaralink.shared.dashboard

import com.aaralink.common.ui.CommonViewModel
import com.aaralink.shared.models.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val repository: DashboardRepository
) : CommonViewModel() {

    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    fun loadDashboard(role: UserRole) {
        viewModelScope.launch {
            _uiState.value = DashboardUiState.Loading
            runCatching { repository.fetchDashboard(role) }
                .onSuccess { data -> _uiState.value = DashboardUiState.Ready(data) }
                .onFailure { throwable ->
                    _uiState.value = DashboardUiState.Error(throwable.message ?: "Unable to load dashboard")
                }
        }
    }
}
