package com.aaralink.shared.auth

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.aaralink.shared.models.StoredCredentials
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AndroidCredentialStore(context: Context) : CredentialStore {
    private val sharedPreferences = EncryptedSharedPreferences.create(
        context,
        "aaralink_credentials",
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    override suspend fun save(credentials: StoredCredentials) {
        withContext(Dispatchers.IO) {
            sharedPreferences.edit()
                .putString(KEY_EMAIL, credentials.email)
                .putString(KEY_PASSWORD, credentials.password)
                .putString(KEY_TOKEN, credentials.authToken)
                .apply()
        }
    }

    override suspend fun read(): StoredCredentials? = withContext(Dispatchers.IO) {
        val email = sharedPreferences.getString(KEY_EMAIL, null)
        val password = sharedPreferences.getString(KEY_PASSWORD, null)
        val token = sharedPreferences.getString(KEY_TOKEN, null)
        if (email != null && password != null) {
            StoredCredentials(email, password, token)
        } else {
            null
        }
    }

    override suspend fun clear() {
        withContext(Dispatchers.IO) { sharedPreferences.edit().clear().apply() }
    }

    private companion object {
        const val KEY_EMAIL = "email"
        const val KEY_PASSWORD = "password"
        const val KEY_TOKEN = "token"
    }
}
