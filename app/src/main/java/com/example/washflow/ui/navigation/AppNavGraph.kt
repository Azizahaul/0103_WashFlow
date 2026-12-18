package com.example.washflow.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.washflow.data.local.UserSession
import com.example.washflow.ui.screens.AuthViewModel
import com.example.washflow.ui.screens.LoginScreen
import com.example.washflow.ui.screens.RegisterScreen
import com.example.washflow.ui.screens.pelanggan.PelangganMainScreen
import com.example.washflow.ui.screens.admin.AdminMainScreen
object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val ADMIN_HOME = "admin_home"
    const val CUSTOMER_HOME = "customer_home"
}

@Composable
fun AppNavGraph(
    authViewModel: AuthViewModel = viewModel()
) {
    val session by authViewModel.session.collectAsStateWithLifecycle()
    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()

    // Tampilkan loading singkat saat DataStore membaca sesi
    if (session == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val currentSession = session!!
    val navController = rememberNavController()

    val initialDestination = remember {
        when {
            !currentSession.isLoggedIn -> Routes.LOGIN
            currentSession.peran.equals("Admin", ignoreCase = true) -> Routes.ADMIN_HOME
            else -> Routes.CUSTOMER_HOME
        }
    }

    // Reaktif memindahkan rute saat login / logout terjadi
    LaunchedEffect(currentSession.isLoggedIn, currentSession.peran) {
        val currentRoute = navController.currentDestination?.route
        if (currentSession.isLoggedIn) {
            val targetRoute = if (currentSession.peran.equals("Admin", ignoreCase = true)) {
                Routes.ADMIN_HOME
            } else {
                Routes.CUSTOMER_HOME
            }
            if (currentRoute != targetRoute) {
                navController.navigate(targetRoute) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        } else {
            if (currentRoute != Routes.LOGIN && currentRoute != Routes.REGISTER) {
                navController.navigate(Routes.LOGIN) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = initialDestination
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                uiState = authUiState,
                onLoginClick = { email, password ->
                    authViewModel.login(email, password)
                },
                onNavigateToRegister = {
                    navController.navigate(Routes.REGISTER)
                },
                onClearMessages = {
                    authViewModel.clearMessages()
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                uiState = authUiState,
                onRegisterClick = { nama, email, noHp, password, confirmPassword ->
                    authViewModel.register(nama, email, noHp, password, confirmPassword) {
                        navController.popBackStack()
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                },
                onClearMessages = {
                    authViewModel.clearMessages()
                }
            )
        }

        composable(Routes.ADMIN_HOME) {
            AdminMainScreen(
                session = currentSession,
                onLogout = { authViewModel.logout() }
            )
        }

        composable(Routes.CUSTOMER_HOME) {
            PelangganMainScreen(
                session = currentSession,
                onLogout = { authViewModel.logout() }
            )
        }
    }
}

@Composable
private fun RolePlaceholderScreen(
    title: String,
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
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text("Halo, ${session.nama}", style = MaterialTheme.typography.titleMedium)
        Text("Email: ${session.email}", style = MaterialTheme.typography.bodyMedium)
        Text("Peran: ${session.peran}", style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedButton(onClick = { showLogoutDialog = true }) {
            Text("Keluar (Logout)")
        }
    }
}