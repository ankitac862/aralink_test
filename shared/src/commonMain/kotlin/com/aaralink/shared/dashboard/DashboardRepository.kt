package com.aaralink.shared.dashboard

import com.aaralink.shared.models.UserRole
import kotlinx.coroutines.delay

class DashboardRepository {
    suspend fun fetchDashboard(role: UserRole): DashboardData {
        delay(250)
        return when (role) {
            UserRole.TENANT -> tenantDashboard()
            UserRole.PROPERTY_MANAGER, UserRole.LANDLORD -> sharedDashboard(role)
        }
    }

    private fun tenantDashboard(): DashboardData =
        DashboardData(
            greeting = "Hello, John",
            heroSubtitle = "YOUR HOME",
            propertyAddress = "123 Main Street, Apt 4B",
            propertySecondary = "Springfield, IL 62704",
            rentStatus = "Rent is Due Soon",
            rentDetail = "$1,200.00 due on July 1st",
            rentTone = DashboardTone.WARNING,
            maintenanceActionLabel = "Submit Maintenance Request",
            rentCollectionTitle = "Rent Status",
            payNowLabel = "Pay Now",
            showPayNow = true,
            quickActionsTitle = "Quick Links",
            notificationsTitle = "Announcements",
            recentTitle = "",
            quickActions = listOf(
                DashboardQuickAction("view_lease", "View Lease", "view_lease", DashboardIconKey.DOCUMENT),
                DashboardQuickAction("contact_us", "Contact Us", "contact_us", DashboardIconKey.SUPPORT),
                DashboardQuickAction("documents", "Documents", "documents", DashboardIconKey.FOLDER),
                DashboardQuickAction("community_rules", "Community Rules", "community_rules", DashboardIconKey.RULES)
            ),
            notifications = listOf(
                DashboardNotification(
                    id = "announcement_1",
                    title = "Pool Maintenance This Friday",
                    message = "The community pool will be closed for scheduled maintenance this Friday, June 28th.",
                    date = "June 24, 2024",
                    icon = DashboardIconKey.POOL,
                    tone = DashboardTone.PRIMARY
                ),
                DashboardNotification(
                    id = "announcement_2",
                    title = "Pest Control Notice",
                    message = "Quarterly pest control service is scheduled for all units next Monday.",
                    date = "June 22, 2024",
                    icon = DashboardIconKey.BUG,
                    tone = DashboardTone.PRIMARY
                )
            ),
            recentActivities = emptyList(),
            showRecent = false,
            summaryMetrics = emptyList(),
            rentDistribution = null,
        )

    private fun sharedDashboard(role: UserRole): DashboardData {
        val greetingName = if (role == UserRole.LANDLORD) "Taylor" else "Alex"
        return DashboardData(
            greeting = "Hello, $greetingName",
            heroSubtitle = "Portfolio Overview",
            propertyAddress = "12 Total Properties",
            propertySecondary = "10 Active Leases • 83% Occupancy",
            rentStatus = "$18,500 Collected",
            rentDetail = "Monthly rent collection",
            rentTone = DashboardTone.SUCCESS,
            maintenanceActionLabel = "Submit Maintenance Request",
            rentCollectionTitle = "Rent Collection",
            payNowLabel = null,
            showPayNow = false,
            quickActionsTitle = "Quick Actions",
            notificationsTitle = "Notifications",
            recentTitle = "Recent Activity",
            quickActions = listOf(
                DashboardQuickAction("my_properties", "My Properties", "my_properties", DashboardIconKey.PROPERTY),
                DashboardQuickAction("my_tenants", "My Tenants", "my_tenants", DashboardIconKey.GROUP),
                DashboardQuickAction("maintenance", "Maintenance", "maintenance", DashboardIconKey.MAINTENANCE),
                DashboardQuickAction("accounting", "Accounting", "accounting", DashboardIconKey.ACCOUNTING),
                DashboardQuickAction("new_applicants", "New Applicants", "new_applicants", DashboardIconKey.APPLICANTS),
                DashboardQuickAction("leases", "Leases", "leases", DashboardIconKey.LEASES)
            ),
            notifications = listOf(
                DashboardNotification(
                    id = "notif_1",
                    title = "Reminder: Rent is due",
                    message = "Unit 4B rent is due on July 1. Send a reminder?",
                    date = "June 21, 2024",
                    icon = DashboardIconKey.PAYMENT,
                    tone = DashboardTone.WARNING
                ),
                DashboardNotification(
                    id = "notif_2",
                    title = "Maintenance follow-up",
                    message = "Plumbing request #823 is awaiting confirmation.",
                    date = "June 19, 2024",
                    icon = DashboardIconKey.MAINTENANCE,
                    tone = DashboardTone.PRIMARY
                )
            ),
            recentActivities = listOf(
                DashboardNotification(
                    id = "activity_1",
                    title = "Rent paid by J. Smith (Unit 102)",
                    message = "July 1, 2024",
                    date = "",
                    icon = DashboardIconKey.PAYMENT,
                    tone = DashboardTone.SUCCESS,
                    amount = "+$1,500"
                ),
                DashboardNotification(
                    id = "activity_2",
                    title = "New maintenance request (Apt 5B)",
                    message = "June 30, 2024",
                    date = "",
                    icon = DashboardIconKey.MAINTENANCE,
                    tone = DashboardTone.WARNING,
                    amount = null
                ),
                DashboardNotification(
                    id = "activity_3",
                    title = "New application for Unit 204",
                    message = "June 29, 2024",
                    date = "",
                    icon = DashboardIconKey.APPLICANTS,
                    tone = DashboardTone.PRIMARY,
                    amount = null
                ),
                DashboardNotification(
                    id = "activity_4",
                    title = "Plumbing expense logged",
                    message = "June 28, 2024",
                    date = "",
                    icon = DashboardIconKey.EXPENSE,
                    tone = DashboardTone.DANGER,
                    amount = "-$250"
                )
            ),
            showRecent = true,
            summaryMetrics = listOf(
                DashboardSummaryMetric("total_properties", "Total Properties", "12"),
                DashboardSummaryMetric("active_leases", "Active Leases", "10"),
                DashboardSummaryMetric("occupancy", "Occupancy", "83%"),
            ),
            rentDistribution = DashboardRentDistribution(
                collected = 18500.0,
                pending = 2500.0,
                overdue = 1500.0,
            ),
        )
    }
}
