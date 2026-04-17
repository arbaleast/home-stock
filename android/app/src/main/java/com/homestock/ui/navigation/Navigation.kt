package com.homestock.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.annotation.StringRes
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.homestock.ui.screens.additem.AddItemScreen
import com.homestock.ui.screens.batchimport.BatchImportScreen
import com.homestock.ui.screens.category.CategoryScreen
import com.homestock.ui.screens.forecast.ForecastScreen
import com.homestock.ui.screens.history.HistoryScreen
import com.homestock.ui.screens.inventory.InventoryScreen
import com.homestock.ui.screens.ocrcapture.OcrCaptureScreen
import com.homestock.ui.screens.scan.ScanScreen
import com.homestock.ui.screens.settings.SettingsScreen
import com.homestock.ui.screens.shopping.ShoppingListScreen
import com.homestock.R
import com.homestock.ui.screens.stats.StatsScreen

private const val SETTINGS_GRAPH = "settings_graph"

sealed class Screen(@StringRes val titleResId: Int, val route: String, val icon: ImageVector) {
    object Inventory : Screen(R.string.nav_inventory, "inventory", Icons.Default.Inventory)
    object Scan : Screen(R.string.nav_scan, "scan", Icons.Default.QrCodeScanner)
    object Forecast : Screen(R.string.nav_forecast, "forecast", Icons.Default.Timeline)
    object AddItem : Screen(R.string.nav_add_item, "additem", Icons.Default.Add)
    object Settings : Screen(R.string.nav_settings, "settings", Icons.Default.Home)
    object Category : Screen(R.string.nav_category, "category", Icons.Default.Inventory)
    object History : Screen(R.string.nav_history, "history", Icons.Default.Timeline)
    object Stats : Screen(R.string.nav_stats, "stats", Icons.Default.Timeline)
    object ShoppingList : Screen(R.string.nav_shopping_list, "shopping_list", Icons.Default.Inventory)
    object BatchImport : Screen(R.string.nav_batch_import, "batch_import", Icons.Default.Add)
}

object NavRoutes {
    const val ADD_ITEM = "additem"
    const val ADD_ITEM_PREVIEW = "additem/{barcode}/{name}/{brand}/{category}/{unit}/{expiryDays}"
    const val OCR_CAPTURE = "ocr_capture"

    fun addItemWithPreview(
        barcode: String,
        name: String,
        brand: String?,
        category: String,
        unit: String,
        expiryDays: Int
    ): String {
        return "additem/$barcode/${name.encodeUrl()}/${(brand ?: "").encodeUrl()}/${category.encodeUrl()}/${unit.encodeUrl()}/$expiryDays"
    }

    private fun String.encodeUrl(): String = java.net.URLEncoder.encode(this, "UTF-8")
}

private fun String.decodeUrl(): String = try {
    java.net.URLDecoder.decode(this, "UTF-8")
} catch (e: Exception) { this }

val bottomNavItems = listOf(
    Screen.Inventory,
    Screen.Scan,
    Screen.Forecast,
    Screen.AddItem,
    Screen.Settings
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeStockNavHost() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                bottomNavItems.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = stringResource(screen.titleResId)) },
                        label = { Text(stringResource(screen.titleResId)) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Inventory.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Inventory.route) { InventoryScreen(onNavigateToHistory = { navController.navigate(Screen.History.route) }) }
            composable(Screen.Scan.route) {
                ScanScreen(
                    onNavigateToAddItem = { barcode, name, brand, category, unit, expiryDays ->
                        navController.navigate(
                            NavRoutes.addItemWithPreview(barcode, name, brand, category, unit, expiryDays)
                        )
                    },
                    onNavigateToOcr = {
                        navController.navigate(NavRoutes.OCR_CAPTURE)
                    }
                )
            }
            composable(Screen.Forecast.route) { ForecastScreen() }
            composable(Screen.AddItem.route) { AddItemScreen() }
            composable(
                route = NavRoutes.ADD_ITEM_PREVIEW,
                arguments = listOf(
                    navArgument("barcode") { type = NavType.StringType },
                    navArgument("name") { type = NavType.StringType },
                    navArgument("brand") { type = NavType.StringType },
                    navArgument("category") { type = NavType.StringType },
                    navArgument("unit") { type = NavType.StringType },
                    navArgument("expiryDays") { type = NavType.IntType }
                )
            ) { backStackEntry ->
                AddItemScreen(
                    preFillBarcode = backStackEntry.arguments?.getString("barcode") ?: "",
                    preFillName = backStackEntry.arguments?.getString("name")?.decodeUrl() ?: "",
                    preFillBrand = backStackEntry.arguments?.getString("brand")?.decodeUrl()?.takeIf { it.isNotBlank() },
                    preFillCategory = backStackEntry.arguments?.getString("category")?.decodeUrl() ?: "",
                    preFillUnit = backStackEntry.arguments?.getString("unit")?.decodeUrl() ?: "",
                    preFillExpiryDays = backStackEntry.arguments?.getInt("expiryDays") ?: 0
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    onNavigateToCategory = {
                        navController.navigate(Screen.Category.route)
                    },
                    onNavigateToStats = {
                        navController.navigate(Screen.Stats.route)
                    },
                    onNavigateToShoppingList = {
                        navController.navigate(Screen.ShoppingList.route)
                    },
                    onNavigateToBatchImport = {
                        navController.navigate(Screen.BatchImport.route)
                    }
                )
            }
            composable(NavRoutes.OCR_CAPTURE) {
                OcrCaptureScreen(
                    onNavigateToAddItem = { barcode, name, brand, category, unit, expiryDays ->
                        navController.navigate(
                            NavRoutes.addItemWithPreview(barcode, name, brand, category, unit, expiryDays)
                        )
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Category.route) {
                CategoryScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.History.route) {
                HistoryScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Stats.route) {
                StatsScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.ShoppingList.route) {
                ShoppingListScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.BatchImport.route) {
                BatchImportScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
