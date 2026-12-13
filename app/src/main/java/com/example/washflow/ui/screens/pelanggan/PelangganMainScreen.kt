package com.example.washflow.ui.screens.pelanggan

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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

    val tabs = listOf(
        PelangganTabItem(PelangganRoutes.BERANDA, "Beranda", Icons.Default.Home),
        PelangganTabItem(PelangganRoutes.ALAMAT, "Alamat", Icons.Default.LocationOn),
        PelangganTabItem(PelangganRoutes.PESANAN, "Pesanan", Icons.Default.ReceiptLong),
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
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(PelangganRoutes.BERANDA) {
                KatalogScreen(
                    namaPelanggan = session.nama,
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
                PelangganProfilePlaceholder(
                    session = session,
                    onLogout = onLogout
                )
            }
        }
    }
}

@Composable
private fun PelangganProfilePlaceholder(
    session: UserSession,
    onLogout: () -> Unit
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Konfirmasi Logout") },
            text = { Text("Apakah Anda yakin ingin keluar dari akun WashFlow?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Profil Pelanggan",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text("Nama: ${session.nama}", style = MaterialTheme.typography.bodyLarge)
        Text("Email: ${session.email}", style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(20.dp))
        OutlinedButton(onClick = { showLogoutDialog = true }) {
            Text("Keluar (Logout)")
        }
    }
}