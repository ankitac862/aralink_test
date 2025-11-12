package com.aaralink.shared.dashboard

data class DashboardMetrics(
    val totalProperties: Int,
    val activeLeases: Int,
    val occupancy: Int,
    val rentCollected: Double,
    val rentPending: Double,
    val rentOverdue: Double
)

data class DashboardNotification(
    val id: String,
    val title: String,
    val message: String,
    val date: String
)

data class DashboardQuickAction(
    val id: String,
    val label: String,
    val destination: String
)

data class DashboardData(
    val greeting: String,
    val propertyAddress: String,
    val rentDue: String,
    val maintenanceActionLabel: String,
    val metrics: DashboardMetrics,
    val quickActions: List<DashboardQuickAction>,
    val notifications: List<DashboardNotification>,
    val recentActivities: List<DashboardNotification>
)

sealed class DashboardUiState {
    object Loading : DashboardUiState()
    data class Ready(val data: DashboardData) : DashboardUiState()
    data class Error(val reason: String) : DashboardUiState()
}
