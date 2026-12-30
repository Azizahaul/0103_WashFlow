package com.example.washflow.ui.screens.pelanggan

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.washflow.data.model.AddressDto
import com.example.washflow.data.model.PackageDto
import com.example.washflow.utils.FormatUtils
import com.example.washflow.utils.InputValidator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuatPesananScreen(
    preselectedPackageId: Int?,
    viewModel: PesananViewModel,
    onNavigateBack: () -> Unit,
    onGoToAlamat: () -> Unit,
    onOrderCreated: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.loadFormDependencies()
    }

    var selectedPackage by remember { mutableStateOf<PackageDto?>(null) }
    var selectedAddress by remember { mutableStateOf<AddressDto?>(null) }
    var beratText by remember { mutableStateOf("1") }
    var catatan by remember { mutableStateOf("") }
    var buktiUri by remember { mutableStateOf<Uri?>(null) }
    var preferPng by remember { mutableStateOf(false) }

    var packageDropdownExpanded by remember { mutableStateOf(false) }
    var addressDropdownExpanded by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    // Set default paket dari katalog jika ada
    LaunchedEffect(uiState.packages, preselectedPackageId) {
        if (selectedPackage == null && uiState.packages.isNotEmpty()) {
            selectedPackage = uiState.packages.find { it.idPaket == preselectedPackageId }
                ?: uiState.packages.first()
        }
    }

    // Set default alamat utama
    LaunchedEffect(uiState.addresses) {
        if (selectedAddress == null && uiState.addresses.isNotEmpty()) {
            selectedAddress = uiState.addresses.find { it.isUtama } ?: uiState.addresses.first()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            buktiUri = uri
            validationError = null
        }
    }

    val beratValue = beratText.replace(",", ".").toDoubleOrNull() ?: 0.0
    val estimasiTotal = (selectedPackage?.harga ?: 0.0) * beratValue

    val catatanError = InputValidator.validateCatatan(catatan)
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Buat Pesanan Baru", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (validationError != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = validationError!!,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // 1. Pilih Paket Layanan
            Text("Paket Layanan", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            ExposedDropdownMenuBox(
                expanded = packageDropdownExpanded,
                onExpandedChange = { packageDropdownExpanded = !packageDropdownExpanded }
            ) {
                OutlinedTextField(
                    value = selectedPackage?.let {
                        "${it.namaPaket} (${FormatUtils.formatRupiah(it.harga)}/${it.satuan})"
                    } ?: "Pilih paket layanan",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = packageDropdownExpanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = packageDropdownExpanded,
                    onDismissRequest = { packageDropdownExpanded = false }
                ) {
                    uiState.packages.forEach { paket ->
                        DropdownMenuItem(
                            text = {
                                Text("${paket.namaPaket} — ${FormatUtils.formatRupiah(paket.harga)}/${paket.satuan}")
                            },
                            onClick = {
                                selectedPackage = paket
                                packageDropdownExpanded = false
                                validationError = null
                            }
                        )
                    }
                }
            }

            // 2. Pilih Alamat Jemput-Antar
            Text("Alamat Jemput & Antar", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            if (uiState.addresses.isEmpty()) {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Anda belum memiliki alamat tersimpan.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = onGoToAlamat) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tambah Alamat Dulu")
                        }
                    }
                }
            } else {
                ExposedDropdownMenuBox(
                    expanded = addressDropdownExpanded,
                    onExpandedChange = { addressDropdownExpanded = !addressDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedAddress?.let {
                            val utamaTag = if (it.isUtama) " [Utama]" else ""
                            "${it.labelAlamat}$utamaTag — ${it.alamatLengkap}"
                        } ?: "Pilih alamat jemput-antar",
                        onValueChange = {},
                        readOnly = true,
                        maxLines = 2,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = addressDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = addressDropdownExpanded,
                        onDismissRequest = { addressDropdownExpanded = false }
                    ) {
                        uiState.addresses.forEach { alamat ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = if (alamat.isUtama) "${alamat.labelAlamat} (Utama)" else alamat.labelAlamat,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = alamat.alamatLengkap,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 2
                                        )
                                    }
                                },
                                onClick = {
                                    selectedAddress = alamat
                                    addressDropdownExpanded = false
                                    validationError = null
                                }
                            )
                        }
                    }
                }
            }

            // 3. Berat / Jumlah & Kalkulasi Total Otomatis
            OutlinedTextField(
                value = beratText,
                onValueChange = {
                    beratText = it
                    validationError = null
                },
                label = { Text("Berat / Jumlah (${selectedPackage?.satuan ?: "kg"})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total Estimasi Bayar",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = FormatUtils.formatRupiah(estimasiTotal),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // 4. Catatan Opsional
            OutlinedTextField(
                value = catatan,
                onValueChange = {
                    if (it.length <= 200) {
                        catatan = it
                        validationError = null
                    }
                },
                label = { Text("Catatan Khusus (opsional)") },
                placeholder = { Text("Contoh: Pisahkan baju putih, jangan pakai pemutih") },
                isError = catatanError != null,
                supportingText = {
                    catatanError?.let { Text(it) }
                },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            // 5. Unggah Bukti Transfer (Maks 50 MB, Konversi Otomatis JPG/PNG)
            Text(
                text = "Bukti Pembayaran / Transfer (Maks. 50 MB)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )

            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (buktiUri != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 140.dp, max = 280.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFF5F7F8))
                                .border(1.dp, Color(0xFFDCE9EC), RoundedCornerShape(12.dp))
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = buktiUri,
                                contentDescription = "Pratinjau bukti transfer",
                                contentScale = ContentScale.Fit,
                                alignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 264.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    OutlinedButton(
                        onClick = { imagePickerLauncher.launch("image/*") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CloudUpload, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (buktiUri == null) "Pilih Foto Bukti Transfer" else "Ganti Foto Bukti Transfer")
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(checked = preferPng, onCheckedChange = { preferPng = it })
                        Text(
                            text = "Simpan hasil konversi sebagai PNG (default JPG)",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    val paket = selectedPackage
                    val alamat = selectedAddress
                    val bukti = buktiUri
                    when {
                        paket == null -> validationError = "Silakan pilih paket layanan terlebih dahulu."
                        alamat == null -> validationError = "Silakan pilih atau tambahkan alamat jemput-antar."
                        beratValue <= 0.0 -> validationError = "Berat atau jumlah harus lebih dari 0."
                        catatanError != null -> validationError = catatanError
                        bukti == null -> validationError = "Bukti transfer wajib diunggah."
                        else -> {
                            viewModel.createOrder(
                                idPaket = paket.idPaket,
                                idAlamat = alamat.idAlamat,
                                beratJumlah = beratValue,
                                catatan = catatan.trim(),
                                buktiTransferUri = bukti,
                                preferPng = preferPng,
                                onSuccess = onOrderCreated
                            )
                        }
                    }
                },
                enabled = !uiState.isSubmitting && uiState.addresses.isNotEmpty() && catatanError == null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Mengirim Pesanan...")
                } else {
                    Text("Kirim Pesanan")
                }
            }
        }
    }
}