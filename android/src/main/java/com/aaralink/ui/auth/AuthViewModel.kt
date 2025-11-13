package com.aaralink.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aaralink.shared.auth.AuthError
import com.aaralink.shared.auth.AuthResult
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
import kotlinx.coroutines.launch

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    data class Success(val session: UserSession) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel(private val userAuth: UserAuth) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _storedCredentials = MutableStateFlow<StoredCredentials?>(null)
    val storedCredentials: StateFlow<StoredCredentials?> = _storedCredentials.asStateFlow()

    val roles: List<UserRole> = UserRole.entries.toList()

    private val _selectedRole = MutableStateFlow(UserRole.TENANT)
    val selectedRole: StateFlow<UserRole> = _selectedRole.asStateFlow()

    init {
        viewModelScope.launch {
            _storedCredentials.value = userAuth.getStoredCredentials()
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = userAuth.login(LoginCredentials(email, password))
            handleResult(result)
        }
    }

    fun register(fullName: String, email: String, password: String, phone: String?) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val request = RegistrationRequest(fullName, email, password, _selectedRole.value, phone)
            val result = userAuth.register(request)
            handleResult(result)
        }
    }

    fun verifyOtp(email: String, otp: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = userAuth.verifyOtp(OtpVerification(email, otp))
            handleResult(result)
        }
    }

    fun clearState() {
        _uiState.value = AuthUiState.Idle
    }

    fun selectRole(role: UserRole) {
        _selectedRole.value = role
    }

    private fun handleResult(result: AuthResult<UserSession>) {
        _uiState.value = when (result) {
            is AuthResult.Success -> {
                _selectedRole.value = result.data.profile.role
                AuthUiState.Success(result.data)
            }
            is AuthResult.Failure -> AuthUiState.Error(
                when (result.error) {
                    AuthError.InvalidCredentials -> "Invalid email or password."
                    AuthError.InvalidOtp -> "Invalid OTP code."
                    AuthError.UserAlreadyExists -> "An account with this email already exists."
                    AuthError.Network -> "Network error. Please try again."
                    is AuthError.Unknown -> result.error.message ?: "Unknown error"
                }
            )
        }
    }
}
