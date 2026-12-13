package com.example.washflow.data.remote

import com.example.washflow.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ==================== AUTH ====================
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<UserDto>>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<LoginData>>

    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): Response<ApiResponse<LoginData>>

    @POST("auth/logout")
    suspend fun logout(@Body request: RefreshTokenRequest): Response<ApiResponse<Any>>

    // ==================== USERS ====================
    @GET("users/me")
    suspend fun getMyProfile(): Response<ApiResponse<UserDto>>

    @PUT("users/me")
    suspend fun updateMyProfile(@Body request: UpdateProfileRequest): Response<ApiResponse<UserDto>>

    @GET("users/customers")
    suspend fun getCustomers(@Query("search") search: String? = null): Response<ApiResponse<List<UserDto>>>

    @GET("users/customers/{id}")
    suspend fun getCustomerDetail(@Path("id") id: Int): Response<ApiResponse<UserDto>>

    // ==================== ADDRESSES ====================
    @GET("addresses")
    suspend fun getAddresses(
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<AddressDto>>>

    @POST("addresses")
    suspend fun createAddress(@Body request: AddressRequest): Response<ApiResponse<AddressDto>>

    @PUT("addresses/{id}")
    suspend fun updateAddress(
        @Path("id") id: Int,
        @Body request: AddressRequest
    ): Response<ApiResponse<AddressDto>>

    @PATCH("addresses/{id}/main")
    suspend fun setMainAddress(@Path("id") id: Int): Response<ApiResponse<AddressDto>>

    @DELETE("addresses/{id}")
    suspend fun deleteAddress(@Path("id") id: Int): Response<ApiResponse<Any>>

    // ==================== PACKAGES ====================
    @GET("packages")
    suspend fun getPackages(
        @Query("search") search: String? = null,
        @Query("include_inactive") includeInactive: Boolean? = null
    ): Response<ApiResponse<List<PackageDto>>>

    @GET("packages/{id}")
    suspend fun getPackageDetail(@Path("id") id: Int): Response<ApiResponse<PackageDto>>

    @POST("packages")
    suspend fun createPackage(@Body request: PackageRequest): Response<ApiResponse<PackageDto>>

    @PUT("packages/{id}")
    suspend fun updatePackage(
        @Path("id") id: Int,
        @Body request: PackageRequest
    ): Response<ApiResponse<PackageDto>>

    @PATCH("packages/{id}/deactivate")
    suspend fun deactivatePackage(@Path("id") id: Int): Response<ApiResponse<PackageDto>>

    @DELETE("packages/{id}")
    suspend fun deletePackage(@Path("id") id: Int): Response<ApiResponse<Any>>

    // ==================== ORDERS & RECEIPT ====================
    @Multipart
    @POST("orders")
    suspend fun createOrder(
        @Part("id_paket") idPaket: RequestBody,
        @Part("id_alamat") idAlamat: RequestBody,
        @Part("berat_jumlah") beratJumlah: RequestBody,
        @Part("catatan") catatan: RequestBody?,
        @Part buktiTransfer: MultipartBody.Part
    ): Response<ApiResponse<OrderDto>>

    @GET("orders")
    suspend fun getOrders(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<OrderDto>>>

    @GET("orders/{id}/receipt")
    suspend fun getOrderReceipt(@Path("id") id: Int): Response<ApiResponse<ReceiptDto>>

    @PATCH("orders/{id}")
    suspend fun updateOrderNote(
        @Path("id") id: Int,
        @Body request: UpdateOrderNoteRequest
    ): Response<ApiResponse<OrderDto>>
    @PATCH("orders/{id}/status")
    suspend fun updateOrderStatus(
        @Path("id") id: Int,
        @Body request: UpdateOrderStatusRequest
    ): Response<ApiResponse<OrderDto>>

    @DELETE("orders/{id}")
    suspend fun deleteOrder(@Path("id") id: Int): Response<ApiResponse<Any>>

    // ==================== REVIEWS ====================
    @GET("reviews")
    suspend fun getReviews(
        @Query("search") search: String? = null,
        @Query("rating") rating: Int? = null
    ): Response<ApiResponse<List<ReviewDto>>>

    @POST("reviews")
    suspend fun createReview(@Body request: ReviewRequest): Response<ApiResponse<ReviewDto>>

    @PUT("reviews/{id}")
    suspend fun updateReview(
        @Path("id") id: Int,
        @Body request: UpdateReviewRequest
    ): Response<ApiResponse<ReviewDto>>

    @DELETE("reviews/{id}")
    suspend fun deleteReview(@Path("id") id: Int): Response<ApiResponse<Any>>
}