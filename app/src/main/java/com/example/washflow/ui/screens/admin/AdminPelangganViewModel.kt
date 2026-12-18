package com.example.washflow.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.washflow.data.model.UserDto
import com.example.washflow.data.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminPelangganUiState(
    val customers: List<UserDto> = emptyList(),
    val searchQuery: String = "",
    val selectedCustomer: UserDto? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class AdminPelangganViewModel(
    private val repository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminPelangganUiState())
    val uiState: StateFlow<AdminPelangganUiState> = _uiState.asStateFlow()

    init {
        loadCustomers()
    }

    fun loadCustomers(search: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getCustomersReadOnly(
                search = search.trim().takeIf { it.isNotEmpty() }
            ).onSuccess { list ->
                _uiState.update {
                    it.copy(
                        customers = list,
                        isLoading = false
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal memuat data pelanggan."
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadCustomers(search = query)
    }

    fun selectCustomer(customer: UserDto) {
        _uiState.update { it.copy(selectedCustomer = customer) }
    }

    fun dismissCustomerDetail() {
        _uiState.update { it.copy(selectedCustomer = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}

class AdminPelangganViewModelFactory(
    private val repository: ProfileRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AdminPelangganViewModel::class.java)) {
            return AdminPelangganViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}