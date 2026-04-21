package com.smkn7smg.sijainventory.feature.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.*
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.smkn7smg.sijainventory.feature.auth.LoginScreen
import com.smkn7smg.sijainventory.feature.detail.ItemDetailScreen
import com.smkn7smg.sijainventory.feature.detail.LoanDetailScreen
import com.smkn7smg.sijainventory.feature.home.HomeScreen
import com.smkn7smg.sijainventory.feature.loan.LoanScreen
import com.smkn7smg.sijainventory.feature.notification.NotificationScreen
import com.smkn7smg.sijainventory.feature.profile.ProfileScreen

sealed class Screen(val route: String) {
    data object Login        : Screen("login")
    data object Home         : Screen("home")
    data object Inventory    : Screen("inventory")
    data object Profile      : Screen("profile")
    data object Notification : Screen("notification")
    data object ItemDetail   : Screen("item_detail/{itemId}") {
        fun createRoute(itemId: String) = "item_detail/$itemId"
    }
    data object BorrowForm   : Screen("borrow_form/{itemId}") {
        fun createRoute(itemId: String) = "borrow_form/$itemId"
    }
    data object LoanDetail   : Screen("loan_detail/{loanId}") {
        fun createRoute(loanId: String) = "loan_detail/$loanId"
    }
}

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Home,      "Beranda",    Icons.Filled.Home,       Icons.Outlined.Home),
    BottomNavItem(Screen.Inventory, "Pinjamanku", Icons.Filled.Inventory2, Icons.Outlined.Inventory2),
    BottomNavItem(Screen.Profile,   "Profil",     Icons.Filled.Person,     Icons.Outlined.Person),
)

private val bottomBarRoutes = bottomNavItems.map { it.screen.route }


@Composable
fun MainScaffold(navController: NavHostController) {
    val navBackStackEntry  by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar      = currentDestination?.route in bottomBarRoutes

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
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
                                    restoreState    = true
                                }
                            },
                            icon = {
                                Icon(
                                    if (isSelected) item.selectedIcon else item.unselectedIcon,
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

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController    = navController,
        startDestination = Screen.Login.route,
        modifier         = modifier,
        enterTransition     = { fadeIn(tween(220)) + slideInHorizontally { it / 6 } },
        exitTransition      = { fadeOut(tween(180)) },
        popEnterTransition  = { fadeIn(tween(220)) + slideInHorizontally { -it / 6 } },
        popExitTransition   = { fadeOut(tween(180)) }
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
                onSearchClick = { /* TODO: SearchScreen */ },
                onItemClick   = { itemId ->
                    navController.navigate(Screen.ItemDetail.createRoute(itemId))
                },
                onBorrowClick = { itemId ->
                    navController.navigate(Screen.BorrowForm.createRoute(itemId))
                },
                onLanjutPinjam = { item, _ ->
                    navController.navigate(Screen.BorrowForm.createRoute(item.id))
                },
                onLihatDetail = { /* TODO: TermsScreen */ }
            )
        }

        composable(
            route     = Screen.ItemDetail.route,
            arguments = listOf(navArgument("itemId") { type = NavType.StringType })
        ) { backStack ->
            val itemId = backStack.arguments?.getString("itemId") ?: return@composable
            ItemDetailScreen(
                itemId      = itemId,
                onBackClick = { navController.popBackStack() },
                onBorrowClick = { id ->
                    navController.navigate(Screen.BorrowForm.createRoute(id))
                },
                onHelpClick = { /* TODO */ }
            )
        }

        composable(
            route     = Screen.BorrowForm.route,
            arguments = listOf(navArgument("itemId") { type = NavType.StringType })
        ) { backStack ->
            val itemId = backStack.arguments?.getString("itemId") ?: return@composable
            // TODO: BorrowFormScreen(itemId = itemId, ...)
            androidx.compose.material3.Text("Form Peminjaman — itemId: $itemId")
        }

        composable(Screen.Inventory.route) {
            LoanScreen(
                onBackPressed = { navController.popBackStack() },
                onItemClick   = { itemId ->
                    navController.navigate(Screen.ItemDetail.createRoute(itemId))
                },
                onExtendLoan  = { /* TODO */ },
                onReturnLoan  = { /* TODO */ },
                onBrowseClick = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState    = true
                    }
                },
                onSeeDetail = { loanId ->
                    navController.navigate(Screen.LoanDetail.createRoute(loanId))
                }
            )
        }

        composable(
            route     = Screen.LoanDetail.route,
            arguments = listOf(navArgument("loanId") { type = NavType.StringType })
        ) { backStack ->
            val loanId = backStack.arguments?.getString("loanId") ?: return@composable
            LoanDetailScreen(
                loanId        = loanId,
                onBackClick   = { navController.popBackStack() },
                onHelpClick   = { /* TODO */ },
                onBorrowAgain = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState    = true
                    }
                },
                onReapply = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState    = true
                    }
                },
                onScanQR = { /* TODO: QR Scanner Screen */ }
            )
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