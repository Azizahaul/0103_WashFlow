package com.example.washflow.data.remote

import android.content.Context
import com.example.washflow.data.local.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // Jika pakai adb reverse tcp:3000 tcp:3000, ubah ke "http://127.0.0.1:3000"
    const val SERVER_HOST = "http://192.168.10.229:3000"
    private const val BASE_URL = "$SERVER_HOST/api/v1/"

    @Volatile
    private var apiService: ApiService? = null

    fun getApiService(context: Context): ApiService {
        return apiService ?: synchronized(this) {
            val tokenManager = TokenManager.getInstance(context.applicationContext)

            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }

            val okHttpClient = OkHttpClient.Builder()
                .addInterceptor(AuthInterceptor(tokenManager))
                .authenticator(TokenAuthenticator(tokenManager, BASE_URL))
                .addInterceptor(loggingInterceptor)
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build()

            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            retrofit.create(ApiService::class.java).also {
                apiService = it
            }
        }
    }

    fun buildFullImageUrl(relativePath: String?): String? {
        if (relativePath.isNullOrBlank()) return null
        return if (relativePath.startsWith("http")) relativePath
        else "$SERVER_HOST/${relativePath.trimStart('/')}"
    }
}