package com.example.washflow.ui.screens.pelanggan

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.washflow.data.model.PackageDto
import com.example.washflow.data.remote.RetrofitClient
import com.example.washflow.data.repository.PackageRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KatalogUiState(
    val packages: List<PackageDto> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class KatalogViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PackageRepository(RetrofitClient.getApiService(application))

    private val _uiState = MutableStateFlow(KatalogUiState())
    val uiState: StateFlow<KatalogUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadPackages()
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(350)
            loadPackages(query)
        }
    }

    fun loadPackages(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getPackages(search = query)
                .onSuccess { list ->
                    _uiState.update { it.copy(packages = list, isLoading = false) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Gagal memuat katalog paket."
                        )
                    }
                }
        }
    }
}