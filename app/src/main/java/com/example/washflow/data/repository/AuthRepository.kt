package com.example.washflow.data.repository

import com.example.washflow.data.local.TokenManager
import com.example.washflow.data.local.UserSession
import com.example.washflow.data.model.ApiResponse
import com.example.washflow.data.model.LoginRequest
import com.example.washflow.data.model.RefreshTokenRequest
import com.example.washflow.data.model.RegisterRequest
import com.example.washflow.data.model.UserDto
import com.example.washflow.data.remote.ApiService
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    val sessionFlow: Flow<UserSession> = tokenManager.sessionFlow

    suspend fun login(email: String, password: String): Result<UserDto> {
        return try {
            val response = apiService.login(LoginRequest(email.trim(), password))
            if (response.isSuccessful) {
                val body = response.body()
                val data = body?.data
                val user = data?.user
                if (body?.success == true && user != null && data.accessToken.isNotBlank()) {
                    tokenManager.saveSession(
                        accessToken = data.accessToken,
                        refreshToken = data.refreshToken,
                        userId = user.idUser,
                        nama = user.nama,
                        email = user.email,
                        peran = user.peran
                    )
                    Result.success(user)
                } else {
                    Result.failure(Exception(body?.message ?: "Login gagal"))
                }
            } else {
                Result.failure(
                    Exception(parseErrorMessage(response.errorBody()?.string(), "Email atau password salah"))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun register(
        nama: String,
        email: String,
        noHp: String,
        password: String
    ): Result<String> {
        return try {
            val response = apiService.register(
                RegisterRequest(
                    nama = nama.trim(),
                    email = email.trim(),
                    noHp = noHp.trim(),
                    password = password
                )
            )
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.success == true) {
                    Result.success(body.message.ifBlank { "Registrasi berhasil, silakan login" })
                } else {
                    Result.failure(Exception(body?.message ?: "Registrasi gagal"))
                }
            } else {
                Result.failure(
                    Exception(parseErrorMessage(response.errorBody()?.string(), "Registrasi gagal"))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun logout() {
        try {
            val refreshToken = tokenManager.getRefreshToken()
            if (!refreshToken.isNullOrBlank()) {
                apiService.logout(RefreshTokenRequest(refreshToken))
            }
        } catch (_: Exception) {
            // Tetap hapus sesi lokal meski server sedang offline
        } finally {
            tokenManager.clearSession()
        }
    }

    private fun parseErrorMessage(errorBody: String?, fallback: String): String {
        if (errorBody.isNullOrBlank()) return fallback
        return try {
            val parsed = Gson().fromJson(errorBody, ApiResponse::class.java)
            parsed?.message?.takeIf { it.isNotBlank() } ?: fallback
        } catch (_: Exception) {
            fallback
        }
    }
}