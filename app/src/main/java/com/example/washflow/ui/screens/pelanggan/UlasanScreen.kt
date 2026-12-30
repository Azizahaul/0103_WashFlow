package com.example.washflow.ui.screens.pelanggan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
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
import com.example.washflow.data.model.OrderDto
import com.example.washflow.data.model.ReviewDto
import com.example.washflow.utils.FormatUtils
import java.util.Locale
import com.example.washflow.utils.InputValidator

private val UlasanHeaderCyan = Color(0xFF3FA3B4)
private val UlasanHeaderOverlayTop = Color(0xFF1F6E7D)
private val UlasanDeepTealText = Color(0xFF1A3C44)
private val UlasanScreenBg = Color(0xFFF6FAFB)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UlasanScreen(
    currentUserId: Int,
    onNavigateBack: () -> Unit,
    viewModel: UlasanViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showCreateDialog by remember { mutableStateOf(false) }
    var editingReview by remember { mutableStateOf<ReviewDto?>(null) }
    var deletingReview by remember { mutableStateOf<ReviewDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.refreshAll()
    }

    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        val msg = uiState.successMessage ?: uiState.errorMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    // Dialog Tambah Ulasan (pesanan berstatus Selesai, maks 1 ulasan per pesanan)
    if (showCreateDialog) {
        TambahUlasanDialog(
            eligibleOrders = uiState.eligibleOrders,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showCreateDialog = false },
            onSubmit = { idPesanan, rating, komentar ->
                viewModel.createReview(idPesanan, rating, komentar) {
                    showCreateDialog = false
                }
            }
        )
    }

    // Dialog Edit Ulasan Milik Sendiri
    editingReview?.let { target ->
        EditUlasanDialog(
            review = target,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { editingReview = null },
            onSave = { rating, komentar ->
                viewModel.updateReview(target.idUlasan, rating, komentar) {
                    editingReview = null
                }
            }
        )
    }

    // Dialog Konfirmasi Hapus Ulasan
    deletingReview?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingReview = null },
            title = { Text("Hapus Ulasan", fontWeight = FontWeight.SemiBold) },
            text = { Text("Apakah Anda yakin ingin menghapus ulasan ini?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteReview(target.idUlasan)
                        deletingReview = null
                    }
                ) {
                    Text("Ya, Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingReview = null }) {
                    Text("Batal")
                }
            }
        )
    }

    val averageRating = remember(uiState.reviews) {
        if (uiState.reviews.isEmpty()) 0.0
        else uiState.reviews.map { it.rating }.average()
    }

    Scaffold(
        containerColor = UlasanScreenBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp))
                    .background(UlasanHeaderCyan)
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
                                    UlasanHeaderOverlayTop.copy(alpha = 0.78f),
                                    UlasanHeaderCyan.copy(alpha = 0.55f),
                                    UlasanHeaderOverlayTop.copy(alpha = 0.65f)
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 8.dp, end = 16.dp, top = 8.dp, bottom = 18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onNavigateBack) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Kembali",
                                    tint = Color.White
                                )
                            }
                            Text(
                                text = "Ulasan & Rating",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        IconButton(onClick = { viewModel.refreshAll() }) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = "Muat ulang ulasan",
                                tint = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = { viewModel.onSearchQueryChange(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp),
                        placeholder = {
                            Text(
                                "Cari komentar atau nama pelanggan...",
                                color = Color.Gray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = UlasanHeaderCyan)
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
                            cursorColor = UlasanHeaderCyan
                        )
                    )
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                containerColor = UlasanHeaderCyan,
                contentColor = Color.White,
                onClick = { showCreateDialog = true },
                icon = { Icon(Icons.Default.RateReview, contentDescription = null) },
                text = { Text("Tulis Ulasan", fontWeight = FontWeight.SemiBold) }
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

            // Ringkasan Rata-Rata Rating
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, Color(0xFFB3E4EC).copy(alpha = 0.85f)),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Rata-Rata Rating Layanan",
                            style = MaterialTheme.typography.labelMedium,
                            color = UlasanDeepTealText.copy(alpha = 0.72f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFF59E0B),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = String.format(Locale.US, "%.1f / 5.0", averageRating),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = UlasanDeepTealText
                            )
                        }
                    }

                    Surface(
                        color = Color(0xFFFFF4D6),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = "${uiState.reviews.size} Ulasan",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF92400E),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Filter Bintang 1-5
            val starOptions = listOf<Int?>(null, 5, 4, 3, 2, 1)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                items(starOptions) { star ->
                    val label = if (star == null) "Semua" else "$star ★"
                    val isSelected = uiState.selectedRatingFilter == star
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.onRatingFilterChange(star) },
                        label = {
                            Text(
                                label,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White,
                            selectedContainerColor = Color(0xFFD9F3F7),
                            selectedLabelColor = UlasanDeepTealText
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = Color(0xFFDCE9EC),
                            selectedBorderColor = UlasanHeaderCyan
                        )
                    )
                }
            }

            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = UlasanHeaderCyan)
                    }
                }

                uiState.reviews.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color(0xFFE3EEF1))
                        ) {
                            Text(
                                text = "Belum ada ulasan yang ditampilkan.",
                                style = MaterialTheme.typography.bodyMedium,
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
                        items(uiState.reviews, key = { it.idUlasan }) { review ->
                            val isOwner = review.idPelanggan == currentUserId
                            UlasanCard(
                                review = review,
                                isOwner = isOwner,
                                onEdit = { editingReview = review },
                                onDelete = { deletingReview = review }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UlasanCard(
    review: ReviewDto,
    isOwner: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val namaPelanggan = review.pelanggan?.nama ?: "Pelanggan #${review.idPelanggan}"
    val initial = namaPelanggan.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFDCE9EC)),
        shadowElevation = 3.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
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
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFD9F3F7)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initial,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = UlasanHeaderOverlayTop
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = namaPelanggan,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = UlasanDeepTealText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val paketInfo = review.pesanan?.paket?.namaPaket
                        val kodeInfo = review.pesanan?.kodePesanan
                        if (paketInfo != null || kodeInfo != null) {
                            Text(
                                text = listOfNotNull(paketInfo, kodeInfo).joinToString(" • "),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                StarRatingBar(rating = review.rating, onRatingSelected = null)
            }

            if (!review.komentar.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = review.komentar,
                    style = MaterialTheme.typography.bodyMedium,
                    color = UlasanDeepTealText.copy(alpha = 0.88f)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = FormatUtils.formatTanggal(review.createdAt),
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )

            if (isOwner) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color(0xFFEAF2F4))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onEdit,
                        colors = ButtonDefaults.textButtonColors(contentColor = UlasanHeaderCyan)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit", fontWeight = FontWeight.SemiBold)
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
}

@Composable
private fun StarRatingBar(
    rating: Int,
    onRatingSelected: ((Int) -> Unit)?
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        for (i in 1..5) {
            val filled = i <= rating
            val icon = if (filled) Icons.Default.Star else Icons.Outlined.StarBorder
            val tint = if (filled) Color(0xFFF59E0B) else Color(0xFFB0BEC5)

            if (onRatingSelected != null) {
                IconButton(
                    onClick = { onRatingSelected(i) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(imageVector = icon, contentDescription = "$i Bintang", tint = tint)
                }
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TambahUlasanDialog(
    eligibleOrders: List<OrderDto>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (idPesanan: Int, rating: Int, komentar: String) -> Unit
) {
    var selectedOrder by remember(eligibleOrders) { mutableStateOf(eligibleOrders.firstOrNull()) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var rating by remember { mutableIntStateOf(5) }
    var komentar by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val komentarError = InputValidator.validateKomentarUlasan(komentar)
    val showKomentarError = komentar.isNotEmpty() && komentarError != null

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = { Text("Tulis Ulasan Pesanan", fontWeight = FontWeight.SemiBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (eligibleOrders.isEmpty()) {
                    Text(
                        text = "Belum ada pesanan berstatus Selesai yang dapat diulas (maksimal 1 ulasan per pesanan Selesai).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text("Pilih Pesanan Selesai", style = MaterialTheme.typography.labelMedium)
                    ExposedDropdownMenuBox(
                        expanded = dropdownExpanded,
                        onExpandedChange = { dropdownExpanded = !dropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedOrder?.let {
                                "${it.kodePesanan} — ${it.paket?.namaPaket ?: "Paket"}"
                            } ?: "Pilih pesanan",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded)
                            },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false }
                        ) {
                            eligibleOrders.forEach { order ->
                                DropdownMenuItem(
                                    text = {
                                        Text("${order.kodePesanan} — ${order.paket?.namaPaket ?: "Paket"}")
                                    },
                                    onClick = {
                                        selectedOrder = order
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Text("Rating (1–5 Bintang)", style = MaterialTheme.typography.labelMedium)
                    StarRatingBar(rating = rating, onRatingSelected = { rating = it })

                    OutlinedTextField(
                        value = komentar,
                        onValueChange = {
                            if (it.length <= 300) {
                                komentar = it
                                errorText = null
                            }
                        },
                        label = { Text("Komentar Ulasan") },
                        isError = showKomentarError,
                        supportingText = {
                            if (showKomentarError) Text(komentarError!!)
                        },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            if (eligibleOrders.isNotEmpty()) {
                Button(
                    enabled = !isSubmitting && !showKomentarError,
                    colors = ButtonDefaults.buttonColors(containerColor = UlasanHeaderCyan),
                    onClick = {
                        val order = selectedOrder
                        when {
                            order == null -> errorText = "Silakan pilih pesanan terlebih dahulu."
                            komentarError != null -> errorText = komentarError
                            else -> onSubmit(order.idPesanan, rating, komentar.trim())
                        }
                    }
                ) {
                    Text(if (isSubmitting) "Mengirim..." else "Kirim")
                }
            }
        },
        dismissButton = {
            TextButton(enabled = !isSubmitting, onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}

@Composable
private fun EditUlasanDialog(
    review: ReviewDto,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (rating: Int, komentar: String) -> Unit
) {
    var rating by remember(review) { mutableIntStateOf(review.rating) }
    var komentar by remember(review) { mutableStateOf(review.komentar ?: "") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val komentarError = InputValidator.validateKomentarUlasan(komentar)
    val showKomentarError = komentar.isNotEmpty() && komentarError != null

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = { Text("Edit Ulasan", fontWeight = FontWeight.SemiBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Text("Rating (1–5 Bintang)", style = MaterialTheme.typography.labelMedium)
                StarRatingBar(rating = rating, onRatingSelected = { rating = it })

                OutlinedTextField(
                    value = komentar,
                    onValueChange = {
                        if (it.length <= 300) {
                            komentar = it
                            errorText = null
                        }
                    },
                    label = { Text("Komentar Ulasan") },
                    isError = showKomentarError,
                    supportingText = {
                        if (showKomentarError) Text(komentarError!!)
                    },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting && !showKomentarError,
                colors = ButtonDefaults.buttonColors(containerColor = UlasanHeaderCyan),
                onClick = {
                    if (komentarError != null) {
                        errorText = komentarError
                    } else {
                        onSave(rating, komentar.trim())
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