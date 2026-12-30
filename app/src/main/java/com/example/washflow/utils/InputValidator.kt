package com.example.washflow.utils

object InputValidator {
    // Hanya izinkan huruf, angka, spasi/enter, dan tanda baca wajar
    private val ALLOWED_CHARS = Regex("^[a-zA-Z0-9\\s.,\\-/():'!?]+$")
    // Cegah spam huruf sama 5x berturut-turut (misal "aaaaa" atau "AaAaA")
    private val SPAM_LETTERS = Regex("([a-zA-Z])\\1{4,}", RegexOption.IGNORE_CASE)

    private fun validateText(
        input: String,
        fieldName: String,
        isRequired: Boolean,
        minLength: Int,
        maxLength: Int
    ): String? {
        val text = input.trim()

        if (text.isEmpty()) {
            return if (isRequired) "$fieldName wajib diisi" else null
        }
        if (text.length < minLength) {
            return "$fieldName minimal $minLength karakter"
        }
        if (text.length > maxLength) {
            return "$fieldName maksimal $maxLength karakter"
        }
        if (!ALLOWED_CHARS.matches(text)) {
            return "$fieldName mengandung simbol yang tidak diizinkan"
        }
        if (text.count { it.isLetter() } < 3) {
            return "$fieldName harus berisi teks yang jelas (bukan hanya angka/simbol)"
        }
        if (SPAM_LETTERS.containsMatchIn(text)) {
            return "$fieldName tidak valid (terlalu banyak huruf berulang)"
        }
        return null
    }

    // 1. Catatan Pesanan (opsional, maks 200 karakter)
    fun validateCatatan(input: String) =
        validateText(input, "Catatan", isRequired = false, minLength = 3, maxLength = 200)

    // 2. Alamat Lengkap (wajib, maks 250 karakter)
    fun validateAlamatLengkap(input: String) =
        validateText(input, "Alamat lengkap", isRequired = true, minLength = 10, maxLength = 250)

    // 3. Patokan Lokasi (opsional, maks 150 karakter sesuai kolom VARCHAR(150))
    fun validatePatokan(input: String) =
        validateText(input, "Patokan", isRequired = false, minLength = 3, maxLength = 150)

    // 4. Deskripsi Paket (opsional, maks 300 karakter)
    fun validateDeskripsiPaket(input: String) =
        validateText(input, "Deskripsi paket", isRequired = false, minLength = 5, maxLength = 300)

    // 5. Komentar Ulasan (wajib, maks 300 karakter)
    fun validateKomentarUlasan(input: String) =
        validateText(input, "Komentar ulasan", isRequired = true, minLength = 5, maxLength = 300)
}