package com.example.washflow.data.repository

import android.content.Context
import android.net.Uri
import com.example.washflow.data.model.OrderDto
import com.example.washflow.data.model.ReceiptDto
import com.example.washflow.data.model.UpdateOrderNoteRequest
import com.example.washflow.data.model.UpdateOrderStatusRequest
import com.example.washflow.data.remote.ApiService
import com.example.washflow.utils.ImageUploadConverter
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

class OrderRepository(private val apiService: ApiService) {

    suspend fun getOrders(
        search: String? = null,
        status: String? = null
    ): Result<List<OrderDto>> {
        return try {
            val response = apiService.getOrders(
                search = search?.trim()?.takeIf { it.isNotEmpty() },
                status = status?.takeIf { it.isNotBlank() && it != "Semua" }
            )
            if (response.isSuccessful) {
                Result.success(response.body()?.data.orEmpty())
            } else {
                Result.failure(
                    Exception(ApiErrorParser.extractErrorMessage(response, "Gagal memuat daftar pesanan."))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.networkError(e)))
        }
    }

    suspend fun createOrder(
        context: Context,
        idPaket: Int,
        idAlamat: Int,
        beratJumlah: Double,
        catatan: String?,
        buktiTransferUri: Uri,
        preferPng: Boolean = false
    ): Result<OrderDto> {
        return try {
            val buktiPartResult = ImageUploadConverter.prepareBuktiTransferPart(
                context = context,
                imageUri = buktiTransferUri,
                fieldName = "bukti_transfer",
                preferPng = preferPng
            )
            val buktiPart = buktiPartResult.getOrElse { return Result.failure(it) }

            val textMediaType = "text/plain".toMediaType()
            val response = apiService.createOrder(
                idPaket = idPaket.toString().toRequestBody(textMediaType),
                idAlamat = idAlamat.toString().toRequestBody(textMediaType),
                beratJumlah = beratJumlah.toString().toRequestBody(textMediaType),
                catatan = catatan?.trim()?.takeIf { it.isNotEmpty() }?.toRequestBody(textMediaType),
                buktiTransfer = buktiPart
            )

            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(
                    Exception(ApiErrorParser.extractErrorMessage(response, "Gagal membuat pesanan."))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.networkError(e)))
        }
    }

    suspend fun getOrderReceipt(id: Int): Result<ReceiptDto> {
        return try {
            val response = apiService.getOrderReceipt(id)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(
                    Exception(ApiErrorParser.extractErrorMessage(response, "Gagal memuat struk online."))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.networkError(e)))
        }
    }

    suspend fun updateOrderNote(id: Int, catatan: String?): Result<OrderDto> {
        return try {
            val response = apiService.updateOrderNote(id, UpdateOrderNoteRequest(catatan))
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(
                    Exception(ApiErrorParser.extractErrorMessage(response, "Gagal memperbarui catatan pesanan."))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.networkError(e)))
        }
    }

    suspend fun updateOrderStatus(id: Int, statusPengerjaan: String): Result<OrderDto> {
        return try {
            val response = apiService.updateOrderStatus(
                id = id,
                request = UpdateOrderStatusRequest(statusPengerjaan)
            )
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(
                    Exception(ApiErrorParser.extractErrorMessage(response, "Gagal memperbarui status pesanan."))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.networkError(e)))
        }
    }

    suspend fun deleteOrder(id: Int): Result<String> {
        return try {
            val response = apiService.deleteOrder(id)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Pesanan berhasil dihapus.")
            } else {
                Result.failure(
                    Exception(ApiErrorParser.extractErrorMessage(response, "Gagal menghapus pesanan."))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.networkError(e)))
        }
    }
}