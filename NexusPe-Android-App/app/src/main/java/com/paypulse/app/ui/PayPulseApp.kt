package com.paypulse.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.paypulse.app.ui.screens.BalanceScreen
import com.paypulse.app.ui.screens.HistoryScreen
import com.paypulse.app.ui.screens.HomeScreen
import com.paypulse.app.ui.screens.LockScreen
import com.paypulse.app.ui.screens.PayScreen
import com.paypulse.app.ui.screens.ScanPayScreen

private enum class Dest(val route: String, val label: String, val icon: ImageVector) {
    HOME("home", "Home", Icons.Rounded.Home),
    SCAN("scan", "Scan & Pay", Icons.Rounded.QrCodeScanner),
    HISTORY("history", "History", Icons.Rounded.History),
    ACCOUNTS("accounts", "Accounts", Icons.Rounded.AccountBalance)
}

@Composable
fun PayPulseApp(viewModel: BankingViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    if (!uiState.isUnlocked) {
        LockScreen(
            errorMessage = uiState.lockError,
            onPinComplete = viewModel::unlockWithPin,
            onBiometricUnlock = viewModel::unlockWithBiometric
        )
        return
    }

    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBottomBar = currentRoute in Dest.entries.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    Dest.entries.forEach { dest ->
                        NavigationBarItem(
                            selected = currentRoute == dest.route,
                            onClick = {
                                navController.navigate(dest.route) {
                                    popUpTo(Dest.HOME.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                            label = { Text(dest.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Dest.HOME.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Dest.HOME.route) {
                HomeScreen(
                    uiState = uiState,
                    onLockApp = viewModel::lockApp,
                    onNavigateToPay = { name, upi, amt, note, type ->
                        viewModel.preparePayment(name, upi, amt, note, type)
                        navController.navigate("pay")
                    },
                    onNavigateToScan = { navController.navigate(Dest.SCAN.route) },
                    onNavigateToBalance = { navController.navigate(Dest.ACCOUNTS.route) },
                    onNavigateToHistory = { navController.navigate(Dest.HISTORY.route) },
                    onToggleMandate = viewModel::toggleMandate
                )
            }
            composable(Dest.SCAN.route) {
                ScanPayScreen(
                    onQrScanned = { name, upi, amt, note, type ->
                        viewModel.preparePayment(name, upi, amt, note, type)
                        navController.navigate("pay")
                    }
                )
            }
            composable(Dest.HISTORY.route) {
                HistoryScreen(
                    uiState = uiState,
                    onSelectFilter = viewModel::setHistoryFilter,
                    onSearchChange = viewModel::setHistorySearch
                )
            }
            composable(Dest.ACCOUNTS.route) {
                BalanceScreen(
                    uiState = uiState,
                    onRevealBalance = viewModel::revealBalance,
                    onClearError = viewModel::clearBalanceError,
                    onSetPrimary = viewModel::setPrimaryAccount
                )
            }
            composable("pay") {
                PayScreen(
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onDraftChange = viewModel::updateDraft,
                    onValidateForPin = viewModel::validateDraftForPin,
                    onSubmitWithPin = viewModel::submitPaymentWithPin,
                    onDoneReceipt = {
                        viewModel.clearReceipt()
                        navController.popBackStack(Dest.HOME.route, inclusive = false)
                    }
                )
            }
        }
    }
}
