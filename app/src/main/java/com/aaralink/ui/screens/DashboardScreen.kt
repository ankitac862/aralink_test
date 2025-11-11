package com.aaralink.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aaralink.presentation.AaralinkViewModel

@Composable
fun DashboardScreen(viewModel: AaralinkViewModel) {
    val state by viewModel.dashboardState.collectAsState()
    val metrics = listOf(
        DashboardMetric("Active Properties", state.propertyCount.toString()),
        DashboardMetric("Active Tenants", state.tenantCount.toString()),
        DashboardMetric("Open Maintenance", state.openMaintenance.toString()),
        DashboardMetric("Applicants Pending", state.applicantsPending.toString()),
        DashboardMetric("Net Income", "${'$'}${"%.2f".format(state.rentOutstanding)}")
    )

    LazyVerticalGrid(
        columns = GridCells.Adaptive(160.dp),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(metrics) { metric ->
            DashboardCard(metric)
        }
    }
}

data class DashboardMetric(val label: String, val value: String)

@Composable
private fun DashboardCard(metric: DashboardMetric) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(text = metric.label, style = MaterialTheme.typography.bodyMedium)
            Text(text = metric.value, style = MaterialTheme.typography.headlineSmall)
        }
    }
}
