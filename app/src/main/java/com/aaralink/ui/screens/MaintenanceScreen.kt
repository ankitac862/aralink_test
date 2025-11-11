package com.aaralink.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aaralink.domain.model.MaintenanceRequest
import com.aaralink.domain.model.MaintenanceStatus
import com.aaralink.presentation.AaralinkViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaintenanceScreen(viewModel: AaralinkViewModel) {
    val maintenanceRequests by viewModel.maintenance.collectAsState()
    val properties by viewModel.properties.collectAsState()

    val selectedPropertyId = rememberSaveable { mutableStateOf("") }
    val expandedProperty = rememberSaveable { mutableStateOf(false) }
    val unitName = rememberSaveable { mutableStateOf("") }
    val description = rememberSaveable { mutableStateOf("") }
    val attachment = rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Submit Maintenance Request", style = MaterialTheme.typography.titleLarge)
        ExposedDropdownMenuBox(expanded = expandedProperty.value, onExpandedChange = { expandedProperty.value = it }) {
            OutlinedTextField(
                value = properties.firstOrNull { it.id == selectedPropertyId.value }?.name ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Property") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedProperty.value) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(expanded = expandedProperty.value, onDismissRequest = { expandedProperty.value = false }) {
                properties.forEach { property ->
                    DropdownMenuItem(
                        text = { Text(property.name) },
                        onClick = {
                            selectedPropertyId.value = property.id
                            expandedProperty.value = false
                        }
                    )
                }
            }
        }
        OutlinedTextField(
            value = unitName.value,
            onValueChange = { unitName.value = it },
            label = { Text("Unit") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = description.value,
            onValueChange = { description.value = it },
            label = { Text("Issue Description") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = attachment.value,
            onValueChange = { attachment.value = it },
            label = { Text("Attachment (≤1MB reference)") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                if (selectedPropertyId.value.isNotBlank() && unitName.value.isNotBlank()) {
                    viewModel.addMaintenanceRequest(
                        propertyId = selectedPropertyId.value,
                        unitName = unitName.value,
                        description = description.value,
                        mediaAttachment = attachment.value.takeIf { it.isNotBlank() }
                    )
                    selectedPropertyId.value = ""
                    unitName.value = ""
                    description.value = ""
                    attachment.value = ""
                }
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Submit")
        }

        Divider()

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(maintenanceRequests, key = { it.id }) { request ->
                MaintenanceCard(
                    request = request,
                    propertyName = viewModel.getPropertyName(request.propertyId),
                    onStatusChange = { status, notes ->
                        viewModel.updateMaintenanceStatus(request.id, status, notes)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MaintenanceCard(
    request: MaintenanceRequest,
    propertyName: String,
    onStatusChange: (MaintenanceStatus, String?) -> Unit
) {
    val expandedStatus = rememberSaveable(request.id) { mutableStateOf(false) }
    val selectedStatus = rememberSaveable(request.id) { mutableStateOf(request.status) }
    val resolutionNotes = rememberSaveable(request.id) { mutableStateOf(request.resolutionNotes.orEmpty()) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = propertyName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(text = "Unit: ${request.unitName}")
            Text(text = request.description)
            request.mediaAttachment?.let {
                Text(text = "Attachment: $it")
            }
            ExposedDropdownMenuBox(expanded = expandedStatus.value, onExpandedChange = { expandedStatus.value = it }) {
                OutlinedTextField(
                    value = selectedStatus.value.name,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Status") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedStatus.value) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(expanded = expandedStatus.value, onDismissRequest = { expandedStatus.value = false }) {
                    MaintenanceStatus.entries.forEach { status ->
                        DropdownMenuItem(
                            text = { Text(status.name) },
                            onClick = {
                                selectedStatus.value = status
                                expandedStatus.value = false
                            }
                        )
                    }
                }
            }
            if (selectedStatus.value == MaintenanceStatus.Resolved) {
                OutlinedTextField(
                    value = resolutionNotes.value,
                    onValueChange = { resolutionNotes.value = it },
                    label = { Text("Resolution Notes") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { onStatusChange(selectedStatus.value, resolutionNotes.value.ifBlank { null }) }) {
                    Text("Update")
                }
            }
        }
    }
}
