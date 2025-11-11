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
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.aaralink.domain.model.Property
import com.aaralink.domain.model.UnitDetail
import com.aaralink.presentation.AaralinkViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PropertiesScreen(viewModel: AaralinkViewModel) {
    val properties by viewModel.properties.collectAsState()
    val propertyName = rememberSaveable { mutableStateOf("") }
    val address = rememberSaveable { mutableStateOf("") }
    val unitsText = rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Add Property", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = propertyName.value,
            onValueChange = { propertyName.value = it },
            label = { Text("Property Name") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = address.value,
            onValueChange = { address.value = it },
            label = { Text("Address") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = unitsText.value,
            onValueChange = { unitsText.value = it },
            label = { Text("Units (format: Unit A|Sub1,Sub2;Unit B)") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                if (propertyName.value.isNotBlank() && address.value.isNotBlank()) {
                    viewModel.addProperty(
                        propertyName.value,
                        address.value,
                        parseUnits(unitsText.value)
                    )
                    propertyName.value = ""
                    address.value = ""
                    unitsText.value = ""
                }
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Save Property")
        }

        Divider()

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(properties, key = { it.id }) { property ->
                PropertyCard(property = property, onToggleActive = { viewModel.togglePropertyActive(property.id) })
            }
        }
    }
}

private fun parseUnits(input: String): List<UnitDetail> {
    if (input.isBlank()) return emptyList()
    return input.split(';')
        .mapNotNull { unitRaw ->
            val trimmed = unitRaw.trim()
            if (trimmed.isEmpty()) return@mapNotNull null
            val parts = trimmed.split('|', limit = 2)
            val name = parts[0].trim()
            val subUnits = if (parts.size > 1) {
                parts[1].split(',').mapNotNull { it.trim().takeIf { sub -> sub.isNotEmpty() } }
            } else emptyList()
            UnitDetail(name = name, subUnits = subUnits)
        }
}

@Composable
private fun PropertyCard(property: Property, onToggleActive: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = property.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(text = property.address, style = MaterialTheme.typography.bodyMedium)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = if (property.isActive) "Active" else "Inactive")
                    Checkbox(checked = property.isActive, onCheckedChange = { onToggleActive() })
                }
            }
            if (property.units.isNotEmpty()) {
                Text(text = "Units", style = MaterialTheme.typography.titleSmall)
                property.units.forEach { unit ->
                    Column(modifier = Modifier.padding(start = 8.dp)) {
                        Text(text = unit.name, fontWeight = FontWeight.SemiBold)
                        if (unit.subUnits.isNotEmpty()) {
                            Text(text = "Sub-units: ${unit.subUnits.joinToString()}")
                        }
                    }
                }
            }
        }
    }
}
