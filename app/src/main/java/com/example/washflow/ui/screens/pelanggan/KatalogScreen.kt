package com.example.washflow.ui.screens.pelanggan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.washflow.R
import com.example.washflow.data.model.PackageDto
import com.example.washflow.utils.FormatUtils
import kotlin.math.abs

private val HeaderCyan = Color(0xFF3FA3B4)
private val HeaderOverlayTop = Color(0xFF1F6E7D)
private val DeepTealText = Color(0xFF1A3C44)
private val ScreenBg = Color(0xFFF6FAFB)

private data class PackageVisualStyle(
    val borderColor: Color,
    val accent: Color,
    val imageRes: Int,
    val tag: String
)

private fun getPackageVisualStyle(namaPaket: String): PackageVisualStyle {
    val lower = namaPaket.lowercase()
    return when {
        lower.contains("express") || lower.contains("kilat") || lower.contains("cepat") ->
            PackageVisualStyle(
                borderColor = Color(0xFFFFD6B0),
                accent = Color(0xFFD97706),
                imageRes = R.drawable.paket_express,
                tag = "Express"
            )

        lower.contains("bed") || lower.contains("selimut") || lower.contains("sprei") || lower.contains("karpet") ->
            PackageVisualStyle(
                borderColor = Color(0xFFD8CEFC),
                accent = Color(0xFF7C3AED),
                imageRes = R.drawable.paket_bedcover,
                tag = "Bed & Home"
            )

        lower.contains("dry") || lower.contains("jas") || lower.contains("gaun") || lower.contains("premium") ->
            PackageVisualStyle(
                borderColor = Color(0xFFB8ECD4),
                accent = Color(0xFF059669),
                imageRes = R.drawable.paket_dryclean,
                tag = "Dry Clean"
            )

        lower.contains("setrika") || lower.contains("kiloan") || lower.contains("reguler") ->
            PackageVisualStyle(
                borderColor = Color(0xFFB3E4EC),
                accent = Color(0xFF28899B),
                imageRes = R.drawable.paket_reguler,
                tag = "Reguler"
            )

        else -> {
            val fallbacks = listOf(
                PackageVisualStyle(
                    borderColor = Color(0xFFB3E4EC),
                    accent = Color(0xFF28899B),
                    imageRes = R.drawable.paket_reguler,
                    tag = "Layanan"
                ),
                PackageVisualStyle(
                    borderColor = Color(0xFFFFD6B0),
                    accent = Color(0xFFD97706),
                    imageRes = R.drawable.paket_express,
                    tag = "Spesial"
                ),
                PackageVisualStyle(
                    borderColor = Color(0xFFD8CEFC),
                    accent = Color(0xFF7C3AED),
                    imageRes = R.drawable.paket_bedcover,
                    tag = "Favorit"
                ),
                PackageVisualStyle(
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

@Composable
fun KatalogScreen(
    namaPelanggan: String,
    onSelectPackageToOrder: (PackageDto) -> Unit,
    refreshTrigger: Int = 0,
    viewModel: KatalogViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val sapaan = if (namaPelanggan.isNotBlank()) "Halo, $namaPelanggan!" else "Halo!"

    LaunchedEffect(refreshTrigger) {
        if (refreshTrigger > 0) {
            viewModel.loadPackages()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
    ) {
        // 1. Header Toska + Background Mesin Cuci (BottomCenter) + Search Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(HeaderCyan)
        ) {
            Image(
                painter = painterResource(id = R.drawable.bg_laundry_pelanggan),
                contentDescription = "Latar Belakang WashFlow",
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
                                HeaderOverlayTop.copy(alpha = 0.72f),
                                HeaderCyan.copy(alpha = 0.30f),
                                HeaderOverlayTop.copy(alpha = 0.48f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 24.dp)
            ) {
                Text(
                    text = "Cucian beres tanpa ribet.",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "$sapaan Selamat datang di WashFlow. Klik, jemput, bersih, wangi—semuanya cukup dari genggamanmu.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.96f),
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(44.dp))

                // Pencarian Katalog Paket (FR-PKG-05)
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.onSearchQueryChange(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "Cari paket laundry...",
                            color = Color.Gray,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = HeaderCyan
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
                        cursorColor = HeaderCyan
                    )
                )
            }
        }

        // 2. Konten Scrollable (Layanan Kami)
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 18.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Layanan Kami",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = DeepTealText
                )
            }

            when {
                uiState.isLoading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = HeaderCyan)
                        }
                    }
                }

                uiState.errorMessage != null -> {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = uiState.errorMessage ?: "Terjadi kesalahan.",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { viewModel.loadPackages() },
                                colors = ButtonDefaults.buttonColors(containerColor = HeaderCyan)
                            ) {
                                Text("Coba Lagi")
                            }
                        }
                    }
                }

                uiState.packages.isEmpty() -> {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalLaundryService,
                                contentDescription = null,
                                modifier = Modifier.size(44.dp),
                                tint = HeaderCyan
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (uiState.searchQuery.isBlank()) {
                                    "Layanan belum tersedia saat ini."
                                } else {
                                    "Paket \"${uiState.searchQuery}\" tidak ditemukan."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray
                            )
                        }
                    }
                }

                else -> {
                    val rows = uiState.packages.chunked(2)
                    items(rows) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { paket ->
                                ServiceGridCard(
                                    paket = paket,
                                    onClick = { onSelectPackageToOrder(paket) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ServiceGridCard(
    paket: PackageDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visual = getPackageVisualStyle(paket.namaPaket)

    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, visual.borderColor.copy(alpha = 0.85f)),
        shadowElevation = 3.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Gambar Ilustrasi Paket + Badge Kategori
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
            ) {
                Image(
                    painter = painterResource(id = visual.imageRes),
                    contentDescription = paket.namaPaket,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                )

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.92f),
                    shadowElevation = 1.dp
                ) {
                    Text(
                        text = visual.tag,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = visual.accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Bagian Detail Paket
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text(
                    text = paket.namaPaket,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = DeepTealText,
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "${FormatUtils.formatRupiah(paket.harga)} / ${paket.satuan}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = visual.accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = paket.estimasiWaktu,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = onClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HeaderCyan,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Pesan",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}