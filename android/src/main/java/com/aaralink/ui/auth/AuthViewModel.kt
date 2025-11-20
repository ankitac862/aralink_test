package com.aaralink.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aaralink.shared.auth.AuthError
import com.aaralink.shared.auth.AuthResult
import com.aaralink.shared.auth.SocialProvider
import com.aaralink.shared.auth.UserAuth
import com.aaralink.shared.models.LoginCredentials
import com.aaralink.shared.models.OtpVerification
import com.aaralink.shared.models.RegistrationRequest
import com.aaralink.shared.models.StoredCredentials
import com.aaralink.shared.models.UserRole
import com.aaralink.shared.models.UserSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(private val userAuth: UserAuth) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _storedCredentials = MutableStateFlow<StoredCredentials?>(null)
    val storedCredentials: StateFlow<StoredCredentials?> = _storedCredentials.asStateFlow()

    val roles: List<UserRole> = UserRole.entries.toList()

    init {
        viewModelScope.launch {
            _storedCredentials.value = userAuth.getStoredCredentials()
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, session = null) }
            val result = userAuth.login(LoginCredentials(email, password))
            handleResult(result)
        }
    }

    fun register(fullName: String, email: String, password: String, role: UserRole) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, session = null) }
            val request = RegistrationRequest(
                fullName = fullName,
                email = email,
                password = password,
                role = role,
                phone = null   // If you add phone later, replace this
            )
            val result = userAuth.register(request)
            handleResult(result)
        }
    }

    fun verifyOtp(email: String, otp: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, session = null) }
            val result = userAuth.verifyOtp(OtpVerification(email, otp))
            handleResult(result)
        }
    }

    fun loginWithGoogle() = socialLogin(SocialProvider.GOOGLE, null)

    fun loginWithApple() = socialLogin(SocialProvider.APPLE, null)

    fun registerWithGoogle(role: UserRole) = socialLogin(SocialProvider.GOOGLE, role)

    fun registerWithApple(role: UserRole) = socialLogin(SocialProvider.APPLE, role)

    fun clearState() {
        _uiState.update { it.copy(isLoading = false, errorMessage = null, session = null) }
    }

    fun selectRole(role: UserRole) {
        _uiState.update { it.copy(selectedRole = role) }
    }

    private fun handleResult(result: AuthResult<UserSession>) {
        when (result) {
            is AuthResult.Success -> {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        session = result.data,
                        selectedRole = result.data.profile.role,
                        errorMessage = null,
                    )
                }
            }

            is AuthResult.Failure -> {
                val message = when (result.error) {
                    AuthError.InvalidCredentials -> "Invalid email or password."
                    AuthError.InvalidOtp -> "Invalid OTP code."
                    AuthError.UserAlreadyExists -> "An account with this email already exists."
                    AuthError.Network -> "Network error. Please try again."
                    is AuthError.Unknown -> result.error.message ?: "Unknown error"
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = message,
                        session = null,
                    )
                }
            }
        }
    }

    private fun socialLogin(provider: SocialProvider, role: UserRole?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, session = null) }
            val result = userAuth.socialLogin(provider, role)
            handleResult(result)
        }
    }
}
