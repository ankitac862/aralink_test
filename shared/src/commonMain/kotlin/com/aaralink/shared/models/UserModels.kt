package com.aaralink.shared.models

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant

/**
 * Represents a user profile that can be shared across mobile platforms.
 */
data class UserProfile(
    val id: String,
    val fullName: String,
    val email: String,
    val phoneNumber: String?,
    val role: UserRole,
    val createdAt: Instant = Clock.System.now()
)

data class UserSession(
    val profile: UserProfile,
    val authToken: String,
    val refreshToken: String,
    val expiresAt: Instant
)

data class LoginCredentials(
    val email: String,
    val password: String
)

data class RegistrationRequest(
    val fullName: String,
    val email: String,
    val password: String,
    val role: UserRole,
    val phoneNumber: String?
)

data class OtpVerification(
    val email: String,
    val otp: String
)

enum class UserRole {
    TENANT,
    PROPERTY_MANAGER,
    LANDLORD
}

data class StoredCredentials(
    val email: String,
    val password: String,
    val authToken: String?
)
