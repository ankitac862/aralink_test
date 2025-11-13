package com.aaralink.shared.auth

import com.aaralink.shared.models.StoredCredentials

/**
 * Stores authentication credentials in a platform-secure location.
 */
interface CredentialStore {
    suspend fun save(credentials: StoredCredentials)
    suspend fun read(): StoredCredentials?
    suspend fun clear()
}
