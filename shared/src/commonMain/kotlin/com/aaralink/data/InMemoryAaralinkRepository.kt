package com.aaralink.data

import com.aaralink.domain.model.Applicant
import com.aaralink.domain.model.ApplicationStatus
import com.aaralink.domain.model.Invoice
import com.aaralink.domain.model.MaintenanceRequest
import com.aaralink.domain.model.MaintenanceStatus
import com.aaralink.domain.model.Property
import com.aaralink.domain.model.RentTransaction
import com.aaralink.domain.model.Tenant
import com.aaralink.domain.model.UnitDetail
import com.aaralink.domain.repository.AaralinkRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class InMemoryAaralinkRepository : AaralinkRepository {
    private val _properties = MutableStateFlow<List<Property>>(emptyList())
    override val properties: Flow<List<Property>> = _properties.asStateFlow()

    private val _tenants = MutableStateFlow<List<Tenant>>(emptyList())
    override val tenants: Flow<List<Tenant>> = _tenants.asStateFlow()

    private val _maintenanceRequests = MutableStateFlow<List<MaintenanceRequest>>(emptyList())
    override val maintenanceRequests: Flow<List<MaintenanceRequest>> = _maintenanceRequests.asStateFlow()

    private val _applicants = MutableStateFlow<List<Applicant>>(emptyList())
    override val applicants: Flow<List<Applicant>> = _applicants.asStateFlow()

    private val _invoices = MutableStateFlow<List<Invoice>>(emptyList())
    override val invoices: Flow<List<Invoice>> = _invoices.asStateFlow()

    private val _transactions = MutableStateFlow<List<RentTransaction>>(emptyList())
    override val transactions: Flow<List<RentTransaction>> = _transactions.asStateFlow()

    override suspend fun addProperty(name: String, address: String, units: List<UnitDetail>) {
        val property = Property(name = name, address = address, units = units)
        _properties.value = _properties.value + property
    }

    override suspend fun updateProperty(property: Property) {
        _properties.value = _properties.value.map { existing ->
            if (existing.id == property.id) property else existing
        }
    }

    override suspend fun togglePropertyActive(id: String) {
        _properties.value = _properties.value.map { property ->
            if (property.id == id) property.copy(isActive = !property.isActive) else property
        }
    }

    override suspend fun addTenant(name: String, email: String, phone: String, propertyId: String) {
        val tenant = Tenant(name = name, email = email, phone = phone, propertyId = propertyId)
        _tenants.value = _tenants.value + tenant
    }

    override suspend fun updateTenantStatus(id: String, isActive: Boolean) {
        _tenants.value = _tenants.value.map { tenant ->
            if (tenant.id == id) tenant.copy(isActive = isActive) else tenant
        }
    }

    override suspend fun deleteTenant(id: String) {
        _tenants.value = _tenants.value.filterNot { it.id == id }
    }

    override suspend fun addMaintenanceRequest(
        propertyId: String,
        unitName: String,
        description: String,
        mediaAttachment: String?
    ) {
        val request = MaintenanceRequest(
            propertyId = propertyId,
            unitName = unitName,
            description = description,
            mediaAttachment = mediaAttachment
        )
        _maintenanceRequests.value = _maintenanceRequests.value + request
    }

    override suspend fun updateMaintenanceStatus(
        id: String,
        status: MaintenanceStatus,
        resolutionNotes: String?
    ) {
        _maintenanceRequests.value = _maintenanceRequests.value.map { request ->
            if (request.id == id) {
                request.copy(status = status, resolutionNotes = resolutionNotes)
            } else {
                request
            }
        }
    }

    override suspend fun addApplicant(name: String, phone: String, email: String) {
        val applicant = Applicant(name = name, phone = phone, email = email)
        _applicants.value = _applicants.value + applicant
    }

    override suspend fun updateApplicantStatus(id: String, status: ApplicationStatus) {
        _applicants.value = _applicants.value.map { applicant ->
            if (applicant.id == id) applicant.copy(status = status) else applicant
        }
    }

    override suspend fun addInvoice(
        propertyId: String,
        vendor: String,
        serviceDate: String,
        paymentDate: String?,
        amount: Double,
        notes: String?
    ) {
        val invoice = Invoice(
            propertyId = propertyId,
            vendor = vendor,
            serviceDate = serviceDate,
            paymentDate = paymentDate,
            amount = amount,
            notes = notes
        )
        _invoices.value = _invoices.value + invoice
    }

    override suspend fun deleteInvoice(id: String) {
        _invoices.value = _invoices.value.filterNot { it.id == id }
    }

    override suspend fun addRentTransaction(
        propertyId: String,
        tenantId: String,
        paymentDate: String,
        amount: Double,
        isRent: Boolean
    ) {
        val transaction = RentTransaction(
            propertyId = propertyId,
            tenantId = tenantId,
            paymentDate = paymentDate,
            amount = amount,
            isRent = isRent
        )
        _transactions.value = _transactions.value + transaction
    }

    override suspend fun deleteTransaction(id: String) {
        _transactions.value = _transactions.value.filterNot { it.id == id }
    }
}
