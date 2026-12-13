package com.example.washflow.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserSession(
    val accessToken: String = "",
    val refreshToken: String = "",
    val userId: Int = 0,
    val nama: String = "",
    val email: String = "",
    val peran: String = ""
) {
    val isLoggedIn: Boolean get() = accessToken.isNotBlank() && peran.isNotBlank()
}

class TokenManager private constructor(context: Context) {

    companion object {
        private const val PREFS_NAME = "washflow_secure_session"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAMA = "user_nama"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_PERAN = "user_peran"

        @Volatile
        private var INSTANCE: TokenManager? = null

        fun getInstance(context: Context): TokenManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: TokenManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    private val prefs: SharedPreferences by lazy {
        val masterKey = MasterKey.Builder(context.applicationContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        EncryptedSharedPreferences.create(
            context.applicationContext,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    private val _sessionFlow = MutableStateFlow(readSessionFromPrefs())
    val sessionFlow: Flow<UserSession> = _sessionFlow.asStateFlow()

    private fun readSessionFromPrefs(): UserSession {
        return UserSession(
            accessToken = prefs.getString(KEY_ACCESS_TOKEN, "") ?: "",
            refreshToken = prefs.getString(KEY_REFRESH_TOKEN, "") ?: "",
            userId = prefs.getInt(KEY_USER_ID, 0),
            nama = prefs.getString(KEY_USER_NAMA, "") ?: "",
            email = prefs.getString(KEY_USER_EMAIL, "") ?: "",
            peran = prefs.getString(KEY_USER_PERAN, "") ?: ""
        )
    }

    fun getAccessToken(): String? {
        return prefs.getString(KEY_ACCESS_TOKEN, null)?.takeIf { it.isNotBlank() }
    }

    fun getRefreshToken(): String? {
        return prefs.getString(KEY_REFRESH_TOKEN, null)?.takeIf { it.isNotBlank() }
    }

    fun saveSession(
        accessToken: String,
        refreshToken: String,
        userId: Int,
        nama: String,
        email: String,
        peran: String
    ) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putInt(KEY_USER_ID, userId)
            .putString(KEY_USER_NAMA, nama)
            .putString(KEY_USER_EMAIL, email)
            .putString(KEY_USER_PERAN, peran)
            .apply()

        _sessionFlow.value = readSessionFromPrefs()
    }

    fun updateAccessToken(accessToken: String, refreshToken: String? = null) {
        prefs.edit().apply {
            putString(KEY_ACCESS_TOKEN, accessToken)
            if (!refreshToken.isNullOrBlank()) {
                putString(KEY_REFRESH_TOKEN, refreshToken)
            }
            apply()
        }
        _sessionFlow.value = readSessionFromPrefs()
    }

    fun updateUserInfo(nama: String) {
        prefs.edit()
            .putString(KEY_USER_NAMA, nama)
            .apply()
        _sessionFlow.value = readSessionFromPrefs()
    }

    fun clearSession() {
        prefs.edit().clear().apply()
        _sessionFlow.value = UserSession()
    }
}