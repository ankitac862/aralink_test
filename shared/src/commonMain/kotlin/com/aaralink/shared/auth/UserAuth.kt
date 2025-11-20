package com.aaralink.shared.auth

import com.aaralink.shared.auth.SocialProvider
import com.aaralink.shared.models.LoginCredentials
import com.aaralink.shared.models.OtpVerification
import com.aaralink.shared.models.RegistrationRequest
import com.aaralink.shared.models.StoredCredentials
import com.aaralink.shared.models.UserRole
import com.aaralink.shared.models.UserSession
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UserAuth(
    private val repository: AuthRepository,
    private val credentialStore: CredentialStore,
    dispatcher: CoroutineDispatcher = Dispatchers.Default
) {
    private val scope = CoroutineScope(SupervisorJob() + dispatcher)

    private val _sessionState = MutableStateFlow<AuthResult<UserSession>?>(null)
    val sessionState: StateFlow<AuthResult<UserSession>?> = _sessionState.asStateFlow()

    suspend fun register(request: RegistrationRequest): AuthResult<UserSession> {
        val result = repository.register(request)
        handleResult(result, StoredCredentials(request.email, request.password, (result as? AuthResult.Success)?.data?.authToken))
        return result
    }

    suspend fun login(credentials: LoginCredentials): AuthResult<UserSession> {
        val result = repository.login(credentials)
        handleResult(result, StoredCredentials(credentials.email, credentials.password, (result as? AuthResult.Success)?.data?.authToken))
        return result
    }

    suspend fun verifyOtp(verification: OtpVerification): AuthResult<UserSession> {
        val result = repository.verifyOtp(verification.email, verification.otp)
        val stored = credentialStore.read()
        val password = stored?.password ?: ""
        handleResult(result, StoredCredentials(verification.email, password, (result as? AuthResult.Success)?.data?.authToken))
        return result
    }

    suspend fun socialLogin(provider: SocialProvider, role: UserRole? = null): AuthResult<UserSession> {
        val result = repository.socialLogin(provider, role)
        val email = (result as? AuthResult.Success)?.data?.profile?.email ?: "${provider.name.lowercase()}@aaralink.social"
        handleResult(result, StoredCredentials(email, "", (result as? AuthResult.Success)?.data?.authToken))
        return result
    }

    suspend fun storeCredentials(credentials: StoredCredentials) {
        credentialStore.save(credentials)
    }

    suspend fun getStoredCredentials(): StoredCredentials? = credentialStore.read()

    suspend fun clearCredentials() {
        credentialStore.clear()
    }

    private fun handleResult(result: AuthResult<UserSession>, credentials: StoredCredentials) {
        scope.launch {
            when (result) {
                is AuthResult.Success -> {
                    credentialStore.save(credentials)
                    _sessionState.value = result
                }
                is AuthResult.Failure -> _sessionState.value = result
            }
        }
    }
}
