package com.example.washflow.data.local


import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "washflow_session")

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

class TokenManager(private val context: Context) {

    companion object {
        private val ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val USER_ID = intPreferencesKey("user_id")
        private val USER_NAMA = stringPreferencesKey("user_nama")
        private val USER_EMAIL = stringPreferencesKey("user_email")
        private val USER_PERAN = stringPreferencesKey("user_peran")
    }

    val sessionFlow: Flow<UserSession> = context.dataStore.data.map { prefs ->
        UserSession(
            accessToken = prefs[ACCESS_TOKEN] ?: "",
            refreshToken = prefs[REFRESH_TOKEN] ?: "",
            userId = prefs[USER_ID] ?: 0,
            nama = prefs[USER_NAMA] ?: "",
            email = prefs[USER_EMAIL] ?: "",
            peran = prefs[USER_PERAN] ?: ""
        )
    }

    suspend fun getAccessToken(): String? {
        return context.dataStore.data.first()[ACCESS_TOKEN]
    }

    suspend fun getRefreshToken(): String? {
        return context.dataStore.data.first()[REFRESH_TOKEN]
    }

    suspend fun saveSession(
        accessToken: String,
        refreshToken: String,
        userId: Int,
        nama: String,
        email: String,
        peran: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[ACCESS_TOKEN] = accessToken
            prefs[REFRESH_TOKEN] = refreshToken
            prefs[USER_ID] = userId
            prefs[USER_NAMA] = nama
            prefs[USER_EMAIL] = email
            prefs[USER_PERAN] = peran
        }
    }

    suspend fun updateAccessToken(accessToken: String, refreshToken: String? = null) {
        context.dataStore.edit { prefs ->
            prefs[ACCESS_TOKEN] = accessToken
            if (!refreshToken.isNullOrBlank()) {
                prefs[REFRESH_TOKEN] = refreshToken
            }
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }
}