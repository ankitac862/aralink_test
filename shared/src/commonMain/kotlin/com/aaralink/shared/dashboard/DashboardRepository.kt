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
            heroSubtitle = "Your Home",
            propertyAddress = "123 Main Street, Apt 4B\nSpringfield, IL 62704",
            rentDue = "Rent is Due Soon",
            rentDueDetail = "$1,200.00 due on July 1st",
            maintenanceActionLabel = "Submit Maintenance Request",
            payNowLabel = "Pay Now",
            showPayNow = true,
            metrics = null,
            metricsTitle = "",
            quickActionsTitle = "Quick Actions",
            notificationsTitle = "Announcements",
            recentTitle = "",
            quickActions = listOf(
                DashboardQuickAction("view_lease", "View Lease", "view_lease"),
                DashboardQuickAction("contact_us", "Contact Us", "contact_us"),
                DashboardQuickAction("documents", "Documents", "documents"),
                DashboardQuickAction("community_rules", "Community Rules", "community_rules")
            ),
            notifications = listOf(
                DashboardNotification(
                    id = "announcement_1",
                    title = "Pool Maintenance This Friday",
                    message = "The community pool will be closed for scheduled maintenance this Friday, June 28.",
                    date = "June 24, 2024"
                ),
                DashboardNotification(
                    id = "announcement_2",
                    title = "Pest Control Notice",
                    message = "Quarterly pest control visits will occur this coming Monday. Please secure pets.",
                    date = "June 23, 2024"
                )
            ),
            recentActivities = emptyList(),
            showRecent = false
        )

    private fun sharedDashboard(role: UserRole): DashboardData {
        val greetingName = if (role == UserRole.LANDLORD) "Taylor" else "Alex"
        return DashboardData(
            greeting = "Hello, $greetingName",
            heroSubtitle = "Portfolio Overview",
            propertyAddress = "10 Active Leases • 83% Occupancy",
            rentDue = "$18,500 Collected",
            rentDueDetail = null,
            maintenanceActionLabel = "Submit Maintenance Request",
            payNowLabel = null,
            showPayNow = false,
            metrics = DashboardMetrics(
                totalProperties = 12,
                activeLeases = 10,
                occupancy = 83,
                rentCollected = 18500.0,
                rentPending = 2500.0,
                rentOverdue = 1500.0
            ),
            metricsTitle = "Portfolio Snapshot",
            quickActionsTitle = "Quick Actions",
            notificationsTitle = "Notifications",
            recentTitle = "Recent Activity",
            quickActions = listOf(
                DashboardQuickAction("add_property", "Add Property", "add_property"),
                DashboardQuickAction("my_properties", "My Properties", "my_properties"),
                DashboardQuickAction("my_tenants", "My Tenants", "my_tenants"),
                DashboardQuickAction("maintenance", "Maintenance", "maintenance"),
                DashboardQuickAction("accounting", "Accounting", "accounting"),
                DashboardQuickAction("new_applicants", "New Applicants", "new_applicants")
            ),
            notifications = listOf(
                DashboardNotification(
                    id = "notif_1",
                    title = "Rent is Due Soon",
                    message = "Unit 4B rent is due on July 1. Send a reminder?",
                    date = "June 21, 2024"
                ),
                DashboardNotification(
                    id = "notif_2",
                    title = "Maintenance Follow-up",
                    message = "Plumbing request #823 is awaiting confirmation.",
                    date = "June 19, 2024"
                )
            ),
            recentActivities = listOf(
                DashboardNotification(
                    id = "activity_1",
                    title = "Rent paid by J. Smith (Unit 102)",
                    message = "+$1,500",
                    date = "June 20, 2024"
                ),
                DashboardNotification(
                    id = "activity_2",
                    title = "New applicant for Unit 305",
                    message = "Application received",
                    date = "June 20, 2024"
                ),
                DashboardNotification(
                    id = "activity_3",
                    title = "Maintenance request updated",
                    message = "Pool maintenance scheduled",
                    date = "June 19, 2024"
                )
            ),
            showRecent = true
        )
    }
}
