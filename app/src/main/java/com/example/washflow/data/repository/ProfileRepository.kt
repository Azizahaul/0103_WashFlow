package com.example.washflow.data.repository

import com.example.washflow.data.local.TokenManager
import com.example.washflow.data.model.UpdateProfileRequest
import com.example.washflow.data.model.UserDto
import com.example.washflow.data.remote.ApiService

class ProfileRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {

    suspend fun getMyProfile(): Result<UserDto> {
        return try {
            val response = apiService.getMyProfile()
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(
                    Exception(ApiErrorParser.extractErrorMessage(response, "Gagal memuat profil."))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.networkError(e)))
        }
    }

    suspend fun updateMyProfile(nama: String, noHp: String): Result<UserDto> {
        return try {
            val response = apiService.updateMyProfile(
                UpdateProfileRequest(nama = nama.trim(), noHp = noHp.trim())
            )
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                tokenManager.updateUserInfo(data.nama)
                Result.success(data)
            } else {
                Result.failure(
                    Exception(ApiErrorParser.extractErrorMessage(response, "Gagal memperbarui profil."))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.networkError(e)))
        }
    }

    // Strict Read-Only untuk Admin (FR-PLG-01..04): hanya GET, tanpa fungsi ubah/hapus
    suspend fun getCustomersReadOnly(search: String? = null): Result<List<UserDto>> {
        return try {
            val response = apiService.getCustomers(
                search = search?.trim()?.takeIf { it.isNotEmpty() }
            )
            if (response.isSuccessful) {
                Result.success(response.body()?.data.orEmpty())
            } else {
                Result.failure(
                    Exception(ApiErrorParser.extractErrorMessage(response, "Gagal memuat data pelanggan."))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.networkError(e)))
        }
    }

    suspend fun getCustomerDetailReadOnly(id: Int): Result<UserDto> {
        return try {
            val response = apiService.getCustomerDetail(id)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(
                    Exception(ApiErrorParser.extractErrorMessage(response, "Gagal memuat detail pelanggan."))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.networkError(e)))
        }
    }
}