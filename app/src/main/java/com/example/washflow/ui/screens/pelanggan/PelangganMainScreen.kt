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
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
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
}

@Composable
fun PelangganMainScreen(
    session: UserSession,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedPackageHint by remember { mutableStateOf<String?>(null) }

    val tabs = listOf(
        PelangganTabItem(PelangganRoutes.BERANDA, "Beranda", Icons.Default.Home),
        PelangganTabItem(PelangganRoutes.ALAMAT, "Alamat", Icons.Default.LocationOn),
        PelangganTabItem(PelangganRoutes.PESANAN, "Pesanan", Icons.Default.ReceiptLong),
        PelangganTabItem(PelangganRoutes.PROFIL, "Profil", Icons.Default.Person)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    LaunchedEffect(selectedPackageHint) {
        selectedPackageHint?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            selectedPackageHint = null
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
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
                        // Di Tahap 3C akan diarahkan langsung ke halaman Buat Pesanan
                        selectedPackageHint = "Paket \"${paket.namaPaket}\" dipilih. Form Buat Pesanan aktif di Tahap 3C."
                    }
                )
            }

            composable(PelangganRoutes.ALAMAT) {
                AlamatScreen()
            }

            composable(PelangganRoutes.PESANAN) {
                PelangganTabPlaceholder(
                    title = "Riwayat & Pesanan",
                    subtitle = "Form Buat Pesanan, Upload Bukti Bayar, Lacak Status & Struk Online akan dipasang di Tahap 3C."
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
private fun PelangganTabPlaceholder(
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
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