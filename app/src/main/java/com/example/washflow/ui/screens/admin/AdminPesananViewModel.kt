package com.example.washflow.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.washflow.data.model.OrderDto
import com.example.washflow.data.model.ReceiptDto
import com.example.washflow.data.repository.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

val ADMIN_ORDER_STATUSES = listOf(
    "Menunggu Konfirmasi",
    "Dijemput",
    "Dicuci",
    "Disetrika",
    "Siap Diantar",
    "Selesai",
    "Dibatalkan"
)

data class AdminPesananUiState(
    val orders: List<OrderDto> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: String = "Semua",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val isLoadingReceipt: Boolean = false,
    val activeReceipt: ReceiptDto? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AdminPesananViewModel(
    private val repository: OrderRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminPesananUiState())
    val uiState: StateFlow<AdminPesananUiState> = _uiState.asStateFlow()

    init {
        loadOrders()
    }

    fun loadOrders(
        search: String = _uiState.value.searchQuery,
        status: String = _uiState.value.selectedStatus
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getOrders(
                search = search.trim().takeIf { it.isNotEmpty() },
                status = status.takeIf { it != "Semua" }
            ).onSuccess { list ->
                _uiState.update {
                    it.copy(
                        orders = list,
                        isLoading = false
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal memuat daftar pesanan."
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadOrders(search = query)
    }

    fun onStatusFilterChange(status: String) {
        _uiState.update { it.copy(selectedStatus = status) }
        loadOrders(status = status)
    }

    fun updateOrderStatus(orderId: Int, newStatus: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            repository.updateOrderStatus(orderId, newStatus)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = "Status pesanan diubah menjadi \"$newStatus\"."
                        )
                    }
                    onSuccess()
                    loadOrders()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Gagal memperbarui status pesanan."
                        )
                    }
                }
        }
    }

    fun loadReceipt(orderId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingReceipt = true, errorMessage = null) }
            repository.getOrderReceipt(orderId)
                .onSuccess { receipt ->
                    _uiState.update {
                        it.copy(
                            isLoadingReceipt = false,
                            activeReceipt = receipt
                        )
                    }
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

    fun deleteCancelledOrder(orderId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            repository.deleteOrder(orderId)
                .onSuccess { msg ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = msg
                        )
                    }
                    loadOrders()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Gagal menghapus arsip pesanan."
                        )
                    }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}

class AdminPesananViewModelFactory(
    private val repository: OrderRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AdminPesananViewModel::class.java)) {
            return AdminPesananViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}