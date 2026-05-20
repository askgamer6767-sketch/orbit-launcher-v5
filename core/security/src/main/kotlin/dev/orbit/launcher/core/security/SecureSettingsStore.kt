package dev.orbit.launcher.core.security

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class SecureSettingsStore @Inject constructor(
    @ApplicationContext
    private val context: Context,
) {
    private val preferences by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        EncryptedSharedPreferences.create(
            context,
            "orbit_secure_preferences",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    fun putSecret(key: String, value: String) {
        preferences.edit().putString(key, value).apply()
    }

    fun getSecret(key: String): String? = preferences.getString(key, null)

    fun clearSecret(key: String) {
        preferences.edit().remove(key).apply()
    }
}
