package com.example.washflow.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.washflow.data.model.PackageDto
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPaketScreen(
    viewModel: AdminPaketViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showFormDialog by remember { mutableStateOf(false) }
    var editingPackage by remember { mutableStateOf<PackageDto?>(null) }
    var deletingPackage by remember { mutableStateOf<PackageDto?>(null) }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Kelola Paket Layanan", fontWeight = FontWeight.SemiBold) },
                actions = {
                    IconButton(onClick = { viewModel.loadPackages() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingPackage = null
                    showFormDialog = true
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Paket")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                placeholder = { Text("Cari nama paket...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Total: ${uiState.packages.size} paket",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FilterChip(
                    selected = uiState.showInactive,
                    onClick = { viewModel.onToggleShowInactive(!uiState.showInactive) },
                    label = { Text("Tampilkan Nonaktif") }
                )
            }

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                uiState.packages.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Belum ada paket layanan.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 88.dp)
                    ) {
                        items(uiState.packages, key = { it.idPaket }) { pkg ->
                            AdminPackageCard(
                                pkg = pkg,
                                onEdit = {
                                    editingPackage = pkg
                                    showFormDialog = true
                                },
                                onDelete = {
                                    deletingPackage = pkg
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        PackageFormDialog(
            initialPackage = editingPackage,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { if (!uiState.isSubmitting) showFormDialog = false },
            onSubmit = { nama, deskripsi, harga, satuan, estimasi ->
                val current = editingPackage
                if (current == null) {
                    viewModel.createPackage(
                        namaPaket = nama,
                        deskripsi = deskripsi,
                        harga = harga,
                        satuan = satuan,
                        estimasiWaktu = estimasi,
                        onSuccess = { showFormDialog = false }
                    )
                } else {
                    viewModel.updatePackage(
                        id = current.idPaket,
                        namaPaket = nama,
                        deskripsi = deskripsi,
                        harga = harga,
                        satuan = satuan,
                        estimasiWaktu = estimasi,
                        onSuccess = { showFormDialog = false }
                    )
                }
            }
        )
    }

    deletingPackage?.let { pkg ->
        AlertDialog(
            onDismissRequest = { if (!uiState.isSubmitting) deletingPackage = null },
            title = { Text("Hapus / Nonaktifkan Paket?") },
            text = {
                Text("Paket \"${pkg.namaPaket}\" akan dihapus atau dinonaktifkan dari katalog aktif. Lanjutkan?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deletePackage(pkg.idPaket)
                        deletingPackage = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Ya, Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingPackage = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun AdminPackageCard(
    pkg: PackageDto,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    ElevatedCard(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = pkg.namaPaket,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (pkg.isActive) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    }
                ) {
                    Text(
                        text = if (pkg.isActive) "Aktif" else "Nonaktif",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (pkg.isActive) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onErrorContainer
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "${formatRupiahAdmin(pkg.harga)} / ${pkg.satuan}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "Estimasi: ${pkg.estimasiWaktu}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!pkg.deskripsi.isNullOrBlank()) {
                Text(
                    text = pkg.deskripsi,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onEdit) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Edit")
                }
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Hapus")
                }
            }
        }
    }
}

@Composable
private fun PackageFormDialog(
    initialPackage: PackageDto?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String?, Double, String, String) -> Unit
) {
    var namaPaket by remember(initialPackage) { mutableStateOf(initialPackage?.namaPaket ?: "") }
    var hargaText by remember(initialPackage) {
        mutableStateOf(
            initialPackage?.harga?.let {
                if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
            } ?: ""
        )
    }
    var satuan by remember(initialPackage) { mutableStateOf(initialPackage?.satuan ?: "kg") }
    var estimasiWaktu by remember(initialPackage) { mutableStateOf(initialPackage?.estimasiWaktu ?: "") }
    var deskripsi by remember(initialPackage) { mutableStateOf(initialPackage?.deskripsi ?: "") }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialPackage == null) "Tambah Paket Layanan" else "Edit Paket Layanan",
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = namaPaket,
                    onValueChange = { namaPaket = it; validationError = null },
                    label = { Text("Nama Paket *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = hargaText,
                    onValueChange = { hargaText = it; validationError = null },
                    label = { Text("Harga (Rp) *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = satuan,
                    onValueChange = { satuan = it; validationError = null },
                    label = { Text("Satuan (contoh: kg, pcs) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = estimasiWaktu,
                    onValueChange = { estimasiWaktu = it; validationError = null },
                    label = { Text("Estimasi Waktu (contoh: 2 Hari) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = deskripsi,
                    onValueChange = { deskripsi = it },
                    label = { Text("Deskripsi (Opsional)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                validationError?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = {
                    val parsedHarga = hargaText.trim().toDoubleOrNull()
                    when {
                        namaPaket.isBlank() -> validationError = "Nama paket wajib diisi."
                        parsedHarga == null || parsedHarga <= 0 -> validationError = "Harga harus berupa angka lebih dari 0."
                        satuan.isBlank() -> validationError = "Satuan wajib diisi."
                        estimasiWaktu.isBlank() -> validationError = "Estimasi waktu wajib diisi."
                        else -> onSubmit(namaPaket, deskripsi, parsedHarga, satuan, estimasiWaktu)
                    }
                }
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Simpan")
                }
            }
        },
        dismissButton = {
            TextButton(enabled = !isSubmitting, onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

private fun formatRupiahAdmin(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(amount)
}