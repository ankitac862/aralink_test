package com.aaralink.domain.repository

import com.aaralink.domain.model.Applicant
import com.aaralink.domain.model.ApplicationStatus
import com.aaralink.domain.model.Invoice
import com.aaralink.domain.model.MaintenanceRequest
import com.aaralink.domain.model.MaintenanceStatus
import com.aaralink.domain.model.Property
import com.aaralink.domain.model.RentTransaction
import com.aaralink.domain.model.Tenant
import com.aaralink.domain.model.UnitDetail
import kotlinx.coroutines.flow.Flow

interface AaralinkRepository {
    val properties: Flow<List<Property>>
    val tenants: Flow<List<Tenant>>
    val maintenanceRequests: Flow<List<MaintenanceRequest>>
    val applicants: Flow<List<Applicant>>
    val invoices: Flow<List<Invoice>>
    val transactions: Flow<List<RentTransaction>>

    suspend fun addProperty(name: String, address: String, units: List<UnitDetail>)
    suspend fun updateProperty(property: Property)
    suspend fun togglePropertyActive(id: String)

    suspend fun addTenant(name: String, email: String, phone: String, propertyId: String)
    suspend fun updateTenantStatus(id: String, isActive: Boolean)
    suspend fun deleteTenant(id: String)

    suspend fun addMaintenanceRequest(
        propertyId: String,
        unitName: String,
        description: String,
        mediaAttachment: String?
    )

    suspend fun updateMaintenanceStatus(id: String, status: MaintenanceStatus, resolutionNotes: String?)

    suspend fun addApplicant(name: String, phone: String, email: String)
    suspend fun updateApplicantStatus(id: String, status: ApplicationStatus)

    suspend fun addInvoice(
        propertyId: String,
        vendor: String,
        serviceDate: String,
        paymentDate: String?,
        amount: Double,
        notes: String?
    )

    suspend fun deleteInvoice(id: String)

    suspend fun addRentTransaction(
        propertyId: String,
        tenantId: String,
        paymentDate: String,
        amount: Double,
        isRent: Boolean
    )

    suspend fun deleteTransaction(id: String)
}
