package com.example.washflow.ui.screens.pelanggan

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.washflow.data.model.AddressDto
import com.example.washflow.data.model.AddressRequest
import com.example.washflow.data.remote.RetrofitClient
import com.example.washflow.data.repository.AddressRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AlamatUiState(
    val addresses: List<AddressDto> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AlamatViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AddressRepository(RetrofitClient.getApiService(application))

    private val _uiState = MutableStateFlow(AlamatUiState())
    val uiState: StateFlow<AlamatUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadAddresses()
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(350)
            loadAddresses(query)
        }
    }

    fun loadAddresses(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getAddresses(search = query)
                .onSuccess { list ->
                    _uiState.update { it.copy(addresses = list, isLoading = false) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Gagal memuat daftar alamat."
                        )
                    }
                }
        }
    }

    private fun validateInput(
        labelAlamat: String,
        alamatLengkap: String,
        patokan: String
    ): String? {
        val labelTrim = labelAlamat.trim()
        val lengkapTrim = alamatLengkap.trim()
        val patokanTrim = patokan.trim()

        if (labelTrim.isBlank() || lengkapTrim.isBlank()) {
            return "Label alamat dan alamat lengkap wajib diisi."
        }
        if (labelTrim.length < 3 || !labelTrim.any { it.isLetter() }) {
            return "Label alamat minimal 3 karakter dan tidak boleh angka saja."
        }
        if (lengkapTrim.length < 6 || !lengkapTrim.any { it.isLetter() }) {
            return "Alamat lengkap minimal 6 karakter dan tidak boleh angka saja."
        }
        if (patokanTrim.isNotEmpty() && (patokanTrim.length < 3 || !patokanTrim.any { it.isLetter() })) {
            return "Patokan lokasi minimal 3 karakter dan tidak boleh angka saja."
        }
        return null
    }

    fun createAddress(
        labelAlamat: String,
        alamatLengkap: String,
        patokan: String,
        isUtama: Boolean,
        onSuccess: () -> Unit
    ) {
        val validationError = validateInput(labelAlamat, alamatLengkap, patokan)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            val request = AddressRequest(
                labelAlamat = labelAlamat.trim(),
                alamatLengkap = alamatLengkap.trim(),
                patokan = patokan.trim().takeIf { it.isNotEmpty() },
                isUtama = isUtama
            )
            repository.createAddress(request)
                .onSuccess {
                    _uiState.update {
                        it.copy(isSubmitting = false, successMessage = "Alamat berhasil ditambahkan.")
                    }
                    onSuccess()
                    loadAddresses()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isSubmitting = false, errorMessage = err.message)
                    }
                }
        }
    }

    fun updateAddress(
        idAlamat: Int,
        labelAlamat: String,
        alamatLengkap: String,
        patokan: String,
        isUtama: Boolean,
        onSuccess: () -> Unit
    ) {
        val validationError = validateInput(labelAlamat, alamatLengkap, patokan)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            val request = AddressRequest(
                labelAlamat = labelAlamat.trim(),
                alamatLengkap = alamatLengkap.trim(),
                patokan = patokan.trim().takeIf { it.isNotEmpty() },
                isUtama = isUtama
            )
            repository.updateAddress(idAlamat, request)
                .onSuccess {
                    _uiState.update {
                        it.copy(isSubmitting = false, successMessage = "Alamat berhasil diperbarui.")
                    }
                    onSuccess()
                    loadAddresses()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isSubmitting = false, errorMessage = err.message)
                    }
                }
        }
    }

    fun setMainAddress(idAlamat: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            repository.setMainAddress(idAlamat)
                .onSuccess {
                    _uiState.update {
                        it.copy(isSubmitting = false, successMessage = "Alamat utama berhasil ditetapkan.")
                    }
                    loadAddresses()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isSubmitting = false, errorMessage = err.message)
                    }
                }
        }
    }

    fun deleteAddress(idAlamat: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            repository.deleteAddress(idAlamat)
                .onSuccess { msg ->
                    _uiState.update { it.copy(isSubmitting = false, successMessage = msg) }
                    loadAddresses()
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