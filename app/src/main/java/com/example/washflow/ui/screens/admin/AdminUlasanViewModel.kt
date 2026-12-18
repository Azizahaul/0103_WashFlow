package com.example.washflow.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.washflow.data.model.ReviewDto
import com.example.washflow.data.repository.ReviewRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminUlasanUiState(
    val reviews: List<ReviewDto> = emptyList(),
    val searchQuery: String = "",
    val selectedRating: Int? = null,
    val averageRating: Double = 0.0,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AdminUlasanViewModel(
    private val repository: ReviewRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUlasanUiState())
    val uiState: StateFlow<AdminUlasanUiState> = _uiState.asStateFlow()

    init {
        loadReviews()
    }

    fun loadReviews(
        search: String = _uiState.value.searchQuery,
        rating: Int? = _uiState.value.selectedRating
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getReviews(
                search = search.trim().takeIf { it.isNotEmpty() },
                rating = rating
            ).onSuccess { list ->
                val avg = if (list.isNotEmpty()) list.map { it.rating }.average() else 0.0
                _uiState.update {
                    it.copy(
                        reviews = list,
                        averageRating = avg,
                        isLoading = false
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal memuat ulasan."
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadReviews(search = query)
    }

    fun onRatingFilterChange(rating: Int?) {
        _uiState.update { it.copy(selectedRating = rating) }
        loadReviews(rating = rating)
    }

    fun deleteReview(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            repository.deleteReview(id)
                .onSuccess { msg ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = msg
                        )
                    }
                    loadReviews()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Gagal menghapus ulasan."
                        )
                    }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}

class AdminUlasanViewModelFactory(
    private val repository: ReviewRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AdminUlasanViewModel::class.java)) {
            return AdminUlasanViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}