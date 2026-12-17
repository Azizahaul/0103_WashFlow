package com.example.washflow.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.washflow.data.model.PackageDto
import com.example.washflow.data.model.PackageRequest
import com.example.washflow.data.repository.PackageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminPaketUiState(
    val packages: List<PackageDto> = emptyList(),
    val searchQuery: String = "",
    val showInactive: Boolean = true,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AdminPaketViewModel(
    private val repository: PackageRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminPaketUiState())
    val uiState: StateFlow<AdminPaketUiState> = _uiState.asStateFlow()

    init {
        loadPackages()
    }

    fun loadPackages(
        search: String = _uiState.value.searchQuery,
        includeInactive: Boolean = _uiState.value.showInactive
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getPackages(
                search = search.trim().takeIf { it.isNotEmpty() },
                includeInactive = includeInactive
            ).onSuccess { list ->
                _uiState.update {
                    it.copy(
                        packages = list,
                        isLoading = false
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal memuat daftar paket."
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadPackages(search = query)
    }

    fun onToggleShowInactive(show: Boolean) {
        _uiState.update { it.copy(showInactive = show) }
        loadPackages(includeInactive = show)
    }

    fun createPackage(
        namaPaket: String,
        deskripsi: String?,
        harga: Double,
        satuan: String,
        estimasiWaktu: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            val request = PackageRequest(
                namaPaket = namaPaket.trim(),
                deskripsi = deskripsi?.trim()?.takeIf { it.isNotEmpty() },
                harga = harga,
                satuan = satuan.trim(),
                estimasiWaktu = estimasiWaktu.trim()
            )
            repository.createPackage(request)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = "Paket layanan berhasil ditambahkan."
                        )
                    }
                    onSuccess()
                    loadPackages()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Gagal menambah paket layanan."
                        )
                    }
                }
        }
    }

    fun updatePackage(
        id: Int,
        namaPaket: String,
        deskripsi: String?,
        harga: Double,
        satuan: String,
        estimasiWaktu: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            val request = PackageRequest(
                namaPaket = namaPaket.trim(),
                deskripsi = deskripsi?.trim()?.takeIf { it.isNotEmpty() },
                harga = harga,
                satuan = satuan.trim(),
                estimasiWaktu = estimasiWaktu.trim()
            )
            repository.updatePackage(id, request)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = "Paket layanan berhasil diperbarui."
                        )
                    }
                    onSuccess()
                    loadPackages()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Gagal memperbarui paket layanan."
                        )
                    }
                }
        }
    }

    fun deletePackage(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            repository.deletePackage(id)
                .onSuccess { msg ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = msg
                        )
                    }
                    loadPackages()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Gagal menghapus paket layanan."
                        )
                    }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}

class AdminPaketViewModelFactory(
    private val repository: PackageRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AdminPaketViewModel::class.java)) {
            return AdminPaketViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}