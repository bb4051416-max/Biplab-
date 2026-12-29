package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.ProcessingOverlayDialog
import com.example.ui.components.ReceiptSuccessDialog
import com.example.ui.navigation.Routes
import com.example.ui.navigation.bottomNavDestinations
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CommissionChartScreen
import com.example.ui.screens.DthRechargeScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MobileRechargeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReferEarnScreen
import com.example.ui.screens.TransactionHistoryScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.VoltBlueContainer
import com.example.ui.theme.VoltBluePrimary
import com.example.ui.theme.VoltPeTheme
import com.example.ui.theme.VoltPureWhite
import com.example.ui.theme.VoltTextSecondary
import com.example.viewmodel.VoltPeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.WHITE,
                android.graphics.Color.WHITE,
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.WHITE,
                android.graphics.Color.WHITE,
            ),
        )
        setContent {
            VoltPeTheme {
                VoltPeApp()
            }
        }
    }
}

@Composable
fun VoltPeApp(viewModel: VoltPeViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    if (!state.isReady) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(VoltPureWhite),
        )
        return
    }

    val topLevelRoutes = remember { bottomNavDestinations.map { it.route }.toSet() }
    val showBottomBar = state.isLoggedIn && currentRoute in topLevelRoutes

    val navigateToRoute: (String) -> Unit = { route ->
        if (route in topLevelRoutes) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        } else {
            navController.navigate(route) {
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = VoltPureWhite,
                    tonalElevation = 0.dp,
                    windowInsets = WindowInsets.navigationBars,
                ) {
                    bottomNavDestinations.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToRoute(dest.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.label,
                                )
                            },
                            label = {
                                Text(
                                    text = dest.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = VoltBluePrimary,
                                selectedTextColor = VoltBluePrimary,
                                indicatorColor = VoltBlueContainer,
                                unselectedIconColor = VoltTextSecondary,
                                unselectedTextColor = VoltTextSecondary,
                            ),
                            modifier = Modifier.testTag("bottom_nav_${dest.route}"),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        val startDestination = if (state.isLoggedIn) Routes.HOME else Routes.AUTH

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            NavHost(
                navController = navController,
                startDestination = startDestination,
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() },
            ) {
                composable(Routes.AUTH) {
                    AuthScreen(
                        onSendOtp = { name, mobile ->
                            viewModel.prepareOtp(name, mobile)
                        },
                        onLoginWithPassword = { mobile, password ->
                            viewModel.loginWithPassword(mobile, password) {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(Routes.AUTH) { inclusive = true }
                                }
                            }
                        },
                        onVerifyOtp = { otp ->
                            viewModel.verifyOtpAndLogin(otp) {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(Routes.AUTH) { inclusive = true }
                                }
                            }
                        },
                        onEmitMessage = viewModel::emitMessage,
                    )
                }

                composable(Routes.HOME) {
                    Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                        HomeScreen(
                            userProfile = state.userProfile,
                            transactions = state.transactions,
                            notifications = state.notifications,
                            unreadCount = state.unreadNotificationCount,
                            balanceHidden = state.balanceHidden,
                            onToggleBalanceVisibility = viewModel::toggleBalanceVisibility,
                            onNavigate = navigateToRoute,
                            onMarkNotificationsRead = viewModel::markAllNotificationsRead,
                        )
                    }
                }

                composable(Routes.WALLET) {
                    Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                        WalletScreen(
                            userProfile = state.userProfile,
                            transactions = state.transactions,
                            onAddMoney = viewModel::addMoney,
                            onEmitMessage = viewModel::emitMessage,
                        )
                    }
                }

                composable(Routes.REFER) {
                    Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                        ReferEarnScreen(
                            userProfile = state.userProfile,
                            referrals = state.referrals,
                            onEmitMessage = viewModel::emitMessage,
                        )
                    }
                }

                composable(Routes.PROFILE) {
                    Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                        ProfileScreen(
                            userProfile = state.userProfile,
                            onNavigate = navigateToRoute,
                            onUpdatePin = viewModel::updateTransactionPin,
                            onToggleNotifications = viewModel::toggleNotifications,
                            onLogout = {
                                viewModel.logout {
                                    navController.navigate(Routes.AUTH) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            },
                            onEmitMessage = viewModel::emitMessage,
                        )
                    }
                }

                composable(Routes.MOBILE_RECHARGE) {
                    Box(modifier = Modifier.fillMaxSize().background(Color.White).statusBarsPadding().navigationBarsPadding()) {
                        MobileRechargeScreen(
                            walletBalance = state.userProfile.walletBalance,
                            expectedPin = state.userProfile.transactionPin,
                            onBack = { navController.popBackStack() },
                            onConfirmRecharge = viewModel::executeMobileRecharge,
                            onEmitMessage = viewModel::emitMessage,
                        )
                    }
                }

                composable(Routes.DTH_RECHARGE) {
                    Box(modifier = Modifier.fillMaxSize().background(Color.White).statusBarsPadding().navigationBarsPadding()) {
                        DthRechargeScreen(
                            walletBalance = state.userProfile.walletBalance,
                            expectedPin = state.userProfile.transactionPin,
                            customerInfo = state.dthCustomerInfo,
                            isLookingUp = state.isLookingUpDth,
                            onBack = { navController.popBackStack() },
                            onLookupCustomer = viewModel::lookupDthCustomer,
                            onClearCustomer = viewModel::clearDthCustomerInfo,
                            onConfirmRecharge = viewModel::executeDthRecharge,
                            onEmitMessage = viewModel::emitMessage,
                        )
                    }
                }

                composable(Routes.COMMISSION_CHART) {
                    Box(modifier = Modifier.fillMaxSize().background(Color.White).statusBarsPadding().navigationBarsPadding()) {
                        CommissionChartScreen(
                            totalCommissionEarned = state.userProfile.totalCommission,
                            onBack = { navController.popBackStack() },
                        )
                    }
                }

                composable(Routes.TRANSACTION_HISTORY) {
                    Box(modifier = Modifier.fillMaxSize().background(Color.White).statusBarsPadding().navigationBarsPadding()) {
                        TransactionHistoryScreen(
                            transactions = state.transactions,
                            onBack = { navController.popBackStack() },
                        )
                    }
                }
            }
        }
    }

    if (state.isProcessingPayment) {
        ProcessingOverlayDialog()
    }

    state.activeReceipt?.let { receipt ->
        ReceiptSuccessDialog(
            receipt = receipt,
            onDismiss = viewModel::dismissReceipt,
        )
    }
}
