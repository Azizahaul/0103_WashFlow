package com.example.washflow.ui.screens.pelanggan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.washflow.R
import com.example.washflow.data.model.AddressDto
import com.example.washflow.utils.InputValidator

private val PelangganHeaderCyan = Color(0xFF3FA3B4)
private val PelangganHeaderOverlayTop = Color(0xFF1F6E7D)
private val PelangganDeepTealText = Color(0xFF1A3C44)
private val PelangganScreenBg = Color(0xFFF6FAFB)

private fun validateAddressFields(
    label: String,
    lengkap: String,
    patokan: String
): String? {
    val labelTrim = label.trim()
    if (labelTrim.isEmpty()) {
        return "Label alamat wajib diisi."
    }
    if (labelTrim.length < 3 || !labelTrim.any { it.isLetter() }) {
        return "Label alamat minimal 3 karakter dan tidak boleh angka saja."
    }
    InputValidator.validateAlamatLengkap(lengkap)?.let { return it }
    InputValidator.validatePatokan(patokan)?.let { return it }
    return null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlamatScreen(
    viewModel: AlamatViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showFormDialog by remember { mutableStateOf(false) }
    var editingAddress by remember { mutableStateOf<AddressDto?>(null) }
    var deletingAddress by remember { mutableStateOf<AddressDto?>(null) }

    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        val msg = uiState.successMessage ?: uiState.errorMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    if (showFormDialog) {
        AlamatFormDialog(
            initialAddress = editingAddress,
            isSubmitting = uiState.isSubmitting,
            onDismiss = {
                showFormDialog = false
                editingAddress = null
            },
            onSave = { label, lengkap, patokan, isUtama ->
                val target = editingAddress
                if (target == null) {
                    viewModel.createAddress(label, lengkap, patokan, isUtama) {
                        showFormDialog = false
                    }
                } else {
                    viewModel.updateAddress(target.idAlamat, label, lengkap, patokan, isUtama) {
                        showFormDialog = false
                        editingAddress = null
                    }
                }
            }
        )
    }

    deletingAddress?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingAddress = null },
            title = { Text("Hapus Alamat", fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Apakah Anda yakin ingin menghapus alamat \"${target.labelAlamat}\"?")
                    if (target.isUtama) {
                        Text(
                            text = "Catatan: Alamat ini sedang berstatus Alamat Utama.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PelangganHeaderOverlayTop,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteAddress(target.idAlamat)
                        deletingAddress = null
                    }
                ) {
                    Text("Ya, Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingAddress = null }) {
                    Text("Batal")
                }
            }
        )
    }

    Scaffold(
        containerColor = PelangganScreenBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp))
                    .background(PelangganHeaderCyan)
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
                                    PelangganHeaderOverlayTop.copy(alpha = 0.78f),
                                    PelangganHeaderCyan.copy(alpha = 0.55f),
                                    PelangganHeaderOverlayTop.copy(alpha = 0.65f)
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 18.dp)
                ) {
                    Text(
                        text = "Alamat Saya",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = { viewModel.onSearchQueryChange(it) },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                "Cari label, jalan, atau patokan...",
                                color = Color.Gray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = PelangganHeaderCyan)
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian", tint = Color.Gray)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White.copy(alpha = 0.96f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.96f),
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            cursorColor = PelangganHeaderCyan
                        )
                    )
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                containerColor = PelangganHeaderCyan,
                contentColor = Color.White,
                onClick = {
                    editingAddress = null
                    showFormDialog = true
                },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Tambah Alamat", fontWeight = FontWeight.SemiBold) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PelangganHeaderCyan)
                    }
                }

                uiState.addresses.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, Color(0xFFDCE9EC)),
                            shadowElevation = 3.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFD9F3F7)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        modifier = Modifier.size(30.dp),
                                        tint = PelangganHeaderOverlayTop
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = if (uiState.searchQuery.isBlank()) {
                                        "Daftar alamat masih kosong. Tambahkan alamat pertama Anda."
                                    } else {
                                        "Alamat \"${uiState.searchQuery}\" tidak ditemukan."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PelangganDeepTealText.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 88.dp)
                    ) {
                        items(uiState.addresses, key = { it.idAlamat }) { alamat ->
                            AlamatItemCard(
                                alamat = alamat,
                                onSetMain = { viewModel.setMainAddress(alamat.idAlamat) },
                                onEdit = {
                                    editingAddress = alamat
                                    showFormDialog = true
                                },
                                onDelete = { deletingAddress = alamat }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AlamatItemCard(
    alamat: AddressDto,
    onSetMain: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(
            1.dp,
            if (alamat.isUtama) PelangganHeaderCyan.copy(alpha = 0.65f) else Color(0xFFDCE9EC)
        ),
        shadowElevation = 3.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFD9F3F7)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = PelangganHeaderOverlayTop,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = alamat.labelAlamat,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PelangganDeepTealText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (alamat.isUtama) {
                    Surface(
                        color = Color(0xFFD9F3F7),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = PelangganHeaderOverlayTop
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Alamat Utama",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = PelangganHeaderOverlayTop
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = alamat.alamatLengkap,
                style = MaterialTheme.typography.bodyMedium,
                color = PelangganDeepTealText.copy(alpha = 0.9f)
            )

            if (!alamat.patokan.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Patokan: ${alamat.patokan}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFFEAF2F4))
            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!alamat.isUtama) {
                    TextButton(
                        onClick = onSetMain,
                        colors = ButtonDefaults.textButtonColors(contentColor = PelangganHeaderCyan)
                    ) {
                        Text("Jadikan Utama", fontWeight = FontWeight.SemiBold)
                    }
                }
                TextButton(
                    onClick = onEdit,
                    colors = ButtonDefaults.textButtonColors(contentColor = PelangganDeepTealText)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit")
                }
                TextButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun AlamatFormDialog(
    initialAddress: AddressDto?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (label: String, lengkap: String, patokan: String, isUtama: Boolean) -> Unit
) {
    var label by remember(initialAddress) { mutableStateOf(initialAddress?.labelAlamat ?: "") }
    var lengkap by remember(initialAddress) { mutableStateOf(initialAddress?.alamatLengkap ?: "") }
    var patokan by remember(initialAddress) { mutableStateOf(initialAddress?.patokan ?: "") }
    var isUtama by remember(initialAddress) { mutableStateOf(initialAddress?.isUtama ?: false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val lengkapError = InputValidator.validateAlamatLengkap(lengkap)
    val patokanError = InputValidator.validatePatokan(patokan)
    val showLengkapError = lengkap.isNotEmpty() && lengkapError != null

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = {
            Text(
                text = if (initialAddress == null) "Tambah Alamat Baru" else "Edit Alamat",
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (validationError != null) {
                    Text(
                        text = validationError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                OutlinedTextField(
                    value = label,
                    onValueChange = {
                        if (it.length <= 50) {
                            label = it
                            validationError = null
                        }
                    },
                    label = { Text("Label Alamat (contoh: Rumah, Kos)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = lengkap,
                    onValueChange = {
                        if (it.length <= 250) {
                            lengkap = it
                            validationError = null
                        }
                    },
                    label = { Text("Alamat Lengkap") },
                    isError = showLengkapError,
                    supportingText = {
                        if (showLengkapError) Text(lengkapError!!)
                    },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = patokan,
                    onValueChange = {
                        if (it.length <= 150) {
                            patokan = it
                            validationError = null
                        }
                    },
                    label = { Text("Patokan Lokasi (opsional)") },
                    isError = patokanError != null,
                    supportingText = {
                        patokanError?.let { Text(it) }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = isUtama,
                        onCheckedChange = { isUtama = it },
                        colors = CheckboxDefaults.colors(checkedColor = PelangganHeaderCyan)
                    )
                    Text(
                        text = "Jadikan sebagai Alamat Utama",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting && !showLengkapError && patokanError == null,
                colors = ButtonDefaults.buttonColors(containerColor = PelangganHeaderCyan),
                onClick = {
                    val errorMsg = validateAddressFields(label, lengkap, patokan)
                    if (errorMsg != null) {
                        validationError = errorMsg
                    } else {
                        onSave(label.trim(), lengkap.trim(), patokan.trim(), isUtama)
                    }
                }
            ) {
                Text(if (isSubmitting) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = {
            TextButton(enabled = !isSubmitting, onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}