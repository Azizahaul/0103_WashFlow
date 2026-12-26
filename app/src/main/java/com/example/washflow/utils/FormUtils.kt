package com.example.washflow.utils

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

object FormatUtils {

    val ORDER_STATUSES = listOf(
        "Menunggu Konfirmasi",
        "Dicuci",
        "Dikeringkan",
        "Disetrika",
        "Siap Diambil",
        "Selesai",
        "Dibatalkan"
    )

    fun formatRupiah(amount: Double): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply {
            maximumFractionDigits = 0
        }
        return formatter.format(amount).replace("Rp", "Rp ")
    }

    fun formatBerat(berat: Double, satuan: String?): String {
        val cleanNumber = if (berat % 1.0 == 0.0) {
            berat.toInt().toString()
        } else {
            String.format(Locale("in", "ID"), "%.2f", berat)
        }
        return if (satuan.isNullOrBlank()) cleanNumber else "$cleanNumber $satuan"
    }

    fun formatTanggal(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "-"
        val inputPatterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd HH:mm:ss"
        )
        val outputFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))

        for (pattern in inputPatterns) {
            try {
                val parser = SimpleDateFormat(pattern, Locale.US).apply {
                    if (pattern.endsWith("'Z'")) {
                        timeZone = TimeZone.getTimeZone("UTC")
                    }
                }
                val parsed = parser.parse(isoDate)
                if (parsed != null) return outputFormat.format(parsed)
            } catch (_: Exception) {
                // Lanjut ke pola berikutnya
            }
        }
        return isoDate.take(16).replace("T", " ")
    }
}