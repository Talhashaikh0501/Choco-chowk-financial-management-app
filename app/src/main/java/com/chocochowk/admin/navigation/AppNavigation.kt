package com.chocochowk.admin.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.chocochowk.admin.ui.CCAdminViewModel
import com.chocochowk.admin.ui.ChocoChowkAiViewModel
import com.chocochowk.admin.ui.screens.ChocoChowkAiScreen
import com.chocochowk.admin.ui.screens.DashboardScreen
import com.chocochowk.admin.ui.screens.EventDetailScreen
import com.chocochowk.admin.ui.screens.EventsScreen
import com.chocochowk.admin.ui.screens.InventoryScreen
import com.chocochowk.admin.ui.screens.ReportsScreen
import com.chocochowk.admin.ui.screens.ShoppingScreen

private data class AppDestination(
    val route: String,
    val label: String,
    val contentDescription: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private object AppRoutes {
    const val Dashboard = "dashboard"
    const val Events = "events"
    const val EventDetail = "event/{eventId}"
    const val Inventory = "inventory"
    const val Shopping = "shopping"
    const val Reports = "reports"
    const val Ai = "choco_chowk_ai"

    val destinations = listOf(
        AppDestination(Dashboard, "Home", "Open Home", Icons.Outlined.Home),
        AppDestination(Events, "Events", "Open Events", Icons.Outlined.EventNote),
        AppDestination(Inventory, "Stock", "Open Inventory", Icons.Outlined.Inventory2),
        AppDestination(Shopping, "Lists", "Open Shopping Lists", Icons.Outlined.ShoppingCart),
        AppDestination(Reports, "Reports", "Open Reports", Icons.Outlined.Assessment),
        AppDestination(Ai, "AI", "Open Choco Chowk AI", Icons.Outlined.AutoAwesome)
    )
}

@Composable
fun CCAdminApp(
    viewModel: CCAdminViewModel,
    aiViewModel: ChocoChowkAiViewModel,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val events by viewModel.events.collectAsStateWithLifecycle()
    val allDailyAccounts by viewModel.allDailyAccounts.collectAsStateWithLifecycle()
    val allExpenses by viewModel.allExpenses.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme

    Scaffold(
        containerColor = colors.background,
        bottomBar = {
            NavigationBar(
                containerColor = colors.surface,
                contentColor = colors.onSurface,
                tonalElevation = 8.dp
            ) {
                AppRoutes.destinations.forEach { destination ->
                    NavigationBarItem(
                        selected = currentRoute == destination.route,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = destination.icon,
                                contentDescription = destination.contentDescription
                            )
                        },
                        label = { Text(destination.label, maxLines = 1) },
                        alwaysShowLabel = true,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = colors.onPrimaryContainer,
                            selectedTextColor = colors.onSurface,
                            indicatorColor = colors.primaryContainer,
                            unselectedIconColor = colors.onSurfaceVariant,
                            unselectedTextColor = colors.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoutes.Dashboard,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppRoutes.Dashboard) {
                DashboardScreen(
                    eventCount = events.size,
                    activeEventCount = events.count { !it.isCompleted },
                    cashIncomePaise = allDailyAccounts.sumOf { it.cashSalesPaise },
                    upiIncomePaise = allDailyAccounts.sumOf { it.upiSalesPaise },
                    expenseTotalPaise = allExpenses.sumOf { it.amountPaise },
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme,
                    onOpenEvents = { navController.navigate(AppRoutes.Events) },
                    onOpenInventory = { navController.navigate(AppRoutes.Inventory) },
                    onOpenShopping = { navController.navigate(AppRoutes.Shopping) },
                    onOpenReports = { navController.navigate(AppRoutes.Reports) }
                )
            }
            composable(AppRoutes.Events) {
                EventsScreen(
                    viewModel = viewModel,
                    onOpenEvent = { eventId -> navController.navigate("event/$eventId") }
                )
            }
            composable(
                route = AppRoutes.EventDetail,
                arguments = listOf(navArgument("eventId") { type = NavType.StringType })
            ) { entry ->
                val eventId = entry.arguments?.getString("eventId").orEmpty()
                EventDetailScreen(
                    viewModel = viewModel,
                    eventId = eventId,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(AppRoutes.Inventory) { InventoryScreen(viewModel) }
            composable(AppRoutes.Shopping) { ShoppingScreen(viewModel) }
            composable(AppRoutes.Reports) { ReportsScreen(viewModel) }
            composable(AppRoutes.Ai) { ChocoChowkAiScreen(aiViewModel) }
        }
    }
}
