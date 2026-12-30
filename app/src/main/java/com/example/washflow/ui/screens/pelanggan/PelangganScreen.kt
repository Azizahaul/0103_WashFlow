package com.example.washflow.ui.screens.pelanggan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ReceiptLong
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.washflow.R
import com.example.washflow.data.model.OrderDto
import com.example.washflow.data.model.ReceiptDto
import com.example.washflow.data.remote.RetrofitClient
import com.example.washflow.utils.FormatUtils
import kotlin.math.abs
import com.example.washflow.utils.InputValidator

private val OrderHeaderCyan = Color(0xFF3FA3B4)
private val OrderHeaderOverlayTop = Color(0xFF1F6E7D)
private val OrderDeepTealText = Color(0xFF1A3C44)
private val OrderScreenBg = Color(0xFFF6FAFB)

private data class OrderPackageVisual(
    val borderColor: Color,
    val accent: Color,
    val imageRes: Int,
    val tag: String
)

private fun getOrderPackageVisual(namaPaket: String): OrderPackageVisual {
    val lower = namaPaket.lowercase()
    return when {
        lower.contains("express") || lower.contains("kilat") || lower.contains("cepat") ->
            OrderPackageVisual(
                borderColor = Color(0xFFFFD6B0),
                accent = Color(0xFFD97706),
                imageRes = R.drawable.paket_express,
                tag = "Express"
            )

        lower.contains("bed") || lower.contains("selimut") || lower.contains("sprei") || lower.contains("karpet") ->
            OrderPackageVisual(
                borderColor = Color(0xFFD8CEFC),
                accent = Color(0xFF7C3AED),
                imageRes = R.drawable.paket_bedcover,
                tag = "Bed & Home"
            )

        lower.contains("dry") || lower.contains("jas") || lower.contains("gaun") || lower.contains("premium") ->
            OrderPackageVisual(
                borderColor = Color(0xFFB8ECD4),
                accent = Color(0xFF059669),
                imageRes = R.drawable.paket_dryclean,
                tag = "Dry Clean"
            )

        lower.contains("setrika") || lower.contains("kiloan") || lower.contains("reguler") ->
            OrderPackageVisual(
                borderColor = Color(0xFFB3E4EC),
                accent = Color(0xFF28899B),
                imageRes = R.drawable.paket_reguler,
                tag = "Reguler"
            )

        else -> {
            val fallbacks = listOf(
                OrderPackageVisual(
                    borderColor = Color(0xFFB3E4EC),
                    accent = Color(0xFF28899B),
                    imageRes = R.drawable.paket_reguler,
                    tag = "Layanan"
                ),
                OrderPackageVisual(
                    borderColor = Color(0xFFFFD6B0),
                    accent = Color(0xFFD97706),
                    imageRes = R.drawable.paket_express,
                    tag = "Spesial"
                ),
                OrderPackageVisual(
                    borderColor = Color(0xFFD8CEFC),
                    accent = Color(0xFF7C3AED),
                    imageRes = R.drawable.paket_bedcover,
                    tag = "Favorit"
                ),
                OrderPackageVisual(
                    borderColor = Color(0xFFB8ECD4),
                    accent = Color(0xFF059669),
                    imageRes = R.drawable.paket_dryclean,
                    tag = "Premium"
                )
            )
            fallbacks[abs(namaPaket.hashCode()) % fallbacks.size]
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PesananScreen(
    viewModel: PesananViewModel,
    onCreateNewOrder: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var editingNoteOrder by remember { mutableStateOf<OrderDto?>(null) }
    var cancellingOrder by remember { mutableStateOf<OrderDto?>(null) }

    val statusFilters = remember { listOf("Semua") + FormatUtils.ORDER_STATUSES }

    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        val msg = uiState.successMessage ?: uiState.errorMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    // Dialog Edit Catatan (FR-ORD-03 — khusus Menunggu Konfirmasi)
    editingNoteOrder?.let { order ->
        var noteText by remember(order) { mutableStateOf(order.catatan ?: "") }
        val noteError = InputValidator.validateCatatan(noteText)

        AlertDialog(
            onDismissRequest = { if (!uiState.isSubmitting) editingNoteOrder = null },
            title = { Text("Ubah Catatan Pesanan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Kode: ${order.kodePesanan}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { if (it.length <= 200) noteText = it },
                        label = { Text("Catatan") },
                        isError = noteError != null,
                        supportingText = {
                            noteError?.let { Text(it) }
                        },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = !uiState.isSubmitting && noteError == null,
                    onClick = {
                        viewModel.updateOrderNote(order.idPesanan, noteText.trim()) {
                            editingNoteOrder = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OrderHeaderCyan)
                ) {
                    Text(if (uiState.isSubmitting) "Menyimpan..." else "Simpan")
                }
            },
            dismissButton = {
                TextButton(enabled = !uiState.isSubmitting, onClick = { editingNoteOrder = null }) {
                    Text("Batal")
                }
            }
        )
    }
    // Dialog Konfirmasi Batalkan Pesanan (FR-ORD-05)
    cancellingOrder?.let { order ->
        AlertDialog(
            onDismissRequest = { cancellingOrder = null },
            title = { Text("Batalkan Pesanan") },
            text = {
                Text("Apakah Anda yakin ingin membatalkan dan menghapus pesanan ${order.kodePesanan}?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.cancelOrder(order.idPesanan)
                        cancellingOrder = null
                    }
                ) {
                    Text("Ya, Batalkan", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { cancellingOrder = null }) {
                    Text("Tidak")
                }
            }
        )
    }

    // Dialog Struk Online via REST API
    if (uiState.isLoadingReceipt) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Memuat Struk Online...") },
            text = {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = OrderHeaderCyan)
                }
            },
            confirmButton = {}
        )
    } else {
        uiState.activeReceipt?.let { receipt ->
            StrukOnlineDialog(
                receipt = receipt,
                onDismiss = { viewModel.dismissReceipt() }
            )
        }
    }

    Scaffold(
        containerColor = OrderScreenBg,
        topBar = {
            // Header Toska + Background Mesin Cuci + Pencarian (seragam dengan Beranda)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp))
                    .background(OrderHeaderCyan)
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
                                    OrderHeaderOverlayTop.copy(alpha = 0.78f),
                                    OrderHeaderCyan.copy(alpha = 0.55f),
                                    OrderHeaderOverlayTop.copy(alpha = 0.65f)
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
                            text = "Pesanan Saya",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        IconButton(onClick = { viewModel.loadOrders() }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Muat ulang pesanan",
                                tint = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Pencarian Pesanan (FR-ORD-06)
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = { viewModel.onSearchQueryChange(it) },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                text = "Cari kode pesanan, paket, atau catatan...",
                                color = Color.Gray,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = OrderHeaderCyan
                            )
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Hapus pencarian",
                                        tint = Color.Gray
                                    )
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
                            cursorColor = OrderHeaderCyan
                        )
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreateNewOrder,
                containerColor = OrderHeaderCyan,
                contentColor = Color.White,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Buat Pesanan", fontWeight = FontWeight.SemiBold) }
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

            // Filter 7 Status Pengerjaan (FR-ORD-06)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(statusFilters) { status ->
                    val isSelected = uiState.selectedStatus == status
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.onStatusFilterChange(status) },
                        label = {
                            Text(
                                text = status,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White,
                            selectedContainerColor = Color(0xFFD9F3F7),
                            selectedLabelColor = OrderDeepTealText
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = Color(0xFFDCE9EC),
                            selectedBorderColor = OrderHeaderCyan
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = OrderHeaderCyan)
                    }
                }

                uiState.orders.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color(0xFFE3EEF1)),
                            shadowElevation = 2.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ReceiptLong,
                                    contentDescription = null,
                                    modifier = Modifier.size(48.dp),
                                    tint = OrderHeaderCyan
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Belum ada pesanan yang sesuai.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.Gray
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
                        items(uiState.orders, key = { it.idPesanan }) { order ->
                            PesananCard(
                                order = order,
                                onViewReceipt = { viewModel.loadReceipt(order.idPesanan) },
                                onEditNote = { editingNoteOrder = order },
                                onCancelOrder = { cancellingOrder = order }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PesananCard(
    order: OrderDto,
    onViewReceipt: () -> Unit,
    onEditNote: () -> Unit,
    onCancelOrder: () -> Unit
) {
    val canModify = order.statusPengerjaan == "Menunggu Konfirmasi"
    val namaPaket = order.paket?.namaPaket ?: "Paket #${order.idPaket}"
    val visual = getOrderPackageVisual(namaPaket)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, visual.borderColor.copy(alpha = 0.85f)),
        shadowElevation = 3.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Baris Kode Pesanan & Badge Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = order.kodePesanan,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = OrderDeepTealText
                )
                StatusBadge(status = order.statusPengerjaan)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Baris Profil Gambar Layanan + Info Paket
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = visual.imageRes),
                    contentDescription = namaPaket,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, visual.borderColor, RoundedCornerShape(14.dp))
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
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

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = namaPaket,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = OrderDeepTealText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "${FormatUtils.formatBerat(order.beratJumlah, order.paket?.satuan)} • ${FormatUtils.formatRupiah(order.totalHarga)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = visual.accent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Tanggal: ${FormatUtils.formatTanggal(order.createdAt)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            order.alamat?.let { alamat ->
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Alamat: ${alamat.labelAlamat} — ${alamat.alamatLengkap}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (!order.catatan.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Catatan: ${order.catatan}",
                    style = MaterialTheme.typography.bodySmall,
                    color = OrderDeepTealText
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = Color(0xFFEAF2F4))
            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onViewReceipt,
                    colors = ButtonDefaults.textButtonColors(contentColor = OrderHeaderCyan)
                ) {
                    Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Struk Online", fontWeight = FontWeight.SemiBold)
                }

                if (canModify) {
                    TextButton(
                        onClick = onEditNote,
                        colors = ButtonDefaults.textButtonColors(contentColor = OrderDeepTealText)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Catatan")
                    }
                    TextButton(onClick = onCancelOrder) {
                        Icon(
                            Icons.Default.Cancel,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Batal", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(status: String) {
    val (bgColor, textColor) = when (status) {
        "Selesai" -> Color(0xFFDFF5E1) to Color(0xFF1B5E20)
        "Dibatalkan" -> Color(0xFFFFE4E6) to Color(0xFFB91C1C)
        "Menunggu Konfirmasi" -> Color(0xFFFEF3C7) to Color(0xFF92400E)
        else -> Color(0xFFDBEAFE) to Color(0xFF1E40AF)
    }

    Surface(color = bgColor, shape = RoundedCornerShape(8.dp)) {
        Text(
            text = status,
            color = textColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun StrukOnlineDialog(
    receipt: ReceiptDto,
    onDismiss: () -> Unit
) {
    val fullBuktiUrl = RetrofitClient.buildFullImageUrl(receipt.buktiTransferUrl)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Struk Online WashFlow", fontWeight = FontWeight.Bold)
                Text(
                    text = receipt.noStruk,
                    style = MaterialTheme.typography.bodySmall,
                    color = OrderHeaderCyan
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ReceiptRow("Kode Pesanan", receipt.kodePesanan)
                ReceiptRow("Tanggal", FormatUtils.formatTanggal(receipt.tanggalPesan))
                ReceiptRow("Status", receipt.statusPengerjaan)
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                receipt.rincianLayanan?.let { r ->
                    ReceiptRow("Paket", r.namaPaket)
                    ReceiptRow(
                        "Tarif",
                        "${FormatUtils.formatRupiah(r.hargaSatuan)} / ${r.satuan}"
                    )
                    ReceiptRow("Berat/Jumlah", FormatUtils.formatBerat(r.beratJumlah, r.satuan))
                    if (!r.catatan.isNullOrBlank()) {
                        ReceiptRow("Catatan", r.catatan)
                    }
                }

                receipt.alamatJemputAntar?.let { a ->
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    ReceiptRow("Alamat", "${a.labelAlamat} — ${a.alamatLengkap}")
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total Bayar", fontWeight = FontWeight.Bold)
                    Text(
                        text = FormatUtils.formatRupiah(receipt.totalBayar),
                        fontWeight = FontWeight.Bold,
                        color = OrderHeaderCyan
                    )
                }

                if (!fullBuktiUrl.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Bukti Transfer:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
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
                            model = fullBuktiUrl,
                            contentDescription = "Bukti transfer",
                            contentScale = ContentScale.Fit,
                            alignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 264.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = OrderHeaderCyan)
            ) {
                Text("Tutup")
            }
        }
    )
}

@Composable
private fun ReceiptRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.4f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(0.6f)
        )
    }
}