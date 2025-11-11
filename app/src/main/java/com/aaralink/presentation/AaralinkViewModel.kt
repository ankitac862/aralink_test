package com.aaralink.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.aaralink.data.InMemoryAaralinkRepository
import com.aaralink.domain.model.ApplicationStatus
import com.aaralink.domain.model.MaintenanceRequest
import com.aaralink.domain.model.MaintenanceStatus
import com.aaralink.domain.model.Property
import com.aaralink.domain.model.RentTransaction
import com.aaralink.domain.model.Tenant
import com.aaralink.domain.model.UnitDetail
import com.aaralink.domain.usecase.AaralinkUseCases
import com.aaralink.domain.usecase.provideAaralinkUseCases
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AaralinkViewModel(private val useCases: AaralinkUseCases) : ViewModel() {

    val dashboardState: StateFlow<DashboardState> = combine(
        useCases.getProperties(),
        useCases.getTenants(),
        useCases.getMaintenance(),
        useCases.getApplicants(),
        useCases.getTransactions()
    ) { properties, tenants, maintenance, applicants, transactions ->
        DashboardState(
            propertyCount = properties.count { it.isActive },
            tenantCount = tenants.count { it.isActive },
            openMaintenance = maintenance.count { it.status != MaintenanceStatus.Resolved },
            applicantsPending = applicants.count { it.status != ApplicationStatus.Approved },
            rentOutstanding = calculateNetCashflow(transactions)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardState()
    )

    val properties: StateFlow<List<Property>> = useCases.getProperties()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val tenants: StateFlow<List<Tenant>> = useCases.getTenants()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val maintenance: StateFlow<List<MaintenanceRequest>> = useCases.getMaintenance()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val applicants = useCases.getApplicants()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val invoices = useCases.getInvoices()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val transactions = useCases.getTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val propertyMap: StateFlow<Map<String, Property>> = properties
        .map { list -> list.associateBy { it.id } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    fun addProperty(name: String, address: String, units: List<UnitDetail>) {
        viewModelScope.launch {
            useCases.addProperty(name, address, units)
        }
    }

    fun togglePropertyActive(id: String) {
        viewModelScope.launch { useCases.togglePropertyActive(id) }
    }

    fun addTenant(name: String, email: String, phone: String, propertyId: String) {
        viewModelScope.launch {
            useCases.addTenant(name, email, phone, propertyId)
        }
    }

    fun updateTenantStatus(id: String, isActive: Boolean) {
        viewModelScope.launch { useCases.updateTenantStatus(id, isActive) }
    }

    fun deleteTenant(id: String) {
        viewModelScope.launch { useCases.deleteTenant(id) }
    }

    fun addMaintenanceRequest(
        propertyId: String,
        unitName: String,
        description: String,
        mediaAttachment: String?
    ) {
        viewModelScope.launch {
            useCases.addMaintenanceRequest(propertyId, unitName, description, mediaAttachment)
        }
    }

    fun updateMaintenanceStatus(id: String, status: MaintenanceStatus, resolutionNotes: String?) {
        viewModelScope.launch {
            useCases.updateMaintenanceStatus(id, status, resolutionNotes)
        }
    }

    fun addApplicant(name: String, phone: String, email: String) {
        viewModelScope.launch { useCases.addApplicant(name, phone, email) }
    }

    fun updateApplicantStatus(id: String, status: ApplicationStatus) {
        viewModelScope.launch { useCases.updateApplicantStatus(id, status) }
    }

    fun addInvoice(
        propertyId: String,
        vendor: String,
        serviceDate: String,
        paymentDate: String?,
        amount: Double,
        notes: String?
    ) {
        viewModelScope.launch {
            useCases.addInvoice(propertyId, vendor, serviceDate, paymentDate, amount, notes)
        }
    }

    fun deleteInvoice(id: String) {
        viewModelScope.launch { useCases.deleteInvoice(id) }
    }

    fun addRentTransaction(
        propertyId: String,
        tenantId: String,
        paymentDate: String,
        amount: Double,
        isRent: Boolean
    ) {
        viewModelScope.launch {
            useCases.addRentTransaction(propertyId, tenantId, paymentDate, amount, isRent)
        }
    }

    fun deleteTransaction(id: String) {
        viewModelScope.launch { useCases.deleteTransaction(id) }
    }

    fun getTenantsForProperty(propertyId: String): List<Tenant> {
        return tenants.value.filter { it.propertyId == propertyId }
    }

    fun getPropertyName(propertyId: String): String {
        return propertyMap.value[propertyId]?.name ?: "Unknown"
    }

    private fun calculateNetCashflow(transactions: List<RentTransaction>): Double {
        val rentPayments = transactions.filter { it.isRent }.sumOf { it.amount }
        val expenses = transactions.filterNot { it.isRent }.sumOf { it.amount }
        return rentPayments - expenses
    }
}

class AaralinkViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AaralinkViewModel::class.java)) {
            val repository = InMemoryAaralinkRepository()
            val useCases = provideAaralinkUseCases(repository)
            @Suppress("UNCHECKED_CAST")
            return AaralinkViewModel(useCases) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

data class DashboardState(
    val propertyCount: Int = 0,
    val tenantCount: Int = 0,
    val openMaintenance: Int = 0,
    val applicantsPending: Int = 0,
    val rentOutstanding: Double = 0.0
)
