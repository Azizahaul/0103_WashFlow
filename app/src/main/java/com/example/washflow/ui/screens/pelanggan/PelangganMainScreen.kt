package com.example.washflow.ui.screens.pelanggan

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.washflow.data.local.UserSession

private data class PelangganTabItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private object PelangganRoutes {
    const val BERANDA = "pelanggan_beranda"
    const val ALAMAT = "pelanggan_alamat"
    const val PESANAN = "pelanggan_pesanan"
    const val PROFIL = "pelanggan_profil"
    const val ULASAN = "pelanggan_ulasan"
    const val BUAT_PESANAN = "pelanggan_buat_pesanan?packageId={packageId}"

    fun buatPesanan(packageId: Int? = null): String {
        return if (packageId != null) {
            "pelanggan_buat_pesanan?packageId=$packageId"
        } else {
            "pelanggan_buat_pesanan?packageId=-1"
        }
    }
}

@Composable
fun PelangganMainScreen(
    session: UserSession,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val pesananViewModel: PesananViewModel = viewModel()
    var berandaRefreshTrigger by remember { mutableIntStateOf(0) }

    val tabs = listOf(
        PelangganTabItem(PelangganRoutes.BERANDA, "Beranda", Icons.Default.Home),
        PelangganTabItem(PelangganRoutes.ALAMAT, "Alamat", Icons.Default.LocationOn),
        PelangganTabItem(PelangganRoutes.PESANAN, "Pesanan", Icons.AutoMirrored.Filled.ReceiptLong),
        PelangganTabItem(PelangganRoutes.PROFIL, "Profil", Icons.Default.Person)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = tabs.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                if (tab.route == PelangganRoutes.BERANDA) {
                                    berandaRefreshTrigger++
                                }
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = PelangganRoutes.BERANDA,
            // Hanya ambil padding bawah agar bagian atas menyatu penuh ke status bar
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            composable(PelangganRoutes.BERANDA) {
                KatalogScreen(
                    namaPelanggan = session.nama,
                    refreshTrigger = berandaRefreshTrigger,
                    onSelectPackageToOrder = { paket ->
                        navController.navigate(PelangganRoutes.buatPesanan(paket.idPaket))
                    }
                )
            }

            composable(PelangganRoutes.ALAMAT) {
                AlamatScreen()
            }

            composable(PelangganRoutes.PESANAN) {
                PesananScreen(
                    viewModel = pesananViewModel,
                    onCreateNewOrder = {
                        navController.navigate(PelangganRoutes.buatPesanan())
                    }
                )
            }

            composable(
                route = PelangganRoutes.BUAT_PESANAN,
                arguments = listOf(
                    navArgument("packageId") {
                        type = NavType.IntType
                        defaultValue = -1
                    }
                )
            ) { backStackEntry ->
                val rawId = backStackEntry.arguments?.getInt("packageId") ?: -1
                BuatPesananScreen(
                    preselectedPackageId = rawId.takeIf { it > 0 },
                    viewModel = pesananViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onGoToAlamat = {
                        navController.navigate(PelangganRoutes.ALAMAT) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                        }
                    },
                    onOrderCreated = {
                        navController.navigate(PelangganRoutes.PESANAN) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(PelangganRoutes.PROFIL) {
                ProfilPelangganScreen(
                    session = session,
                    onOpenReviews = {
                        navController.navigate(PelangganRoutes.ULASAN)
                    },
                    onLogout = onLogout
                )
            }

            composable(PelangganRoutes.ULASAN) {
                UlasanScreen(
                    currentUserId = 0,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}