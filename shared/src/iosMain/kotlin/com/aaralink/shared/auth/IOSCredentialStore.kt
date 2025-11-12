package com.aaralink.shared.auth

import com.aaralink.shared.models.StoredCredentials
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.Foundation.NSUserDefaults

class IOSCredentialStore : CredentialStore {
    private val defaults = NSUserDefaults.standardUserDefaults()

    override suspend fun save(credentials: StoredCredentials) {
        withContext(Dispatchers.Default) {
            defaults.setObject(credentials.email, KEY_EMAIL)
            defaults.setObject(credentials.password, KEY_PASSWORD)
            credentials.authToken?.let { defaults.setObject(it, KEY_TOKEN) } ?: defaults.removeObjectForKey(KEY_TOKEN)
        }
    }

    override suspend fun read(): StoredCredentials? = withContext(Dispatchers.Default) {
        val email = defaults.stringForKey(KEY_EMAIL)
        val password = defaults.stringForKey(KEY_PASSWORD)
        val token = defaults.stringForKey(KEY_TOKEN)
        if (email != null && password != null) {
            StoredCredentials(email, password, token)
        } else {
            null
        }
    }

    override suspend fun clear() {
        withContext(Dispatchers.Default) {
            defaults.removeObjectForKey(KEY_EMAIL)
            defaults.removeObjectForKey(KEY_PASSWORD)
            defaults.removeObjectForKey(KEY_TOKEN)
        }
    }

    private companion object {
        const val KEY_EMAIL = "credential_email"
        const val KEY_PASSWORD = "credential_password"
        const val KEY_TOKEN = "credential_token"
    }
}
