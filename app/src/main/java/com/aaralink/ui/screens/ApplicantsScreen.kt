package com.aaralink.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.*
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
import com.aaralink.domain.model.Applicant
import com.aaralink.domain.model.ApplicationStatus
import com.aaralink.presentation.AaralinkViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplicantsScreen(viewModel: AaralinkViewModel) {
    val applicants by viewModel.applicants.collectAsState()

    val name = rememberSaveable { mutableStateOf("") }
    val email = rememberSaveable { mutableStateOf("") }
    val phone = rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Add Applicant", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = name.value,
            onValueChange = { name.value = it },
            label = { Text("Name") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = phone.value,
            onValueChange = { phone.value = it },
            label = { Text("Phone") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = email.value,
            onValueChange = { email.value = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                if (name.value.isNotBlank()) {
                    viewModel.addApplicant(name.value, phone.value, email.value)
                    name.value = ""
                    phone.value = ""
                    email.value = ""
                }
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Add Applicant")
        }

        Divider()

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(applicants, key = { it.id }) { applicant ->
                ApplicantCard(applicant = applicant, onStatusChange = { status ->
                    viewModel.updateApplicantStatus(applicant.id, status)
                })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ApplicantCard(
    applicant: Applicant,
    onStatusChange: (ApplicationStatus) -> Unit
) {
    val expanded = rememberSaveable(applicant.id) { mutableStateOf(false) }
    val status = rememberSaveable(applicant.id) { mutableStateOf(applicant.status) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = applicant.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(text = "Phone: ${applicant.phone}")
            Text(text = "Email: ${applicant.email}")
            ExposedDropdownMenuBox(expanded = expanded.value, onExpandedChange = { expanded.value = it }) {
                OutlinedTextField(
                    value = status.value.name,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Application Status") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded.value) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(expanded = expanded.value, onDismissRequest = { expanded.value = false }) {
                    ApplicationStatus.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option.name) },
                            onClick = {
                                status.value = option
                                expanded.value = false
                                onStatusChange(option)
                            }
                        )
                    }
                }
            }
        }
    }
}
