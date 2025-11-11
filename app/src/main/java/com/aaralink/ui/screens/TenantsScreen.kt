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
import androidx.compose.material3.Checkbox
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
import com.aaralink.domain.model.Tenant
import com.aaralink.presentation.AaralinkViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TenantsScreen(viewModel: AaralinkViewModel) {
    val tenants by viewModel.tenants.collectAsState()
    val properties by viewModel.properties.collectAsState()

    val name = rememberSaveable { mutableStateOf("") }
    val email = rememberSaveable { mutableStateOf("") }
    val phone = rememberSaveable { mutableStateOf("") }
    val expanded = rememberSaveable { mutableStateOf(false) }
    val selectedPropertyId = rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Add Tenant", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = name.value,
            onValueChange = { name.value = it },
            label = { Text("Name") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = email.value,
            onValueChange = { email.value = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = phone.value,
            onValueChange = { phone.value = it },
            label = { Text("Phone") },
            modifier = Modifier.fillMaxWidth()
        )
        ExposedDropdownMenuBox(
            expanded = expanded.value,
            onExpandedChange = { expanded.value = it }
        ) {
            OutlinedTextField(
                value = properties.firstOrNull { it.id == selectedPropertyId.value }?.name ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Property") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded.value) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(expanded = expanded.value, onDismissRequest = { expanded.value = false }) {
                properties.forEach { property ->
                    DropdownMenuItem(
                        text = { Text(property.name) },
                        onClick = {
                            selectedPropertyId.value = property.id
                            expanded.value = false
                        }
                    )
                }
            }
        }
        Button(
            onClick = {
                if (name.value.isNotBlank() && selectedPropertyId.value.isNotBlank()) {
                    viewModel.addTenant(name.value, email.value, phone.value, selectedPropertyId.value)
                    name.value = ""
                    email.value = ""
                    phone.value = ""
                    selectedPropertyId.value = ""
                }
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Save Tenant")
        }

        Divider()

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(tenants, key = { it.id }) { tenant ->
                TenantCard(
                    tenant = tenant,
                    propertyName = viewModel.getPropertyName(tenant.propertyId),
                    onStatusChange = { viewModel.updateTenantStatus(tenant.id, it) },
                    onDelete = { viewModel.deleteTenant(tenant.id) }
                )
            }
        }
    }
}

@Composable
private fun TenantCard(
    tenant: Tenant,
    propertyName: String,
    onStatusChange: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = tenant.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(text = "Email: ${tenant.email}")
            Text(text = "Phone: ${tenant.phone}")
            Text(text = "Property: $propertyName")
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Checkbox(checked = tenant.isActive, onCheckedChange = onStatusChange)
                Text(text = if (tenant.isActive) "Active" else "Inactive")
                Button(onClick = onDelete) { Text("Delete") }
            }
        }
    }
}
