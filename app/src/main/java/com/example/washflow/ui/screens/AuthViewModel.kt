package com.example.washflow.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.washflow.data.local.TokenManager
import com.example.washflow.data.local.UserSession
import com.example.washflow.data.remote.RetrofitClient
import com.example.washflow.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AuthRepository(
        apiService = RetrofitClient.getApiService(application),
        tokenManager = TokenManager(application)
    )

    // null menandakan DataStore masih membaca sesi awal
    val session: StateFlow<UserSession?> = repository.sessionFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Email dan password wajib diisi") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            val result = repository.login(email, password)
            result.onSuccess {
                _uiState.update { it.copy(isLoading = false) }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
            }
        }
    }

    fun register(
        nama: String,
        email: String,
        noHp: String,
        password: String,
        confirmPassword: String,
        onSuccess: () -> Unit
    ) {
        when {
            nama.isBlank() || email.isBlank() || noHp.isBlank() || password.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Semua kolom wajib diisi") }
                return
            }
            password.length < 6 -> {
                _uiState.update { it.copy(errorMessage = "Password minimal 6 karakter") }
                return
            }
            password != confirmPassword -> {
                _uiState.update { it.copy(errorMessage = "Konfirmasi password tidak cocok") }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            val result = repository.register(nama, email, noHp, password)
            result.onSuccess { msg ->
                _uiState.update { it.copy(isLoading = false, successMessage = msg) }
                onSuccess()
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}