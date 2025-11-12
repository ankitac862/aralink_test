package com.aaralink.ui.dashboard

import androidx.lifecycle.ViewModel
import com.aaralink.shared.dashboard.DashboardUiState
import com.aaralink.shared.dashboard.DashboardViewModel
import kotlinx.coroutines.flow.StateFlow

class DashboardAndroidViewModel(
    private val dashboardViewModel: DashboardViewModel
) : ViewModel() {

    val state: StateFlow<DashboardUiState> = dashboardViewModel.uiState

    init {
        dashboardViewModel.loadDashboard()
    }

    fun refresh() {
        dashboardViewModel.loadDashboard()
    }

    override fun onCleared() {
        super.onCleared()
        dashboardViewModel.onCleared()
    }
}
