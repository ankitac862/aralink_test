package com.aaralink.navigation

enum class AaralinkDestination(val route: String, val label: String) {
    Dashboard("dashboard", "Home"),
    Properties("properties", "My Properties"),
    Tenants("tenants", "My Tenants"),
    Maintenance("maintenance", "Maintenance"),
    Applicants("applicants", "New Applicants"),
    Accounting("accounting", "Accounting")
}
