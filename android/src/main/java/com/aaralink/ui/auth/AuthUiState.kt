package com.aaralink.ui.auth

import com.aaralink.shared.models.UserRole
import com.aaralink.shared.models.UserSession

data class AuthUiState(
    val isLoading: Boolean = false,
    val selectedRole: UserRole = UserRole.TENANT,
    val session: UserSession? = null,
    val errorMessage: String? = null,
)
