package com.example.washflow.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream

object ImageUploadConverter {

    private const val MAX_FILE_SIZE_BYTES = 50L * 1024L * 1024L // 50 MB sesuai SRS
    private const val MAX_IMAGE_DIMENSION = 2048

    fun prepareBuktiTransferPart(
        context: Context,
        imageUri: Uri,
        fieldName: String = "bukti_transfer",
        preferPng: Boolean = false
    ): Result<MultipartBody.Part> {
        val resolver = context.contentResolver
        val tempRawFile = File(context.cacheDir, "raw_bukti_${System.currentTimeMillis()}.tmp")

        return try {
            // 1. Cek ukuran awal bila tersedia dari metadata ContentResolver
            resolver.openAssetFileDescriptor(imageUri, "r")?.use { afd ->
                if (afd.length > MAX_FILE_SIZE_BYTES) {
                    return Result.failure(
                        Exception("Ukuran foto melebihi batas maksimal 50 MB.")
                    )
                }
            }

            // 2. Salin ke file cache sementara sambil memverifikasi batas 50 MB
            var totalBytes = 0L
            resolver.openInputStream(imageUri)?.use { input ->
                FileOutputStream(tempRawFile).use { output ->
                    val buffer = ByteArray(8192)
                    var bytesRead: Int
                    while (input.read(buffer).also { bytesRead = it } != -1) {
                        totalBytes += bytesRead
                        if (totalBytes > MAX_FILE_SIZE_BYTES) {
                            return Result.failure(
                                Exception("Ukuran foto melebihi batas maksimal 50 MB.")
                            )
                        }
                        output.write(buffer, 0, bytesRead)
                    }
                }
            } ?: return Result.failure(Exception("Gagal membaca berkas foto yang dipilih."))

            // 3. Cek dimensi gambar agar tidak OutOfMemory saat konversi
            val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(tempRawFile.absolutePath, boundsOptions)

            if (boundsOptions.outWidth <= 0 || boundsOptions.outHeight <= 0) {
                return Result.failure(
                    Exception("Berkas yang dipilih bukan gambar valid (gunakan foto/gambar).")
                )
            }

            var sampleSize = 1
            while (
                boundsOptions.outWidth / sampleSize > MAX_IMAGE_DIMENSION ||
                boundsOptions.outHeight / sampleSize > MAX_IMAGE_DIMENSION
            ) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bitmap = BitmapFactory.decodeFile(tempRawFile.absolutePath, decodeOptions)
                ?: return Result.failure(Exception("Gagal mengonversi gambar bukti transfer."))

            // 4. Konversi otomatis ke JPG atau PNG pada cacheDir
            val extension = if (preferPng) "png" else "jpg"
            val mimeType = if (preferPng) "image/png" else "image/jpeg"
            val compressFormat = if (preferPng) {
                Bitmap.CompressFormat.PNG
            } else {
                Bitmap.CompressFormat.JPEG
            }

            val convertedFile = File(
                context.cacheDir,
                "bukti_washflow_${System.currentTimeMillis()}.$extension"
            )

            FileOutputStream(convertedFile).use { out ->
                val quality = if (preferPng) 100 else 85
                bitmap.compress(compressFormat, quality, out)
            }
            bitmap.recycle()

            if (convertedFile.length() > MAX_FILE_SIZE_BYTES) {
                convertedFile.delete()
                return Result.failure(
                    Exception("Hasil konversi gambar masih melebihi batas 50 MB.")
                )
            }

            val requestBody = convertedFile.asRequestBody(mimeType.toMediaType())
            val multipart = MultipartBody.Part.createFormData(
                name = fieldName,
                filename = convertedFile.name,
                body = requestBody
            )

            Result.success(multipart)
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memproses foto bukti bayar: ${e.localizedMessage}"))
        } finally {
            if (tempRawFile.exists()) {
                tempRawFile.delete()
            }
        }
    }
}