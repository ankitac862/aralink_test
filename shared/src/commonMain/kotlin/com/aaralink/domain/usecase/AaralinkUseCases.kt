package com.aaralink.domain.usecase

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

class GetPropertiesUseCase(private val repository: AaralinkRepository) {
    operator fun invoke(): Flow<List<Property>> = repository.properties
}

class AddPropertyUseCase(private val repository: AaralinkRepository) {
    suspend operator fun invoke(name: String, address: String, units: List<UnitDetail>) {
        repository.addProperty(name, address, units)
    }
}

class TogglePropertyActiveUseCase(private val repository: AaralinkRepository) {
    suspend operator fun invoke(id: String) {
        repository.togglePropertyActive(id)
    }
}

class GetTenantsUseCase(private val repository: AaralinkRepository) {
    operator fun invoke(): Flow<List<Tenant>> = repository.tenants
}

class AddTenantUseCase(private val repository: AaralinkRepository) {
    suspend operator fun invoke(name: String, email: String, phone: String, propertyId: String) {
        repository.addTenant(name, email, phone, propertyId)
    }
}

class UpdateTenantStatusUseCase(private val repository: AaralinkRepository) {
    suspend operator fun invoke(id: String, isActive: Boolean) {
        repository.updateTenantStatus(id, isActive)
    }
}

class DeleteTenantUseCase(private val repository: AaralinkRepository) {
    suspend operator fun invoke(id: String) {
        repository.deleteTenant(id)
    }
}

class GetMaintenanceUseCase(private val repository: AaralinkRepository) {
    operator fun invoke(): Flow<List<MaintenanceRequest>> = repository.maintenanceRequests
}

class AddMaintenanceRequestUseCase(private val repository: AaralinkRepository) {
    suspend operator fun invoke(
        propertyId: String,
        unitName: String,
        description: String,
        mediaAttachment: String?
    ) {
        repository.addMaintenanceRequest(propertyId, unitName, description, mediaAttachment)
    }
}

class UpdateMaintenanceStatusUseCase(private val repository: AaralinkRepository) {
    suspend operator fun invoke(id: String, status: MaintenanceStatus, resolutionNotes: String?) {
        repository.updateMaintenanceStatus(id, status, resolutionNotes)
    }
}

class GetApplicantsUseCase(private val repository: AaralinkRepository) {
    operator fun invoke(): Flow<List<Applicant>> = repository.applicants
}

class AddApplicantUseCase(private val repository: AaralinkRepository) {
    suspend operator fun invoke(name: String, phone: String, email: String) {
        repository.addApplicant(name, phone, email)
    }
}

class UpdateApplicantStatusUseCase(private val repository: AaralinkRepository) {
    suspend operator fun invoke(id: String, status: ApplicationStatus) {
        repository.updateApplicantStatus(id, status)
    }
}

class GetInvoicesUseCase(private val repository: AaralinkRepository) {
    operator fun invoke(): Flow<List<Invoice>> = repository.invoices
}

class AddInvoiceUseCase(private val repository: AaralinkRepository) {
    suspend operator fun invoke(
        propertyId: String,
        vendor: String,
        serviceDate: String,
        paymentDate: String?,
        amount: Double,
        notes: String?
    ) {
        repository.addInvoice(propertyId, vendor, serviceDate, paymentDate, amount, notes)
    }
}

class DeleteInvoiceUseCase(private val repository: AaralinkRepository) {
    suspend operator fun invoke(id: String) {
        repository.deleteInvoice(id)
    }
}

class GetTransactionsUseCase(private val repository: AaralinkRepository) {
    operator fun invoke(): Flow<List<RentTransaction>> = repository.transactions
}

class AddRentTransactionUseCase(private val repository: AaralinkRepository) {
    suspend operator fun invoke(
        propertyId: String,
        tenantId: String,
        paymentDate: String,
        amount: Double,
        isRent: Boolean
    ) {
        repository.addRentTransaction(propertyId, tenantId, paymentDate, amount, isRent)
    }
}

class DeleteTransactionUseCase(private val repository: AaralinkRepository) {
    suspend operator fun invoke(id: String) {
        repository.deleteTransaction(id)
    }
}

data class AaralinkUseCases(
    val getProperties: GetPropertiesUseCase,
    val addProperty: AddPropertyUseCase,
    val togglePropertyActive: TogglePropertyActiveUseCase,
    val getTenants: GetTenantsUseCase,
    val addTenant: AddTenantUseCase,
    val updateTenantStatus: UpdateTenantStatusUseCase,
    val deleteTenant: DeleteTenantUseCase,
    val getMaintenance: GetMaintenanceUseCase,
    val addMaintenanceRequest: AddMaintenanceRequestUseCase,
    val updateMaintenanceStatus: UpdateMaintenanceStatusUseCase,
    val getApplicants: GetApplicantsUseCase,
    val addApplicant: AddApplicantUseCase,
    val updateApplicantStatus: UpdateApplicantStatusUseCase,
    val getInvoices: GetInvoicesUseCase,
    val addInvoice: AddInvoiceUseCase,
    val deleteInvoice: DeleteInvoiceUseCase,
    val getTransactions: GetTransactionsUseCase,
    val addRentTransaction: AddRentTransactionUseCase,
    val deleteTransaction: DeleteTransactionUseCase
)

fun provideAaralinkUseCases(repository: AaralinkRepository) = AaralinkUseCases(
    getProperties = GetPropertiesUseCase(repository),
    addProperty = AddPropertyUseCase(repository),
    togglePropertyActive = TogglePropertyActiveUseCase(repository),
    getTenants = GetTenantsUseCase(repository),
    addTenant = AddTenantUseCase(repository),
    updateTenantStatus = UpdateTenantStatusUseCase(repository),
    deleteTenant = DeleteTenantUseCase(repository),
    getMaintenance = GetMaintenanceUseCase(repository),
    addMaintenanceRequest = AddMaintenanceRequestUseCase(repository),
    updateMaintenanceStatus = UpdateMaintenanceStatusUseCase(repository),
    getApplicants = GetApplicantsUseCase(repository),
    addApplicant = AddApplicantUseCase(repository),
    updateApplicantStatus = UpdateApplicantStatusUseCase(repository),
    getInvoices = GetInvoicesUseCase(repository),
    addInvoice = AddInvoiceUseCase(repository),
    deleteInvoice = DeleteInvoiceUseCase(repository),
    getTransactions = GetTransactionsUseCase(repository),
    addRentTransaction = AddRentTransactionUseCase(repository),
    deleteTransaction = DeleteTransactionUseCase(repository)
)
