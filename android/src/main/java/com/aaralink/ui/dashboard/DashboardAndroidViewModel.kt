package com.aaralink.ui.dashboard

import androidx.lifecycle.ViewModel
import com.aaralink.shared.dashboard.DashboardUiState
import com.aaralink.shared.dashboard.DashboardViewModel
import com.aaralink.shared.models.UserRole
import kotlinx.coroutines.flow.StateFlow

class DashboardAndroidViewModel(
    private val dashboardViewModel: DashboardViewModel
) : ViewModel() {

    val state: StateFlow<DashboardUiState> = dashboardViewModel.uiState

    private var lastRole: UserRole? = null

    fun load(role: UserRole, force: Boolean = false) {
        if (force || lastRole != role) {
            lastRole = role
            dashboardViewModel.loadDashboard(role)
        }
    }

    fun refresh() {
        lastRole?.let { dashboardViewModel.loadDashboard(it) }
    }

    override fun onCleared() {
        super.onCleared()
        dashboardViewModel.onCleared()
    }
}
