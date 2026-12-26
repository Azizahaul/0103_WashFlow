package com.example.washflow.ui.screens.admin

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.washflow.data.local.TokenManager
import com.example.washflow.data.local.UserSession
import com.example.washflow.data.remote.RetrofitClient
import com.example.washflow.data.repository.OrderRepository
import com.example.washflow.data.repository.PackageRepository
import com.example.washflow.data.repository.ProfileRepository
import com.example.washflow.data.repository.ReviewRepository

private enum class AdminTab(val label: String) {
    PESANAN("Pesanan"),
    PAKET("Paket"),
    ULASAN("Ulasan"),
    PELANGGAN("Pelanggan")
}

@Composable
fun AdminMainScreen(
    session: UserSession,
    onLogout: () -> Unit
) {
    val context = LocalContext.current.applicationContext
    val apiService = remember { RetrofitClient.getApiService(context) }
    val tokenManager = remember { TokenManager.getInstance(context) }

    val orderRepository = remember { OrderRepository(apiService) }
    val packageRepository = remember { PackageRepository(apiService) }
    val reviewRepository = remember { ReviewRepository(apiService) }
    val profileRepository = remember { ProfileRepository(apiService, tokenManager) }

    val pesananViewModel: AdminPesananViewModel = viewModel(
        factory = AdminPesananViewModelFactory(orderRepository)
    )
    val paketViewModel: AdminPaketViewModel = viewModel(
        factory = AdminPaketViewModelFactory(packageRepository)
    )
    val ulasanViewModel: AdminUlasanViewModel = viewModel(
        factory = AdminUlasanViewModelFactory(reviewRepository)
    )
    val pelangganViewModel: AdminPelangganViewModel = viewModel(
        factory = AdminPelangganViewModelFactory(profileRepository)
    )

    var selectedTab by remember { mutableStateOf(AdminTab.PESANAN) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val navItemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = AdminHeaderOverlayTop,
        selectedTextColor = AdminHeaderOverlayTop,
        indicatorColor = Color(0xFFD9F3F7),
        unselectedIconColor = Color(0xFF6B8288),
        unselectedTextColor = Color(0xFF6B8288)
    )

    Scaffold(
        containerColor = AdminScreenBg,
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 4.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == AdminTab.PESANAN,
                    onClick = { selectedTab = AdminTab.PESANAN },
                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = null) },
                    label = { Text(AdminTab.PESANAN.label) },
                    colors = navItemColors
                )
                NavigationBarItem(
                    selected = selectedTab == AdminTab.PAKET,
                    onClick = { selectedTab = AdminTab.PAKET },
                    icon = { Icon(Icons.Default.List, contentDescription = null) },
                    label = { Text(AdminTab.PAKET.label) },
                    colors = navItemColors
                )
                NavigationBarItem(
                    selected = selectedTab == AdminTab.ULASAN,
                    onClick = { selectedTab = AdminTab.ULASAN },
                    icon = { Icon(Icons.Default.Star, contentDescription = null) },
                    label = { Text(AdminTab.ULASAN.label) },
                    colors = navItemColors
                )
                NavigationBarItem(
                    selected = selectedTab == AdminTab.PELANGGAN,
                    onClick = { selectedTab = AdminTab.PELANGGAN },
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    label = { Text(AdminTab.PELANGGAN.label) },
                    colors = navItemColors
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { showLogoutDialog = true },
                    icon = { Icon(Icons.Default.ExitToApp, contentDescription = null) },
                    label = { Text("Keluar") },
                    colors = navItemColors
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when (selectedTab) {
                AdminTab.PESANAN -> AdminPesananScreen(
                    viewModel = pesananViewModel,
                    baseImageUrl = RetrofitClient.SERVER_HOST
                )
                AdminTab.PAKET -> AdminPaketScreen(
                    viewModel = paketViewModel
                )
                AdminTab.ULASAN -> AdminUlasanScreen(
                    viewModel = ulasanViewModel
                )
                AdminTab.PELANGGAN -> AdminPelangganScreen(
                    viewModel = pelangganViewModel
                )
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Konfirmasi Logout") },
            text = { Text("Keluar dari akun Admin (${session.nama})?") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Ya, Keluar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}