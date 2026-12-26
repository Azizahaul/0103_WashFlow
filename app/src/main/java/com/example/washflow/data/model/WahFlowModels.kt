package com.example.washflow.data.model


import com.google.gson.annotations.SerializedName

// Wrapper response standar API
data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String = "",
    val data: T? = null,
    val error: String? = null
)

// ==================== AUTH & USER ====================
data class RegisterRequest(
    val nama: String,
    val email: String,
    @SerializedName("no_hp") val noHp: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RefreshTokenRequest(
    @SerializedName("refresh_token") val refreshToken: String
)

data class LoginData(
    @SerializedName(value = "access_token", alternate = ["accessToken"])
    val accessToken: String = "",
    @SerializedName(value = "refresh_token", alternate = ["refreshToken"])
    val refreshToken: String = "",
    val user: UserDto? = null
)

data class UserDto(
    @SerializedName("id_user") val idUser: Int = 0,
    val nama: String = "",
    val email: String = "",
    @SerializedName("no_hp") val noHp: String? = null,
    val peran: String = "Pelanggan",
    @SerializedName("created_at") val createdAt: String? = null
)

data class UpdateProfileRequest(
    val nama: String,
    @SerializedName("no_hp") val noHp: String
)

// ==================== ALAMAT ====================
data class AddressDto(
    @SerializedName("id_alamat") val idAlamat: Int = 0,
    @SerializedName("id_pelanggan") val idPelanggan: Int = 0,
    @SerializedName("label_alamat") val labelAlamat: String = "",
    @SerializedName("alamat_lengkap") val alamatLengkap: String = "",
    val patokan: String? = null,
    @SerializedName("is_utama") val isUtama: Boolean = false
)

data class AddressRequest(
    @SerializedName("label_alamat") val labelAlamat: String,
    @SerializedName("alamat_lengkap") val alamatLengkap: String,
    val patokan: String? = null,
    @SerializedName("is_utama") val isUtama: Boolean = false
)

// ==================== PAKET LAYANAN ====================
data class PackageDto(
    @SerializedName("id_paket") val idPaket: Int = 0,
    @SerializedName("nama_paket") val namaPaket: String = "",
    val deskripsi: String? = null,
    val harga: Double = 0.0,
    val satuan: String = "kg",
    @SerializedName("estimasi_waktu") val estimasiWaktu: String = "",
    @SerializedName("is_active") val isActive: Boolean = true
)

data class PackageRequest(
    @SerializedName("nama_paket") val namaPaket: String,
    val deskripsi: String? = null,
    val harga: Double,
    val satuan: String,
    @SerializedName("estimasi_waktu") val estimasiWaktu: String
)

// ==================== PESANAN & STRUK ====================
data class OrderDto(
    @SerializedName("id_pesanan") val idPesanan: Int = 0,
    @SerializedName("kode_pesanan") val kodePesanan: String = "",
    @SerializedName("id_pelanggan") val idPelanggan: Int = 0,
    @SerializedName("id_paket") val idPaket: Int = 0,
    @SerializedName("id_alamat") val idAlamat: Int = 0,
    @SerializedName("berat_jumlah") val beratJumlah: Double = 0.0,
    @SerializedName("total_harga") val totalHarga: Double = 0.0,
    val catatan: String? = null,
    @SerializedName("bukti_transfer_url") val buktiTransferUrl: String? = null,
    @SerializedName("status_pengerjaan") val statusPengerjaan: String = "",
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null,
    val pelanggan: UserDto? = null,
    val paket: PackageDto? = null,
    val alamat: AddressDto? = null,
    val ulasan: ReviewDto? = null
)

data class UpdateOrderStatusRequest(
    @SerializedName("status_pengerjaan") val statusPengerjaan: String
)

data class UpdateOrderNoteRequest(
    val catatan: String?
)

data class ReceiptServiceDetail(
    @SerializedName("nama_paket") val namaPaket: String = "",
    @SerializedName("harga_satuan") val hargaSatuan: Double = 0.0,
    val satuan: String = "",
    @SerializedName("berat_jumlah") val beratJumlah: Double = 0.0,
    val subtotal: Double = 0.0,
    val catatan: String? = null
)

data class ReceiptDto(
    @SerializedName("no_struk") val noStruk: String = "",
    @SerializedName("kode_pesanan") val kodePesanan: String = "",
    @SerializedName("tanggal_pesan") val tanggalPesan: String? = null,
    @SerializedName("status_pengerjaan") val statusPengerjaan: String = "",
    val pelanggan: UserDto? = null,
    @SerializedName("alamat_jemput_antar") val alamatJemputAntar: AddressDto? = null,
    @SerializedName("rincian_layanan") val rincianLayanan: ReceiptServiceDetail? = null,
    @SerializedName("total_bayar") val totalBayar: Double = 0.0,
    @SerializedName("bukti_transfer_url") val buktiTransferUrl: String? = null
)

// ==================== ULASAN ====================
data class ReviewDto(
    @SerializedName("id_ulasan") val idUlasan: Int = 0,
    @SerializedName("id_pesanan") val idPesanan: Int = 0,
    @SerializedName("id_pelanggan") val idPelanggan: Int = 0,
    val rating: Int = 5,
    val komentar: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    val pelanggan: UserDto? = null,
    val pesanan: OrderDto? = null
)

data class ReviewRequest(
    @SerializedName("id_pesanan") val idPesanan: Int,
    val rating: Int,
    val komentar: String? = null
)

data class UpdateReviewRequest(
    val rating: Int,
    val komentar: String? = null
)