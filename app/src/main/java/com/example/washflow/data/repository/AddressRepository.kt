package com.example.washflow.data.repository

import com.example.washflow.data.model.AddressDto
import com.example.washflow.data.model.AddressRequest
import com.example.washflow.data.remote.ApiService

class AddressRepository(private val apiService: ApiService) {

    suspend fun getAddresses(search: String? = null): Result<List<AddressDto>> {
        return try {
            val response = apiService.getAddresses(
                search = search?.trim()?.takeIf { it.isNotEmpty() }
            )
            if (response.isSuccessful) {
                Result.success(response.body()?.data.orEmpty())
            } else {
                Result.failure(
                    Exception(ApiErrorParser.extractErrorMessage(response, "Gagal memuat daftar alamat."))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.networkError(e)))
        }
    }

    suspend fun createAddress(request: AddressRequest): Result<AddressDto> {
        return try {
            val response = apiService.createAddress(request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(
                    Exception(ApiErrorParser.extractErrorMessage(response, "Gagal menambahkan alamat."))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.networkError(e)))
        }
    }

    suspend fun updateAddress(id: Int, request: AddressRequest): Result<AddressDto> {
        return try {
            val response = apiService.updateAddress(id, request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(
                    Exception(ApiErrorParser.extractErrorMessage(response, "Gagal memperbarui alamat."))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.networkError(e)))
        }
    }

    suspend fun setMainAddress(id: Int): Result<AddressDto> {
        return try {
            val response = apiService.setMainAddress(id)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(
                    Exception(ApiErrorParser.extractErrorMessage(response, "Gagal menetapkan alamat utama."))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.networkError(e)))
        }
    }

    suspend fun deleteAddress(id: Int): Result<String> {
        return try {
            val response = apiService.deleteAddress(id)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Alamat berhasil dihapus.")
            } else {
                Result.failure(
                    Exception(ApiErrorParser.extractErrorMessage(response, "Gagal menghapus alamat."))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.networkError(e)))
        }
    }
}