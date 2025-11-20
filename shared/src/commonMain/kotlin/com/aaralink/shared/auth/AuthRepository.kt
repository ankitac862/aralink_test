package com.aaralink.shared.auth

import com.aaralink.shared.models.LoginCredentials
import com.aaralink.shared.models.RegistrationRequest
import com.aaralink.shared.models.UserRole
import com.aaralink.shared.models.UserSession

interface AuthRepository {
    suspend fun register(request: RegistrationRequest): AuthResult<UserSession>
    suspend fun login(credentials: LoginCredentials): AuthResult<UserSession>
    suspend fun verifyOtp(email: String, otp: String): AuthResult<UserSession>
    suspend fun socialLogin(provider: SocialProvider, role: UserRole? = null): AuthResult<UserSession>
}
