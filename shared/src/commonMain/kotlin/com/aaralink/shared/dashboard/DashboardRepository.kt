package com.aaralink.shared.dashboard

import kotlinx.coroutines.delay

class DashboardRepository {
    suspend fun fetchDashboard(): DashboardData {
        delay(250)
        return DashboardData(
            greeting = "Hello, Alex",
            propertyAddress = "123 Main Street, Apt 4B\nSpringfield, IL 62704",
            rentDue = "$1,200.00 Due Soon",
            maintenanceActionLabel = "Submit Maintenance Request",
            metrics = DashboardMetrics(
                totalProperties = 12,
                activeLeases = 10,
                occupancy = 83,
                rentCollected = 18500.0,
                rentPending = 2500.0,
                rentOverdue = 1500.0
            ),
            quickActions = listOf(
                DashboardQuickAction("add_property", "Add Property", "add_property"),
                DashboardQuickAction("manage_tenants", "Manage Tenants", "manage_tenants"),
                DashboardQuickAction("view_leases", "View Leases", "view_leases"),
                DashboardQuickAction("community_rules", "Community Rules", "community_rules")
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
            )
        )
    }
}
