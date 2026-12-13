package com.example.washflow.ui.screens.pelanggan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.washflow.data.model.AddressDto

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

    // Dialog Tambah / Edit Alamat (FR-ADR-01 & FR-ADR-03)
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

    // Dialog Konfirmasi Hapus Alamat (FR-ADR-04 & Bab 5.2 SRS)
    deletingAddress?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingAddress = null },
            title = { Text("Hapus Alamat") },
            text = {
                Text("Apakah Anda yakin ingin menghapus alamat \"${target.labelAlamat}\"?")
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
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Alamat Saya",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingAddress = null
                    showFormDialog = true
                },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Tambah Alamat") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Pencarian alamat (FR-ADR-05)
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Cari label, jalan, atau patokan...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                uiState.addresses.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (uiState.searchQuery.isBlank()) {
                                    "Daftar alamat masih kosong. Tambahkan alamat pertama Anda."
                                } else {
                                    "Alamat \"${uiState.searchQuery}\" tidak ditemukan."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 84.dp)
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
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = alamat.labelAlamat,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (alamat.isUtama) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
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
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Alamat Utama",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = alamat.alamatLengkap,
                style = MaterialTheme.typography.bodyMedium
            )

            if (!alamat.patokan.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Patokan: ${alamat.patokan}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!alamat.isUtama) {
                    TextButton(onClick = onSetMain) {
                        Text("Jadikan Utama")
                    }
                }
                TextButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit")
                }
                TextButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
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

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = {
            Text(if (initialAddress == null) "Tambah Alamat Baru" else "Edit Alamat")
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
                        label = it
                        validationError = null
                    },
                    label = { Text("Label Alamat (contoh: Rumah, Kos)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = lengkap,
                    onValueChange = {
                        lengkap = it
                        validationError = null
                    },
                    label = { Text("Alamat Lengkap") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = patokan,
                    onValueChange = { patokan = it },
                    label = { Text("Patokan Lokasi (opsional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = isUtama,
                        onCheckedChange = { isUtama = it }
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
                enabled = !isSubmitting,
                onClick = {
                    if (label.isBlank() || lengkap.isBlank()) {
                        validationError = "Label alamat dan alamat lengkap wajib diisi."
                    } else {
                        onSave(label, lengkap, patokan, isUtama)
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