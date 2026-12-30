package com.example.washflow.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.washflow.R
import com.example.washflow.data.model.PackageDto
import java.text.NumberFormat
import java.util.Locale
import com.example.washflow.utils.InputValidator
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
        containerColor = AdminScreenBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp))
                    .background(AdminHeaderCyan)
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
                                    AdminHeaderOverlayTop.copy(alpha = 0.78f),
                                    AdminHeaderCyan.copy(alpha = 0.55f),
                                    AdminHeaderOverlayTop.copy(alpha = 0.65f)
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Kelola Paket Layanan",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        IconButton(onClick = { viewModel.loadPackages() }) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = "Muat Ulang",
                                tint = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = { viewModel.onSearchQueryChange(it) },
                        placeholder = {
                            Text(
                                "Cari nama paket...",
                                color = Color.Gray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = AdminHeaderCyan)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White.copy(alpha = 0.96f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.96f),
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            cursorColor = AdminHeaderCyan
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                containerColor = AdminHeaderCyan,
                contentColor = Color.White,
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Total: ${uiState.packages.size} paket",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AdminDeepTealText.copy(alpha = 0.75f)
                )
                FilterChip(
                    selected = uiState.showInactive,
                    onClick = { viewModel.onToggleShowInactive(!uiState.showInactive) },
                    label = { Text("Tampilkan Nonaktif") },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color.White,
                        selectedContainerColor = Color(0xFFD9F3F7),
                        selectedLabelColor = AdminDeepTealText
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = uiState.showInactive,
                        borderColor = Color(0xFFDCE9EC),
                        selectedBorderColor = AdminHeaderCyan
                    )
                )
            }

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = AdminHeaderCyan)
                    }
                }

                uiState.packages.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color(0xFFE3EEF1))
                        ) {
                            Text(
                                text = "Belum ada paket layanan.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.Gray,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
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
    val visual = getAdminServiceVisual(pkg.namaPaket)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, visual.borderColor.copy(alpha = 0.85f)),
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = visual.imageRes),
                    contentDescription = pkg.namaPaket,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(74.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, visual.borderColor, RoundedCornerShape(14.dp))
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = visual.borderColor.copy(alpha = 0.35f)
                        ) {
                            Text(
                                text = visual.tag,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = visual.accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (pkg.isActive) Color(0xFFDFF5E1) else Color(0xFFFFE4E6)
                        ) {
                            Text(
                                text = if (pkg.isActive) "Aktif" else "Nonaktif",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (pkg.isActive) Color(0xFF1B5E20) else Color(0xFFB91C1C),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = pkg.namaPaket,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AdminDeepTealText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "${formatRupiahAdmin(pkg.harga)} / ${pkg.satuan}",
                        style = MaterialTheme.typography.titleSmall,
                        color = visual.accent,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Estimasi: ${pkg.estimasiWaktu}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }

            if (!pkg.deskripsi.isNullOrBlank()) {
                Text(
                    text = pkg.deskripsi,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AdminDeepTealText.copy(alpha = 0.8f)
                )
            }

            HorizontalDivider(color = Color(0xFFEAF2F4))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onEdit,
                    colors = ButtonDefaults.textButtonColors(contentColor = AdminHeaderCyan)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Edit", fontWeight = FontWeight.SemiBold)
                }
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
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

    val deskripsiError = InputValidator.validateDeskripsiPaket(deskripsi)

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
                    onValueChange = {
                        namaPaket = it
                        validationError = null
                    },
                    label = { Text("Nama Paket *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = hargaText,
                    onValueChange = { input ->
                        hargaText = input.filter { it.isDigit() }.take(9)
                        validationError = null
                    },
                    label = { Text("Harga (Rp) *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = satuan,
                    onValueChange = { input ->
                        satuan = input.filter { it.isLetter() || it.isWhitespace() }.take(15)
                        validationError = null
                    },
                    label = { Text("Satuan (contoh: kg, pcs) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = estimasiWaktu,
                    onValueChange = { input ->
                        estimasiWaktu = input.filter { it.isLetterOrDigit() || it.isWhitespace() }.take(25)
                        validationError = null
                    },
                    label = { Text("Estimasi Waktu (contoh: 2 Hari) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = deskripsi,
                    onValueChange = {
                        if (it.length <= 300) {
                            deskripsi = it
                            validationError = null
                        }
                    },
                    label = { Text("Deskripsi (Opsional)") },
                    isError = deskripsiError != null,
                    supportingText = {
                        deskripsiError?.let { Text(it) }
                    },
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
                enabled = !isSubmitting && deskripsiError == null,
                onClick = {
                    val namaTrim = namaPaket.trim()
                    val satuanTrim = satuan.trim()
                    val estimasiTrim = estimasiWaktu.trim()
                    val deskripsiTrim = deskripsi.trim().ifBlank { null }
                    val parsedHarga = hargaText.trim().toDoubleOrNull()

                    when {
                        namaTrim.length < 3 -> validationError = "Nama paket minimal 3 karakter."
                        !namaTrim.any { it.isLetter() } -> validationError = "Nama paket harus mengandung huruf (tidak boleh angka semua)."
                        parsedHarga == null || parsedHarga < 1000 -> validationError = "Harga minimal Rp 1.000."
                        satuanTrim.length < 2 || !satuanTrim.matches(Regex("^[a-zA-Z\\s]+$")) -> validationError = "Satuan minimal 2 huruf (contoh: kg, pcs)."
                        !estimasiTrim.matches(Regex("^[1-9][0-9]*\\s+[a-zA-Z]+$")) -> validationError = "Estimasi waktu harus diawali angka positif dan satuan (contoh: 2 Hari, 6 Jam)."
                        deskripsiError != null -> validationError = deskripsiError
                        else -> onSubmit(namaTrim, deskripsiTrim, parsedHarga, satuanTrim, estimasiTrim)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AdminHeaderCyan)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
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