package com.aaralink.shared.auth

import com.aaralink.shared.models.LoginCredentials
import com.aaralink.shared.models.RegistrationRequest
import com.aaralink.shared.models.UserProfile
import com.aaralink.shared.models.UserRole
import com.aaralink.shared.models.UserSession
import com.aaralink.shared.auth.SocialProvider
import kotlinx.coroutines.delay
import kotlinx.datetime.Clock
import kotlin.random.Random
import kotlin.time.Duration.Companion.seconds

class MockAuthRepository : AuthRepository {
    private val users = mutableMapOf<String, UserSession>()
    private val otpCodes = mutableMapOf<String, String>()

    override suspend fun register(request: RegistrationRequest): AuthResult<UserSession> {
        delay(NETWORK_DELAY)

        if (users.containsKey(request.email)) {
            return AuthResult.Failure(AuthError.UserAlreadyExists)
        }

        val session = createSession(
            profile = UserProfile(
                id = Random.nextInt(1000, 9999).toString(),
                fullName = request.fullName,
                email = request.email,
                phoneNumber = request.phone,
                role = request.role
            )
        )
        users[request.email] = session
        otpCodes[request.email] = generateOtp()
        return AuthResult.Success(session)
    }

    override suspend fun login(credentials: LoginCredentials): AuthResult<UserSession> {
        delay(NETWORK_DELAY)
        val stored = users[credentials.email]
        return if (stored != null) {
            AuthResult.Success(stored)
        } else {
            AuthResult.Failure(AuthError.InvalidCredentials)
        }
    }

    override suspend fun verifyOtp(email: String, otp: String): AuthResult<UserSession> {
        delay(NETWORK_DELAY)
        val expected = otpCodes[email] ?: generateOtp().also { otpCodes[email] = it }
        return if (expected == otp) {
            val session = users[email]
            if (session != null) {
                AuthResult.Success(session)
            } else {
                val fallback = createSession(
                    profile = UserProfile(
                        id = Random.nextInt(1000, 9999).toString(),
                        fullName = email.substringBefore('@').replaceFirstChar { it.uppercaseChar() },
                        email = email,
                        phoneNumber = null,
                        role = UserRole.PROPERTY_MANAGER
                    )
                )
                users[email] = fallback
                AuthResult.Success(fallback)
            }
        } else {
            AuthResult.Failure(AuthError.InvalidOtp)
        }
    }

    override suspend fun socialLogin(provider: SocialProvider, role: UserRole?): AuthResult<UserSession> {
        delay(NETWORK_DELAY)

        val email = when (provider) {
            SocialProvider.GOOGLE -> "google.user@aaralink.test"
            SocialProvider.APPLE -> "apple.user@aaralink.test"
        }

        users[email]?.let { return AuthResult.Success(it) }

        val session = createSession(
            profile = UserProfile(
                id = Random.nextInt(1000, 9999).toString(),
                fullName = when (provider) {
                    SocialProvider.GOOGLE -> "Google User"
                    SocialProvider.APPLE -> "Apple User"
                },
                email = email,
                phoneNumber = null,
                role = role ?: UserRole.TENANT
            )
        )

        users[email] = session
        otpCodes[email] = generateOtp()
        return AuthResult.Success(session)
    }

    private fun createSession(profile: UserProfile): UserSession {
        val now = Clock.System.now()
        return UserSession(
            profile = profile,
            authToken = Random.nextBytes(16).joinToString(separator = "") { byte ->
                byte.toInt().and(0xFF).toString(16)
            },
            refreshToken = Random.nextBytes(16).joinToString(separator = "") { byte ->
                byte.toInt().and(0xFF).toString(16)
            },
            expiresAt = now.plus(EXPIRATION_WINDOW.seconds)
        )
    }

    private fun generateOtp(): String = (100000..999999).random().toString()

    companion object {
        private const val NETWORK_DELAY = 350L
        private const val EXPIRATION_WINDOW = 60L * 60L * 24L
    }
}
