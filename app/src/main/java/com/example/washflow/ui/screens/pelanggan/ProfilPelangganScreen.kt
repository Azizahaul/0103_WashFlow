package com.example.washflow.ui.screens.pelanggan

import android.app.Application
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.washflow.R
import com.example.washflow.data.local.TokenManager
import com.example.washflow.data.local.UserSession
import com.example.washflow.data.model.UserDto
import com.example.washflow.data.remote.RetrofitClient
import com.example.washflow.data.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val ProfilHeaderCyan = Color(0xFF3FA3B4)
private val ProfilHeaderOverlayTop = Color(0xFF1F6E7D)
private val ProfilDeepTealText = Color(0xFF1A3C44)
private val ProfilScreenBg = Color(0xFFF6FAFB)

data class ProfilPelangganUiState(
    val profile: UserDto? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class ProfilPelangganViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProfileRepository(
        apiService = RetrofitClient.getApiService(application),
        tokenManager = TokenManager.getInstance(application)
    )

    private val _uiState = MutableStateFlow(ProfilPelangganUiState())
    val uiState: StateFlow<ProfilPelangganUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getMyProfile()
                .onSuccess { user ->
                    _uiState.update { it.copy(profile = user, isLoading = false) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = err.message)
                    }
                }
        }
    }

    fun updateProfile(nama: String, noHp: String, onSuccess: () -> Unit) {
        val namaTrim = nama.trim()
        val noHpTrim = noHp.trim()

        when {
            namaTrim.isBlank() || noHpTrim.isBlank() -> {
                _uiState.update { it.copy(errorMessage = "Nama dan nomor HP wajib diisi.") }
                return
            }
            namaTrim.length < 3 || !namaTrim.matches(Regex("^[a-zA-Z\\s]+$")) -> {
                _uiState.update { it.copy(errorMessage = "Nama hanya boleh berisi huruf (minimal 3 karakter).") }
                return
            }
            noHpTrim.length !in 10..15 || !noHpTrim.matches(Regex("^[0-9]+$")) -> {
                _uiState.update { it.copy(errorMessage = "No. HP harus berupa angka 10–15 digit.") }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null, successMessage = null) }
            repository.updateMyProfile(nama = namaTrim, noHp = noHpTrim)
                .onSuccess { updated ->
                    _uiState.update {
                        it.copy(
                            profile = updated,
                            isSaving = false,
                            successMessage = "Profil berhasil diperbarui."
                        )
                    }
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isSaving = false, errorMessage = err.message)
                    }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilPelangganScreen(
    session: UserSession,
    onOpenReviews: () -> Unit,
    onLogout: () -> Unit,
    viewModel: ProfilPelangganViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showEditDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        val msg = uiState.successMessage ?: uiState.errorMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    if (showEditDialog) {
        EditProfilDialog(
            initialName = uiState.profile?.nama ?: session.nama,
            initialPhone = uiState.profile?.noHp ?: "",
            isSaving = uiState.isSaving,
            onDismiss = { showEditDialog = false },
            onSave = { newName, newPhone ->
                viewModel.updateProfile(newName, newPhone) {
                    showEditDialog = false
                }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Konfirmasi Logout", fontWeight = FontWeight.SemiBold) },
            text = { Text("Apakah Anda yakin ingin keluar dari akun WashFlow?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {
                    Text("Ya, Keluar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    val displayName = uiState.profile?.nama ?: session.nama
    val displayEmail = uiState.profile?.email ?: session.email
    val displayPhone = uiState.profile?.noHp ?: "-"
    val initial = displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"

    Scaffold(
        containerColor = ProfilScreenBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp))
                    .background(ProfilHeaderCyan)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.bg_laundry_pelanggan),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.BottomCenter,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ProfilHeaderOverlayTop.copy(alpha = 0.78f),
                                    ProfilHeaderCyan.copy(alpha = 0.55f),
                                    ProfilHeaderOverlayTop.copy(alpha = 0.65f)
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 20.dp)
                ) {
                    Text(
                        text = "Profil Saya",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initial,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            Text(
                                text = "Akun Pelanggan WashFlow",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.isLoading && uiState.profile == null) {
                LinearProgressIndicator(
                    color = ProfilHeaderCyan,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFDCE9EC)),
                shadowElevation = 3.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFD9F3F7)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                tint = ProfilHeaderOverlayTop,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                "Nama Lengkap",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray
                            )
                            Text(
                                displayName,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = ProfilDeepTealText
                            )
                        }
                    }

                    HorizontalDivider(color = Color(0xFFEAF2F4))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFD9F3F7)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Email,
                                contentDescription = null,
                                tint = ProfilHeaderOverlayTop,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                "Email",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray
                            )
                            Text(
                                displayEmail,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ProfilDeepTealText
                            )
                        }
                    }

                    HorizontalDivider(color = Color(0xFFEAF2F4))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFD9F3F7)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Phone,
                                contentDescription = null,
                                tint = ProfilHeaderOverlayTop,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                "No. HP / WhatsApp",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray
                            )
                            Text(
                                displayPhone,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ProfilDeepTealText
                            )
                        }
                    }
                }
            }

            Surface(
                onClick = { showEditDialog = true },
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFDCE9EC)),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = ProfilHeaderCyan)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        "Edit Profil (Nama & No. HP)",
                        fontWeight = FontWeight.SemiBold,
                        color = ProfilDeepTealText
                    )
                }
            }

            Surface(
                onClick = onOpenReviews,
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFDCE9EC)),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.RateReview, contentDescription = null, tint = ProfilHeaderCyan)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        "Ulasan & Rating Layanan",
                        fontWeight = FontWeight.SemiBold,
                        color = ProfilDeepTealText
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { showLogoutDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFE4E6),
                    contentColor = Color(0xFFB91C1C)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Keluar (Logout)", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun EditProfilDialog(
    initialName: String,
    initialPhone: String,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (nama: String, noHp: String) -> Unit
) {
    var nama by remember(initialName) { mutableStateOf(initialName) }
    var noHp by remember(initialPhone) { mutableStateOf(initialPhone) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = { Text("Edit Profil", fontWeight = FontWeight.SemiBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                OutlinedTextField(
                    value = nama,
                    onValueChange = { input ->
                        nama = input.filter { it.isLetter() || it.isWhitespace() }
                        errorText = null
                    },
                    label = { Text("Nama Lengkap") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = noHp,
                    onValueChange = { input ->
                        noHp = input.filter { it.isDigit() }.take(15)
                        errorText = null
                    },
                    label = { Text("No. HP / WhatsApp") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = !isSaving,
                colors = ButtonDefaults.buttonColors(containerColor = ProfilHeaderCyan),
                onClick = {
                    val namaTrim = nama.trim()
                    val noHpTrim = noHp.trim()
                    when {
                        namaTrim.isBlank() || noHpTrim.isBlank() -> {
                            errorText = "Nama dan nomor HP wajib diisi."
                        }
                        namaTrim.length < 3 -> {
                            errorText = "Nama minimal 3 huruf."
                        }
                        !namaTrim.matches(Regex("^[a-zA-Z\\s]+$")) -> {
                            errorText = "Nama hanya boleh berisi huruf dan spasi."
                        }
                        noHpTrim.length !in 10..15 -> {
                            errorText = "No. HP harus 10–15 digit angka."
                        }
                        !noHpTrim.matches(Regex("^[0-9]+$")) -> {
                            errorText = "No. HP hanya boleh berisi angka."
                        }
                        else -> {
                            onSave(namaTrim, noHpTrim)
                        }
                    }
                }
            ) {
                Text(if (isSaving) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = {
            TextButton(enabled = !isSaving, onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}