package com.example.washflow.ui.screens.admin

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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.washflow.data.model.OrderDto
import com.example.washflow.data.model.ReceiptDto
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPesananScreen(
    viewModel: AdminPesananViewModel,
    baseImageUrl: String = "http://10.0.2.2:3000"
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
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Manajemen Pesanan", fontWeight = FontWeight.SemiBold) },
                actions = {
                    IconButton(onClick = { viewModel.loadOrders() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang")
                    }
                }
            )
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
                placeholder = { Text("Cari kode pesanan / pelanggan...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                items(filterOptions) { status ->
                    FilterChip(
                        selected = uiState.selectedStatus == status,
                        onClick = { viewModel.onStatusFilterChange(status) },
                        label = { Text(status) }
                    )
                }
            }

            Text(
                text = "Menampilkan ${uiState.orders.size} pesanan",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                uiState.orders.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Belum ada pesanan pada filter ini.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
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
                    text = order.kodePesanan,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when (order.statusPengerjaan) {
                        "Selesai" -> MaterialTheme.colorScheme.primaryContainer
                        "Dibatalkan" -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.secondaryContainer
                    }
                ) {
                    Text(
                        text = order.statusPengerjaan,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "Pelanggan: ${order.pelanggan?.nama ?: "-"}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )

            val paketName = order.paket?.namaPaket ?: "Paket #${order.idPaket}"
            val satuan = order.paket?.satuan ?: "kg"
            Text(
                text = "$paketName • ${order.beratJumlah} $satuan",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Total: ${formatRupiahOrder(order.totalHarga)}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )

            if (!order.catatan.isNullOrBlank()) {
                Text(
                    text = "Catatan: ${order.catatan}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onViewReceipt) {
                    Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Struk")
                }
                TextButton(onClick = onUpdateStatus) {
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
                            onClick = { selectedStatus = status }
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
                onClick = { onConfirm(selectedStatus) }
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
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
    val fullImageUrl = receipt.buktiTransferUrl?.let { url ->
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
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                if (!fullImageUrl.isNullOrBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text("Bukti Transfer:", fontWeight = FontWeight.SemiBold)
                    AsyncImage(
                        model = fullImageUrl,
                        contentDescription = "Bukti Transfer",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}

private fun formatRupiahOrder(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(amount)
}