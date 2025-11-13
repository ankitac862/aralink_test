package com.aaralink.shared.dashboard

enum class DashboardTone {
    PRIMARY,
    SUCCESS,
    WARNING,
    DANGER,
    MUTED,
}

enum class DashboardIconKey {
    DOCUMENT,
    SUPPORT,
    FOLDER,
    RULES,
    PROPERTY,
    GROUP,
    MAINTENANCE,
    ACCOUNTING,
    APPLICANTS,
    LEASES,
    POOL,
    BUG,
    PAYMENT,
    EXPENSE,
}

data class DashboardSummaryMetric(
    val id: String,
    val label: String,
    val value: String,
)

data class DashboardRentDistribution(
    val collected: Double,
    val pending: Double,
    val overdue: Double,
)

data class DashboardNotification(
    val id: String,
    val title: String,
    val message: String,
    val date: String,
    val icon: DashboardIconKey,
    val tone: DashboardTone = DashboardTone.PRIMARY,
    val amount: String? = null,
)

data class DashboardQuickAction(
    val id: String,
    val label: String,
    val destination: String,
    val icon: DashboardIconKey,
)

data class DashboardData(
    val greeting: String,
    val heroSubtitle: String?,
    val propertyAddress: String,
    val propertySecondary: String?,
    val rentStatus: String,
    val rentDetail: String?,
    val rentTone: DashboardTone,
    val rentCollectionTitle: String,
    val maintenanceActionLabel: String,
    val payNowLabel: String?,
    val showPayNow: Boolean,
    val quickActionsTitle: String,
    val notificationsTitle: String,
    val recentTitle: String,
    val quickActions: List<DashboardQuickAction>,
    val notifications: List<DashboardNotification>,
    val recentActivities: List<DashboardNotification>,
    val showRecent: Boolean,
    val summaryMetrics: List<DashboardSummaryMetric>,
    val rentDistribution: DashboardRentDistribution?,
)

sealed class DashboardUiState {
    object Loading : DashboardUiState()
    data class Ready(val data: DashboardData) : DashboardUiState()
    data class Error(val reason: String) : DashboardUiState()
}
