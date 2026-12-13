package com.example.washflow.data.repository

import com.example.washflow.data.model.ReviewDto
import com.example.washflow.data.model.ReviewRequest
import com.example.washflow.data.model.UpdateReviewRequest
import com.example.washflow.data.remote.ApiService

class ReviewRepository(private val apiService: ApiService) {

    suspend fun getReviews(
        search: String? = null,
        rating: Int? = null
    ): Result<List<ReviewDto>> {
        return try {
            val response = apiService.getReviews(
                search = search?.trim()?.takeIf { it.isNotEmpty() },
                rating = rating?.takeIf { it in 1..5 }
            )
            if (response.isSuccessful) {
                Result.success(response.body()?.data.orEmpty())
            } else {
                Result.failure(
                    Exception(ApiErrorParser.extractErrorMessage(response, "Gagal memuat ulasan."))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.networkError(e)))
        }
    }

    suspend fun createReview(idPesanan: Int, rating: Int, komentar: String): Result<ReviewDto> {
        return try {
            val response = apiService.createReview(
                ReviewRequest(idPesanan = idPesanan, rating = rating, komentar = komentar.trim())
            )
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(
                    Exception(ApiErrorParser.extractErrorMessage(response, "Gagal mengirim ulasan."))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.networkError(e)))
        }
    }

    suspend fun updateReview(id: Int, rating: Int, komentar: String): Result<ReviewDto> {
        return try {
            val response = apiService.updateReview(
                id = id,
                request = UpdateReviewRequest(rating = rating, komentar = komentar.trim())
            )
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(
                    Exception(ApiErrorParser.extractErrorMessage(response, "Gagal memperbarui ulasan."))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.networkError(e)))
        }
    }

    suspend fun deleteReview(id: Int): Result<String> {
        return try {
            val response = apiService.deleteReview(id)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Ulasan berhasil dihapus.")
            } else {
                Result.failure(
                    Exception(ApiErrorParser.extractErrorMessage(response, "Gagal menghapus ulasan."))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.networkError(e)))
        }
    }
}