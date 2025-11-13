package com.aaralink.shared.auth

sealed class AuthResult<out T> {
    data class Success<T>(val data: T) : AuthResult<T>()
    data class Failure(val error: AuthError) : AuthResult<Nothing>()
}

sealed class AuthError(message: String? = null, cause: Throwable? = null) : Exception(message, cause) {
    object InvalidCredentials : AuthError("Invalid credentials provided")
    object UserAlreadyExists : AuthError("User already exists")
    object Network : AuthError("Network error, please try again")
    object InvalidOtp : AuthError("The OTP you entered is not valid")
    data class Unknown(val reason: String) : AuthError(reason)
}
