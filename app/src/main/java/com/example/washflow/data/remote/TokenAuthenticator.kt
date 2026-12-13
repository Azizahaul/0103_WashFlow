package com.example.washflow.data.remote

import com.example.washflow.data.local.TokenManager
import com.example.washflow.data.model.RefreshTokenRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val baseUrl: String
) : Authenticator {

    private val refreshApi: ApiService by lazy {
        val plainClient = OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(plainClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath

        // Jangan jalankan auto-refresh pada endpoint auth agar tidak loop
        if (path.contains("auth/login") ||
            path.contains("auth/register") ||
            path.contains("auth/refresh")
        ) {
            return null
        }

        // Hentikan jika sudah dicoba ulang agar tidak infinite loop
        if (responseCount(response) >= 2) {
            tokenManager.clearSession()
            return null
        }

        synchronized(this) {
            val currentAccessToken = tokenManager.getAccessToken()
            val failedRequestToken = response.request.header("Authorization")
                ?.removePrefix("Bearer ")
                ?.trim()

            // Jika thread lain sudah berhasil memperbarui token, langsung pakai token baru
            if (!currentAccessToken.isNullOrBlank() && currentAccessToken != failedRequestToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentAccessToken")
                    .build()
            }

            val refreshToken = tokenManager.getRefreshToken()
            if (refreshToken.isNullOrBlank()) {
                tokenManager.clearSession()
                return null
            }

            val refreshResponse = try {
                runBlocking {
                    refreshApi.refreshToken(RefreshTokenRequest(refreshToken))
                }
            } catch (_: Exception) {
                null
            }

            val newAccessToken = refreshResponse?.body()?.data?.accessToken
            val newRefreshToken = refreshResponse?.body()?.data?.refreshToken

            return if (refreshResponse?.isSuccessful == true && !newAccessToken.isNullOrBlank()) {
                tokenManager.updateAccessToken(newAccessToken, newRefreshToken)
                response.request.newBuilder()
                    .header("Authorization", "Bearer $newAccessToken")
                    .build()
            } else {
                // Refresh token invalid / kedaluwarsa -> paksa kembali ke Login
                tokenManager.clearSession()
                null
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}