package com.aaralink.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.aaralink.presentation.AaralinkViewModel
import com.aaralink.ui.screens.AccountingScreen
import com.aaralink.ui.screens.ApplicantsScreen
import com.aaralink.ui.screens.DashboardScreen
import com.aaralink.ui.screens.MaintenanceScreen
import com.aaralink.ui.screens.PropertiesScreen
import com.aaralink.ui.screens.TenantsScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AaralinkNavHost(
    viewModel: AaralinkViewModel,
    navController: NavHostController = rememberNavController()
) {
    val destinations = listOf(
        AaralinkDestination.Dashboard,
        AaralinkDestination.Properties,
        AaralinkDestination.Tenants,
        AaralinkDestination.Maintenance,
        AaralinkDestination.Applicants,
        AaralinkDestination.Accounting
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route
                destinations.forEach { destination ->
                    val icon = when (destination) {
                        AaralinkDestination.Dashboard -> Icons.Default.Dashboard
                        AaralinkDestination.Properties -> Icons.Default.Apartment
                        AaralinkDestination.Tenants -> Icons.Default.Group
                        AaralinkDestination.Maintenance -> Icons.Default.Build
                        AaralinkDestination.Applicants -> Icons.Default.Assignment
                        AaralinkDestination.Accounting -> Icons.Default.AccountBalance
                    }
                    NavigationBarItem(
                        selected = currentRoute == destination.route,
                        onClick = {
                            if (currentRoute != destination.route) {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(imageVector = icon, contentDescription = destination.label) },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AaralinkDestination.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AaralinkDestination.Dashboard.route) {
                DashboardScreen(viewModel = viewModel)
            }
            composable(AaralinkDestination.Properties.route) {
                PropertiesScreen(viewModel = viewModel)
            }
            composable(AaralinkDestination.Tenants.route) {
                TenantsScreen(viewModel = viewModel)
            }
            composable(AaralinkDestination.Maintenance.route) {
                MaintenanceScreen(viewModel = viewModel)
            }
            composable(AaralinkDestination.Applicants.route) {
                ApplicantsScreen(viewModel = viewModel)
            }
            composable(AaralinkDestination.Accounting.route) {
                AccountingScreen(viewModel = viewModel)
            }
        }
    }
}
