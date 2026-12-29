package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.ui.graphics.vector.ImageVector

object Routes {
    const val AUTH = "auth"
    const val HOME = "home"
    const val WALLET = "wallet"
    const val REFER = "refer"
    const val PROFILE = "profile"
    const val MOBILE_RECHARGE = "mobile_recharge"
    const val DTH_RECHARGE = "dth_recharge"
    const val COMMISSION_CHART = "commission_chart"
    const val TRANSACTION_HISTORY = "transaction_history"
}

data class BottomNavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

val bottomNavDestinations = listOf(
    BottomNavDestination(
        route = Routes.HOME,
        label = "Home",
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
    ),
    BottomNavDestination(
        route = Routes.WALLET,
        label = "Wallet",
        selectedIcon = Icons.Rounded.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet,
    ),
    BottomNavDestination(
        route = Routes.REFER,
        label = "Refer",
        selectedIcon = Icons.Rounded.CardGiftcard,
        unselectedIcon = Icons.Outlined.CardGiftcard,
    ),
    BottomNavDestination(
        route = Routes.PROFILE,
        label = "Profile",
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person,
    ),
)
