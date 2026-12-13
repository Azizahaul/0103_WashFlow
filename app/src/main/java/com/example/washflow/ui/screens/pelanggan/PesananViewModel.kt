package com.example.washflow.ui.screens.pelanggan

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.washflow.data.model.AddressDto
import com.example.washflow.data.model.OrderDto
import com.example.washflow.data.model.PackageDto
import com.example.washflow.data.model.ReceiptDto
import com.example.washflow.data.remote.RetrofitClient
import com.example.washflow.data.repository.AddressRepository
import com.example.washflow.data.repository.OrderRepository
import com.example.washflow.data.repository.PackageRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PesananUiState(
    val orders: List<OrderDto> = emptyList(),
    val packages: List<PackageDto> = emptyList(),
    val addresses: List<AddressDto> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: String = "Semua",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val isLoadingReceipt: Boolean = false,
    val activeReceipt: ReceiptDto? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class PesananViewModel(application: Application) : AndroidViewModel(application) {

    private val apiService = RetrofitClient.getApiService(application)
    private val orderRepository = OrderRepository(apiService)
    private val packageRepository = PackageRepository(apiService)
    private val addressRepository = AddressRepository(apiService)

    private val _uiState = MutableStateFlow(PesananUiState())
    val uiState: StateFlow<PesananUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadOrders()
        loadFormDependencies()
    }

    fun loadFormDependencies() {
        viewModelScope.launch {
            packageRepository.getPackages()
                .onSuccess { list -> _uiState.update { it.copy(packages = list) } }
            addressRepository.getAddresses()
                .onSuccess { list -> _uiState.update { it.copy(addresses = list) } }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(350)
            loadOrders(query = query, status = _uiState.value.selectedStatus)
        }
    }

    fun onStatusFilterChange(status: String) {
        _uiState.update { it.copy(selectedStatus = status) }
        loadOrders(query = _uiState.value.searchQuery, status = status)
    }

    fun loadOrders(
        query: String = _uiState.value.searchQuery,
        status: String = _uiState.value.selectedStatus
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            orderRepository.getOrders(search = query, status = status)
                .onSuccess { list ->
                    _uiState.update { it.copy(orders = list, isLoading = false) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Gagal memuat daftar pesanan."
                        )
                    }
                }
        }
    }

    fun createOrder(
        idPaket: Int,
        idAlamat: Int,
        beratJumlah: Double,
        catatan: String?,
        buktiTransferUri: Uri,
        preferPng: Boolean,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            orderRepository.createOrder(
                context = getApplication(),
                idPaket = idPaket,
                idAlamat = idAlamat,
                beratJumlah = beratJumlah,
                catatan = catatan,
                buktiTransferUri = buktiTransferUri,
                preferPng = preferPng
            ).onSuccess { created ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        successMessage = "Pesanan ${created.kodePesanan} berhasil dibuat."
                    )
                }
                loadOrders()
                onSuccess()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = err.message ?: "Gagal membuat pesanan."
                    )
                }
            }
        }
    }

    fun updateOrderNote(idPesanan: Int, catatan: String?, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            orderRepository.updateOrderNote(idPesanan, catatan)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = "Catatan pesanan berhasil diperbarui."
                        )
                    }
                    loadOrders()
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Gagal memperbarui catatan."
                        )
                    }
                }
        }
    }

    fun cancelOrder(idPesanan: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            orderRepository.deleteOrder(idPesanan)
                .onSuccess { msg ->
                    _uiState.update {
                        it.copy(isSubmitting = false, successMessage = msg)
                    }
                    loadOrders()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Gagal membatalkan pesanan."
                        )
                    }
                }
        }
    }

    fun loadReceipt(idPesanan: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingReceipt = true, activeReceipt = null, errorMessage = null) }
            orderRepository.getOrderReceipt(idPesanan)
                .onSuccess { receipt ->
                    _uiState.update { it.copy(isLoadingReceipt = false, activeReceipt = receipt) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingReceipt = false,
                            errorMessage = err.message ?: "Gagal memuat struk online."
                        )
                    }
                }
        }
    }

    fun dismissReceipt() {
        _uiState.update { it.copy(activeReceipt = null) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}