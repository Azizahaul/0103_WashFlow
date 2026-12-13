package com.example.washflow.ui.screens.pelanggan

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.washflow.data.model.OrderDto
import com.example.washflow.data.model.ReviewDto
import com.example.washflow.data.remote.RetrofitClient
import com.example.washflow.data.repository.OrderRepository
import com.example.washflow.data.repository.ReviewRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UlasanUiState(
    val reviews: List<ReviewDto> = emptyList(),
    val eligibleOrders: List<OrderDto> = emptyList(),
    val searchQuery: String = "",
    val selectedRatingFilter: Int? = null,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class UlasanViewModel(application: Application) : AndroidViewModel(application) {

    private val apiService = RetrofitClient.getApiService(application)
    private val reviewRepository = ReviewRepository(apiService)
    private val orderRepository = OrderRepository(apiService)

    private val _uiState = MutableStateFlow(UlasanUiState())
    val uiState: StateFlow<UlasanUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        refreshAll()
    }

    fun refreshAll() {
        loadReviews()
        loadEligibleCompletedOrders()
    }

    fun loadEligibleCompletedOrders() {
        viewModelScope.launch {
            orderRepository.getOrders(status = "Selesai")
                .onSuccess { finishedOrders ->
                    val alreadyReviewedOrderIds = _uiState.value.reviews.map { it.idPesanan }.toSet()
                    val eligible = finishedOrders.filter { order ->
                        order.ulasan == null && order.idPesanan !in alreadyReviewedOrderIds
                    }
                    _uiState.update { it.copy(eligibleOrders = eligible) }
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(350)
            loadReviews(query = query, rating = _uiState.value.selectedRatingFilter)
        }
    }

    fun onRatingFilterChange(rating: Int?) {
        _uiState.update { it.copy(selectedRatingFilter = rating) }
        loadReviews(query = _uiState.value.searchQuery, rating = rating)
    }

    fun loadReviews(
        query: String = _uiState.value.searchQuery,
        rating: Int? = _uiState.value.selectedRatingFilter
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            reviewRepository.getReviews(search = query, rating = rating)
                .onSuccess { list ->
                    val reviewedIds = list.map { it.idPesanan }.toSet()
                    _uiState.update { state ->
                        state.copy(
                            reviews = list,
                            eligibleOrders = state.eligibleOrders.filter { it.idPesanan !in reviewedIds },
                            isLoading = false
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Gagal memuat daftar ulasan."
                        )
                    }
                }
        }
    }

    fun createReview(
        idPesanan: Int,
        rating: Int,
        komentar: String,
        onSuccess: () -> Unit
    ) {
        if (rating !in 1..5 || komentar.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "Pilih rating (1–5 bintang) dan isi komentar ulasan.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            reviewRepository.createReview(idPesanan = idPesanan, rating = rating, komentar = komentar)
                .onSuccess {
                    _uiState.update {
                        it.copy(isSubmitting = false, successMessage = "Ulasan berhasil dikirim.")
                    }
                    onSuccess()
                    refreshAll()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isSubmitting = false, errorMessage = err.message)
                    }
                }
        }
    }

    fun updateReview(
        idUlasan: Int,
        rating: Int,
        komentar: String,
        onSuccess: () -> Unit
    ) {
        if (rating !in 1..5 || komentar.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "Pilih rating (1–5 bintang) dan isi komentar ulasan.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            reviewRepository.updateReview(id = idUlasan, rating = rating, komentar = komentar)
                .onSuccess {
                    _uiState.update {
                        it.copy(isSubmitting = false, successMessage = "Ulasan berhasil diperbarui.")
                    }
                    onSuccess()
                    loadReviews()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isSubmitting = false, errorMessage = err.message)
                    }
                }
        }
    }

    fun deleteReview(idUlasan: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            reviewRepository.deleteReview(idUlasan)
                .onSuccess { msg ->
                    _uiState.update { it.copy(isSubmitting = false, successMessage = msg) }
                    refreshAll()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isSubmitting = false, errorMessage = err.message)
                    }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}