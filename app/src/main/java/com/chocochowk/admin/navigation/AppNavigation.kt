package com.chocochowk.admin.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.chocochowk.admin.ui.screens.DashboardScreen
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
    const val Inventory = "inventory"
    const val Shopping = "shopping"
    const val Reports = "reports"

    val destinations = listOf(
        AppDestination(Dashboard, "Home", "Open Home", Icons.Outlined.Home),
        AppDestination(Events, "Events", "Open Events", Icons.Outlined.EventNote),
        AppDestination(Inventory, "Stock", "Open Inventory", Icons.Outlined.Inventory2),
        AppDestination(Shopping, "Lists", "Open Shopping Lists", Icons.Outlined.ShoppingCart),
        AppDestination(Reports, "Reports", "Open Reports", Icons.Outlined.Assessment)
    )
}

@Composable
fun CCAdminApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                AppRoutes.destinations.forEach { destination ->
                    val selected = currentRoute == destination.route

                    NavigationBarItem(
                        selected = selected,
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
                        label = {
                            Text(
                                text = destination.label,
                                maxLines = 1
                            )
                        },
                        alwaysShowLabel = true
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
                    onOpenEvents = { navController.navigate(AppRoutes.Events) },
                    onOpenInventory = { navController.navigate(AppRoutes.Inventory) },
                    onOpenShopping = { navController.navigate(AppRoutes.Shopping) },
                    onOpenReports = { navController.navigate(AppRoutes.Reports) }
                )
            }
            composable(AppRoutes.Events) { EventsScreen() }
            composable(AppRoutes.Inventory) { InventoryScreen() }
            composable(AppRoutes.Shopping) { ShoppingScreen() }
            composable(AppRoutes.Reports) { ReportsScreen() }
        }
    }
}
