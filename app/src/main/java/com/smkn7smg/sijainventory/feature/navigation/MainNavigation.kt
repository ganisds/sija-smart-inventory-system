package com.smkn7smg.sijainventory.feature.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.smkn7smg.sijainventory.feature.auth.LoginScreen
import com.smkn7smg.sijainventory.feature.home.HomeScreen
import com.smkn7smg.sijainventory.feature.notification.NotificationScreen
import com.smkn7smg.sijainventory.feature.profile.ProfileScreen

// ─── Route constants ──────────────────────────────────────────────────────────

sealed class Screen(val route: String) {
    data object Login        : Screen("login")
    data object Home         : Screen("home")
    data object Inventory    : Screen("inventory")
    data object History      : Screen("history")
    data object Profile      : Screen("profile")
    data object Notification : Screen("notification")
}

// ─── Bottom nav items ─────────────────────────────────────────────────────────

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Home,      "Beranda",   Icons.Filled.Home,    Icons.Outlined.Home),
    BottomNavItem(Screen.Inventory, "Inventaris",Icons.Filled.Inventory2, Icons.Outlined.Inventory2),
    BottomNavItem(Screen.History,   "Riwayat",   Icons.Filled.History, Icons.Outlined.History),
    BottomNavItem(Screen.Profile,   "Profil",    Icons.Filled.Person,  Icons.Outlined.Person),
)

// ─── Main scaffold with bottom nav ───────────────────────────────────────────

@Composable
fun MainScaffold(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val screensWithBottomBar = bottomNavItems.map { it.screen.route }
    val showBottomBar = currentDestination?.route in screensWithBottomBar

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val isSelected = currentDestination?.hierarchy
                            ?.any { it.route == item.screen.route } == true
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        AppNavHost(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

// ─── Nav host ────────────────────────────────────────────────────────────────

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route,
        modifier = modifier,
        enterTransition  = { fadeIn(animationSpec = tween(220)) + slideInHorizontally { it / 6 } },
        exitTransition   = { fadeOut(animationSpec = tween(180)) },
        popEnterTransition  = { fadeIn(animationSpec = tween(220)) + slideInHorizontally { -it / 6 } },
        popExitTransition   = { fadeOut(animationSpec = tween(180)) }
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onNotificationClick = {
                    navController.navigate(Screen.Notification.route)
                },
                onItemClick = { itemId ->
                    // navController.navigate(Screen.ItemDetail.createRoute(itemId))
                },
                onBorrowClick = { itemId ->
                    // navController.navigate(Screen.LoanForm.createRoute(itemId))
                }
            )
        }

        composable(Screen.Inventory.route) {
            // InventoryScreen()
            HomeScreen() // Placeholder — ganti dengan InventoryScreen
        }

        composable(Screen.History.route) {
            // HistoryScreen()
            Text("Riwayat Peminjaman — Coming Soon")
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Notification.route) {
            NotificationScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}