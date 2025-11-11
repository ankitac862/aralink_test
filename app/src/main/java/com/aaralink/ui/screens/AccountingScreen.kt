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
import com.aaralink.domain.model.Invoice
import com.aaralink.domain.model.RentTransaction
import com.aaralink.presentation.AaralinkViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountingScreen(viewModel: AaralinkViewModel) {
    val properties by viewModel.properties.collectAsState()
    val tenants by viewModel.tenants.collectAsState()
    val invoices by viewModel.invoices.collectAsState()
    val transactions by viewModel.transactions.collectAsState()

    val invoicePropertyId = rememberSaveable { mutableStateOf("") }
    val invoicePropertyExpanded = rememberSaveable { mutableStateOf(false) }
    val vendor = rememberSaveable { mutableStateOf("") }
    val serviceDate = rememberSaveable { mutableStateOf("") }
    val paymentDate = rememberSaveable { mutableStateOf("") }
    val invoiceAmount = rememberSaveable { mutableStateOf("") }
    val notes = rememberSaveable { mutableStateOf("") }

    val transactionPropertyId = rememberSaveable { mutableStateOf("") }
    val transactionPropertyExpanded = rememberSaveable { mutableStateOf(false) }
    val transactionTenantId = rememberSaveable { mutableStateOf("") }
    val transactionTenantExpanded = rememberSaveable { mutableStateOf(false) }
    val transactionDate = rememberSaveable { mutableStateOf("") }
    val transactionAmount = rememberSaveable { mutableStateOf("") }
    val isRent = rememberSaveable { mutableStateOf(true) }

    val filterPropertyId = rememberSaveable { mutableStateOf("") }
    val filterPropertyExpanded = rememberSaveable { mutableStateOf(false) }
    val filterStart = rememberSaveable { mutableStateOf("") }
    val filterEnd = rememberSaveable { mutableStateOf("") }
    val reportState = rememberSaveable { mutableStateOf(ReportSummary()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(text = "Invoices", style = MaterialTheme.typography.titleLarge)
        ExposedDropdownMenuBox(expanded = invoicePropertyExpanded.value, onExpandedChange = { invoicePropertyExpanded.value = it }) {
            OutlinedTextField(
                value = properties.firstOrNull { it.id == invoicePropertyId.value }?.name ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Property") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = invoicePropertyExpanded.value) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(expanded = invoicePropertyExpanded.value, onDismissRequest = { invoicePropertyExpanded.value = false }) {
                properties.forEach { property ->
                    DropdownMenuItem(
                        text = { Text(property.name) },
                        onClick = {
                            invoicePropertyId.value = property.id
                            invoicePropertyExpanded.value = false
                        }
                    )
                }
            }
        }
        OutlinedTextField(
            value = vendor.value,
            onValueChange = { vendor.value = it },
            label = { Text("Vendor / Payee") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = serviceDate.value,
            onValueChange = { serviceDate.value = it },
            label = { Text("Service Date") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = paymentDate.value,
            onValueChange = { paymentDate.value = it },
            label = { Text("Payment Date") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = invoiceAmount.value,
            onValueChange = { invoiceAmount.value = it },
            label = { Text("Amount") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = notes.value,
            onValueChange = { notes.value = it },
            label = { Text("Notes / Auto-fill summary") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                val amount = invoiceAmount.value.toDoubleOrNull()
                if (amount != null && invoicePropertyId.value.isNotBlank()) {
                    viewModel.addInvoice(
                        propertyId = invoicePropertyId.value,
                        vendor = vendor.value,
                        serviceDate = serviceDate.value,
                        paymentDate = paymentDate.value.takeIf { it.isNotBlank() },
                        amount = amount,
                        notes = notes.value.takeIf { it.isNotBlank() }
                    )
                    vendor.value = ""
                    serviceDate.value = ""
                    paymentDate.value = ""
                    invoiceAmount.value = ""
                    notes.value = ""
                }
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Save Invoice")
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(invoices, key = { it.id }) { invoice ->
                InvoiceCard(
                    invoice = invoice,
                    propertyName = viewModel.getPropertyName(invoice.propertyId),
                    onDelete = { viewModel.deleteInvoice(invoice.id) }
                )
            }
        }

        Divider(thickness = 2.dp)

        Text(text = "Transactions", style = MaterialTheme.typography.titleLarge)
        ExposedDropdownMenuBox(expanded = transactionPropertyExpanded.value, onExpandedChange = { transactionPropertyExpanded.value = it }) {
            OutlinedTextField(
                value = properties.firstOrNull { it.id == transactionPropertyId.value }?.name ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Property") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = transactionPropertyExpanded.value) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(expanded = transactionPropertyExpanded.value, onDismissRequest = { transactionPropertyExpanded.value = false }) {
                properties.forEach { property ->
                    DropdownMenuItem(
                        text = { Text(property.name) },
                        onClick = {
                            transactionPropertyId.value = property.id
                            transactionPropertyExpanded.value = false
                        }
                    )
                }
            }
        }
        ExposedDropdownMenuBox(expanded = transactionTenantExpanded.value, onExpandedChange = { transactionTenantExpanded.value = it }) {
            OutlinedTextField(
                value = tenants.firstOrNull { it.id == transactionTenantId.value }?.name ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Tenant (optional)") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = transactionTenantExpanded.value) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(expanded = transactionTenantExpanded.value, onDismissRequest = { transactionTenantExpanded.value = false }) {
                tenants.forEach { tenant ->
                    DropdownMenuItem(
                        text = { Text(tenant.name) },
                        onClick = {
                            transactionTenantId.value = tenant.id
                            transactionTenantExpanded.value = false
                        }
                    )
                }
            }
        }
        OutlinedTextField(
            value = transactionDate.value,
            onValueChange = { transactionDate.value = it },
            label = { Text("Payment Date") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = transactionAmount.value,
            onValueChange = { transactionAmount.value = it },
            label = { Text("Amount") },
            modifier = Modifier.fillMaxWidth()
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { isRent.value = true }, enabled = !isRent.value) { Text("Rent") }
            Button(onClick = { isRent.value = false }, enabled = isRent.value) { Text("Expense") }
            Text(text = if (isRent.value) "Rent income" else "Expense")
        }
        Button(
            onClick = {
                val amount = transactionAmount.value.toDoubleOrNull()
                if (amount != null && transactionPropertyId.value.isNotBlank()) {
                    viewModel.addRentTransaction(
                        propertyId = transactionPropertyId.value,
                        tenantId = transactionTenantId.value.ifBlank { "" },
                        paymentDate = transactionDate.value,
                        amount = amount,
                        isRent = isRent.value
                    )
                    transactionDate.value = ""
                    transactionAmount.value = ""
                }
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Save Transaction")
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(transactions, key = { it.id }) { transaction ->
                TransactionCard(
                    transaction = transaction,
                    propertyName = viewModel.getPropertyName(transaction.propertyId),
                    tenantName = tenants.firstOrNull { it.id == transaction.tenantId }?.name,
                    onDelete = { viewModel.deleteTransaction(transaction.id) }
                )
            }
        }

        Divider(thickness = 2.dp)

        Text(text = "Reports", style = MaterialTheme.typography.titleLarge)
        ExposedDropdownMenuBox(expanded = filterPropertyExpanded.value, onExpandedChange = { filterPropertyExpanded.value = it }) {
            OutlinedTextField(
                value = properties.firstOrNull { it.id == filterPropertyId.value }?.name ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Property") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = filterPropertyExpanded.value) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(expanded = filterPropertyExpanded.value, onDismissRequest = { filterPropertyExpanded.value = false }) {
                DropdownMenuItem(text = { Text("All Properties") }, onClick = {
                    filterPropertyId.value = ""
                    filterPropertyExpanded.value = false
                })
                properties.forEach { property ->
                    DropdownMenuItem(
                        text = { Text(property.name) },
                        onClick = {
                            filterPropertyId.value = property.id
                            filterPropertyExpanded.value = false
                        }
                    )
                }
            }
        }
        OutlinedTextField(
            value = filterStart.value,
            onValueChange = { filterStart.value = it },
            label = { Text("Start Date") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = filterEnd.value,
            onValueChange = { filterEnd.value = it },
            label = { Text("End Date") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                reportState.value = buildReport(
                    propertyId = filterPropertyId.value.takeIf { it.isNotBlank() },
                    startDate = filterStart.value.takeIf { it.isNotBlank() },
                    endDate = filterEnd.value.takeIf { it.isNotBlank() },
                    invoices = invoices,
                    transactions = transactions
                )
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Generate Report")
        }

        ReportCard(report = reportState.value)
    }
}

@Composable
private fun InvoiceCard(invoice: Invoice, propertyName: String, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = propertyName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(text = "Vendor: ${invoice.vendor}")
            Text(text = "Service Date: ${invoice.serviceDate}")
            invoice.paymentDate?.let { Text(text = "Payment Date: $it") }
            Text(text = "Amount: ${"%.2f".format(invoice.amount)}")
            invoice.notes?.let { Text(text = it) }
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                Button(onClick = onDelete) { Text("Delete") }
            }
        }
    }
}

@Composable
private fun TransactionCard(
    transaction: RentTransaction,
    propertyName: String,
    tenantName: String?,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = propertyName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            tenantName?.let { Text(text = "Tenant: $it") }
            Text(text = "Date: ${transaction.paymentDate}")
            Text(text = "Amount: ${"%.2f".format(transaction.amount)}")
            Text(text = if (transaction.isRent) "Rent Payment" else "Expense")
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                Button(onClick = onDelete) { Text("Delete") }
            }
        }
    }
}

data class ReportSummary(
    val totalIncome: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val netIncome: Double = 0.0
)

private fun buildReport(
    propertyId: String?,
    startDate: String?,
    endDate: String?,
    invoices: List<Invoice>,
    transactions: List<RentTransaction>
): ReportSummary {
    val filteredTransactions = transactions.filter { transaction ->
        (propertyId == null || transaction.propertyId == propertyId) &&
            (startDate == null || transaction.paymentDate >= startDate) &&
            (endDate == null || transaction.paymentDate <= endDate)
    }
    val filteredInvoices = invoices.filter { invoice ->
        (propertyId == null || invoice.propertyId == propertyId) &&
            (startDate == null || invoice.serviceDate >= startDate) &&
            (endDate == null || invoice.serviceDate <= endDate)
    }
    val income = filteredTransactions.filter { it.isRent }.sumOf { it.amount }
    val expensesFromTransactions = filteredTransactions.filterNot { it.isRent }.sumOf { it.amount }
    val expensesFromInvoices = filteredInvoices.sumOf { it.amount }
    val totalExpenses = expensesFromTransactions + expensesFromInvoices
    val netIncome = income - totalExpenses
    return ReportSummary(totalIncome = income, totalExpenses = totalExpenses, netIncome = netIncome)
}

@Composable
private fun ReportCard(report: ReportSummary) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "Rental Income & Expense Report", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(text = "Total Income: ${"%.2f".format(report.totalIncome)}")
            Text(text = "Total Expenses: ${"%.2f".format(report.totalExpenses)}")
            Text(text = "Net Income: ${"%.2f".format(report.netIncome)}")
            Text(text = "Tax Format: Ontario-aligned summary")
        }
    }
}
