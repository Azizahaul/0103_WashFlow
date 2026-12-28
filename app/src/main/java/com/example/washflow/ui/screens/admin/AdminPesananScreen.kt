package com.example.washflow.ui.screens.admin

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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Receipt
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
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPesananScreen(
    viewModel: AdminPesananViewModel,
    baseImageUrl: String = RetrofitClient.SERVER_HOST
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var editingStatusOrder by remember { mutableStateOf<OrderDto?>(null) }
    var deletingOrder by remember { mutableStateOf<OrderDto?>(null) }

    val filterOptions = remember { listOf("Semua") + ADMIN_ORDER_STATUSES }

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
                            text = "Manajemen Pesanan",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        IconButton(onClick = { viewModel.loadOrders() }) {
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
                                "Cari kode pesanan / pelanggan...",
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
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(filterOptions) { status ->
                    val isSelected = uiState.selectedStatus == status
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.onStatusFilterChange(status) },
                        label = {
                            Text(
                                status,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White,
                            selectedContainerColor = Color(0xFFD9F3F7),
                            selectedLabelColor = AdminDeepTealText
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = Color(0xFFDCE9EC),
                            selectedBorderColor = AdminHeaderCyan
                        )
                    )
                }
            }

            Text(
                text = "Menampilkan ${uiState.orders.size} pesanan",
                style = MaterialTheme.typography.bodySmall,
                color = AdminDeepTealText.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = AdminHeaderCyan)
                    }
                }

                uiState.orders.isEmpty() -> {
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
                                text = "Belum ada pesanan pada filter ini.",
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
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(uiState.orders, key = { it.idPesanan }) { order ->
                            AdminOrderCard(
                                order = order,
                                onUpdateStatus = { editingStatusOrder = order },
                                onViewReceipt = { viewModel.loadReceipt(order.idPesanan) },
                                onDeleteCancelled = { deletingOrder = order }
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.isLoadingReceipt) {
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {},
            text = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = AdminHeaderCyan)
                    Text("Memuat Struk Online...")
                }
            }
        )
    }

    uiState.activeReceipt?.let { receipt ->
        AdminReceiptDialog(
            receipt = receipt,
            baseImageUrl = baseImageUrl,
            onDismiss = { viewModel.dismissReceipt() }
        )
    }

    editingStatusOrder?.let { order ->
        UpdateOrderStatusDialog(
            order = order,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { if (!uiState.isSubmitting) editingStatusOrder = null },
            onConfirm = { newStatus ->
                viewModel.updateOrderStatus(order.idPesanan, newStatus) {
                    editingStatusOrder = null
                }
            }
        )
    }

    deletingOrder?.let { order ->
        AlertDialog(
            onDismissRequest = { if (!uiState.isSubmitting) deletingOrder = null },
            title = { Text("Hapus Arsip Pesanan?") },
            text = {
                Text("Pesanan ${order.kodePesanan} yang berstatus Dibatalkan akan dihapus permanen. Lanjutkan?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteCancelledOrder(order.idPesanan)
                        deletingOrder = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Ya, Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingOrder = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun AdminOrderCard(
    order: OrderDto,
    onUpdateStatus: () -> Unit,
    onViewReceipt: () -> Unit,
    onDeleteCancelled: () -> Unit
) {
    val paketName = order.paket?.namaPaket ?: "Paket #${order.idPaket}"
    val satuan = order.paket?.satuan ?: "kg"
    val visual = getAdminServiceVisual(paketName)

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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = order.kodePesanan,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AdminDeepTealText
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when (order.statusPengerjaan) {
                        "Selesai" -> Color(0xFFDFF5E1)
                        "Dibatalkan" -> Color(0xFFFFE4E6)
                        "Menunggu Konfirmasi" -> Color(0xFFFEF3C7)
                        else -> Color(0xFFDBEAFE)
                    }
                ) {
                    Text(
                        text = order.statusPengerjaan,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = when (order.statusPengerjaan) {
                            "Selesai" -> Color(0xFF1B5E20)
                            "Dibatalkan" -> Color(0xFFB91C1C)
                            "Menunggu Konfirmasi" -> Color(0xFF92400E)
                            else -> Color(0xFF1E40AF)
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = visual.imageRes),
                    contentDescription = paketName,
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
                        text = "Pelanggan: ${order.pelanggan?.nama ?: "-"}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = AdminDeepTealText
                    )
                    Text(
                        text = "$paketName • ${order.beratJumlah} $satuan",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Total: ${formatRupiahOrder(order.totalHarga)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = visual.accent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (!order.catatan.isNullOrBlank()) {
                Text(
                    text = "Catatan: ${order.catatan}",
                    style = MaterialTheme.typography.bodySmall,
                    color = AdminDeepTealText.copy(alpha = 0.85f)
                )
            }

            HorizontalDivider(color = Color(0xFFEAF2F4))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onViewReceipt,
                    colors = ButtonDefaults.textButtonColors(contentColor = AdminHeaderCyan)
                ) {
                    Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Struk", fontWeight = FontWeight.SemiBold)
                }
                TextButton(
                    onClick = onUpdateStatus,
                    colors = ButtonDefaults.textButtonColors(contentColor = AdminDeepTealText)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Status")
                }
                if (order.statusPengerjaan.equals("Dibatalkan", ignoreCase = true)) {
                    TextButton(
                        onClick = onDeleteCancelled,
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
}

@Composable
private fun UpdateOrderStatusDialog(
    order: OrderDto,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var selectedStatus by remember(order) { mutableStateOf(order.statusPengerjaan) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ubah Status Pesanan", fontWeight = FontWeight.SemiBold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Kode: ${order.kodePesanan}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                ADMIN_ORDER_STATUSES.forEach { status ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedStatus == status,
                            onClick = { selectedStatus = status },
                            colors = RadioButtonDefaults.colors(selectedColor = AdminHeaderCyan)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(text = status, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = { onConfirm(selectedStatus) },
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

@Composable
private fun AdminReceiptDialog(
    receipt: ReceiptDto,
    baseImageUrl: String,
    onDismiss: () -> Unit
) {
    val fullImageUrl = receipt.buktiTransferUrl
        ?.replace("\\", "/")
        ?.takeIf { it.isNotBlank() }
        ?.let { url ->
            if (url.startsWith("http", ignoreCase = true)) url
            else "${baseImageUrl.trimEnd('/')}/${url.trimStart('/')}"
        }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Struk Online & Bukti Bayar", fontWeight = FontWeight.SemiBold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("No. Struk: ${receipt.noStruk}", fontWeight = FontWeight.Bold)
                Text("Kode Pesanan: ${receipt.kodePesanan}")
                Text("Status: ${receipt.statusPengerjaan}")
                Text("Pelanggan: ${receipt.pelanggan?.nama ?: "-"} (${receipt.pelanggan?.noHp ?: "-"})")
                receipt.alamatJemputAntar?.let { alamat ->
                    Text("Alamat: ${alamat.labelAlamat} - ${alamat.alamatLengkap}")
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                receipt.rincianLayanan?.let { detail ->
                    Text("Layanan: ${detail.namaPaket}")
                    Text("Jumlah: ${detail.beratJumlah} ${detail.satuan} x ${formatRupiahOrder(detail.hargaSatuan)}")
                    if (!detail.catatan.isNullOrBlank()) {
                        Text("Catatan: ${detail.catatan}")
                    }
                }
                Text(
                    text = "Total Bayar: ${formatRupiahOrder(receipt.totalBayar)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = AdminHeaderCyan,
                    fontWeight = FontWeight.Bold
                )
                if (!fullImageUrl.isNullOrBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text("Bukti Transfer:", fontWeight = FontWeight.SemiBold)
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
                            model = fullImageUrl,
                            contentDescription = "Bukti Transfer",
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
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = AdminHeaderCyan)
            }
        }
    )
}

private fun formatRupiahOrder(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(amount)
}