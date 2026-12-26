package com.example.washflow.ui.screens.admin

import androidx.compose.ui.graphics.Color
import com.example.washflow.R
import kotlin.math.abs

val AdminHeaderCyan = Color(0xFF3FA3B4)
val AdminHeaderOverlayTop = Color(0xFF1F6E7D)
val AdminDeepTealText = Color(0xFF1A3C44)
val AdminScreenBg = Color(0xFFF6FAFB)

data class AdminServiceVisual(
    val borderColor: Color,
    val accent: Color,
    val imageRes: Int,
    val tag: String
)

fun getAdminServiceVisual(namaPaket: String): AdminServiceVisual {
    val lower = namaPaket.lowercase()
    return when {
        lower.contains("express") || lower.contains("kilat") || lower.contains("cepat") ->
            AdminServiceVisual(
                borderColor = Color(0xFFFFD6B0),
                accent = Color(0xFFD97706),
                imageRes = R.drawable.paket_express,
                tag = "Express"
            )

        lower.contains("bed") || lower.contains("selimut") || lower.contains("sprei") || lower.contains("karpet") ->
            AdminServiceVisual(
                borderColor = Color(0xFFD8CEFC),
                accent = Color(0xFF7C3AED),
                imageRes = R.drawable.paket_bedcover,
                tag = "Bed & Home"
            )

        lower.contains("dry") || lower.contains("jas") || lower.contains("gaun") || lower.contains("premium") ->
            AdminServiceVisual(
                borderColor = Color(0xFFB8ECD4),
                accent = Color(0xFF059669),
                imageRes = R.drawable.paket_dryclean,
                tag = "Dry Clean"
            )

        lower.contains("setrika") || lower.contains("kiloan") || lower.contains("reguler") ->
            AdminServiceVisual(
                borderColor = Color(0xFFB3E4EC),
                accent = Color(0xFF28899B),
                imageRes = R.drawable.paket_reguler,
                tag = "Reguler"
            )

        else -> {
            val fallbacks = listOf(
                AdminServiceVisual(Color(0xFFB3E4EC), Color(0xFF28899B), R.drawable.paket_reguler, "Layanan"),
                AdminServiceVisual(Color(0xFFFFD6B0), Color(0xFFD97706), R.drawable.paket_express, "Spesial"),
                AdminServiceVisual(Color(0xFFD8CEFC), Color(0xFF7C3AED), R.drawable.paket_bedcover, "Favorit"),
                AdminServiceVisual(Color(0xFFB8ECD4), Color(0xFF059669), R.drawable.paket_dryclean, "Premium")
            )
            fallbacks[abs(namaPaket.hashCode()) % fallbacks.size]
        }
    }
}