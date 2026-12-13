package com.example.washflow.data.repository

import org.json.JSONObject
import retrofit2.Response

object ApiErrorParser {

    fun extractErrorMessage(response: Response<*>, fallback: String): String {
        return try {
            val rawError = response.errorBody()?.string()
            if (!rawError.isNullOrBlank()) {
                val json = JSONObject(rawError)
                json.optString("message").takeIf { it.isNotBlank() } ?: fallback
            } else {
                fallback
            }
        } catch (_: Exception) {
            fallback
        }
    }

    fun networkError(e: Exception): String {
        return "Gagal terhubung ke server: ${e.localizedMessage ?: "Periksa koneksi internet Anda."}"
    }
}