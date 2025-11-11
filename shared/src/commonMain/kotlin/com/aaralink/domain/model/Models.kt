package com.aaralink.domain.model

import kotlin.random.Random

private val hexDigits = charArrayOf('0','1','2','3','4','5','6','7','8','9','a','b','c','d','e','f')

private fun randomId(): String {
    val bytes = Random.nextBytes(16)
    val builder = StringBuilder(bytes.size * 2)
    for (byte in bytes) {
        val value = byte.toInt() and 0xFF
        builder.append(hexDigits[value ushr 4])
        builder.append(hexDigits[value and 0x0F])
    }
    return builder.toString()
}

data class Property(
    val id: String = randomId(),
    val name: String,
    val address: String,
    val units: List<UnitDetail>,
    val isActive: Boolean = true
)

data class UnitDetail(
    val id: String = randomId(),
    val name: String,
    val subUnits: List<String>,
    val tenantId: String? = null
)

data class Tenant(
    val id: String = randomId(),
    val name: String,
    val email: String,
    val phone: String,
    val propertyId: String,
    val isActive: Boolean = true
)

data class MaintenanceRequest(
    val id: String = randomId(),
    val propertyId: String,
    val unitName: String,
    val description: String,
    val mediaAttachment: String? = null,
    val status: MaintenanceStatus = MaintenanceStatus.Open,
    val resolutionNotes: String? = null
)

enum class MaintenanceStatus { Open, InProgress, Resolved }

data class Applicant(
    val id: String = randomId(),
    val name: String,
    val phone: String,
    val email: String,
    val status: ApplicationStatus = ApplicationStatus.Draft
)

enum class ApplicationStatus { Draft, Submitted, Screening, Approved, Rejected }

data class Invoice(
    val id: String = randomId(),
    val propertyId: String,
    val vendor: String,
    val serviceDate: String,
    val paymentDate: String?,
    val amount: Double,
    val notes: String?
)

data class RentTransaction(
    val id: String = randomId(),
    val propertyId: String,
    val tenantId: String,
    val paymentDate: String,
    val amount: Double,
    val isRent: Boolean
)
