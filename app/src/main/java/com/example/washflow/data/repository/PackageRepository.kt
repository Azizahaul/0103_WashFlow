package com.example.washflow.data.repository

import com.example.washflow.data.model.PackageDto
import com.example.washflow.data.model.PackageRequest
import com.example.washflow.data.remote.ApiService

class PackageRepository(private val apiService: ApiService) {

    suspend fun getPackages(
        search: String? = null,
        includeInactive: Boolean? = null
    ): Result<List<PackageDto>> {
        return try {
            val response = apiService.getPackages(
                search = search?.trim()?.takeIf { it.isNotEmpty() },
                includeInactive = includeInactive
            )
            if (response.isSuccessful) {
                Result.success(response.body()?.data.orEmpty())
            } else {
                Result.failure(
                    Exception(ApiErrorParser.extractErrorMessage(response, "Gagal memuat katalog paket."))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.networkError(e)))
        }
    }

    suspend fun createPackage(request: PackageRequest): Result<PackageDto> {
        return try {
            val response = apiService.createPackage(request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(
                    Exception(ApiErrorParser.extractErrorMessage(response, "Gagal menambah paket layanan."))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.networkError(e)))
        }
    }

    suspend fun updatePackage(id: Int, request: PackageRequest): Result<PackageDto> {
        return try {
            val response = apiService.updatePackage(id, request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(
                    Exception(ApiErrorParser.extractErrorMessage(response, "Gagal memperbarui paket layanan."))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.networkError(e)))
        }
    }

    suspend fun deletePackage(id: Int): Result<String> {
        return try {
            val response = apiService.deletePackage(id)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Paket layanan berhasil dinonaktifkan.")
            } else {
                Result.failure(
                    Exception(ApiErrorParser.extractErrorMessage(response, "Gagal menghapus paket layanan."))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.networkError(e)))
        }
    }
}