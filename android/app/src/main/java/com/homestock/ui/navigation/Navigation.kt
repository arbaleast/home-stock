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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.homestock.R
import com.homestock.feature.additem.ui.navigation.registerAddItemRoutes
import com.homestock.feature.category.ui.navigation.registerCategoryRoutes
import com.homestock.feature.forecast.ui.navigation.registerForecastRoutes
import com.homestock.feature.history.ui.navigation.registerHistoryRoutes
import com.homestock.feature.inventory.ui.navigation.registerInventoryRoutes
import com.homestock.feature.scan.ui.navigation.registerScanRoutes
import com.homestock.feature.settings.ui.navigation.registerSettingsRoutes
import com.homestock.feature.shopping.ui.navigation.registerShoppingRoutes
import com.homestock.feature.stats.ui.navigation.registerStatsRoutes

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
    Screen.Settings,
)

@Composable
fun HomeStockNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Inventory.route,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        builder = {
            // Bottom nav screens
            registerInventoryRoutes(navController)
            registerScanRoutes(navController)
            registerForecastRoutes(navController)
            registerAddItemRoutes(navController)
            registerSettingsRoutes(navController)

            // Sub-screens (no bottom nav entry)
            registerCategoryRoutes(navController)
            registerHistoryRoutes(navController)
            registerStatsRoutes(navController)
            registerShoppingRoutes(navController)
        }
    )
}

@Composable
fun HomeStockNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomNavItems.forEach { screen ->
                    val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.route) },
                        label = { Text(stringResource(screen.titleResId)) },
                        selected = selected,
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
        HomeStockNavHost(
            modifier = Modifier.padding(innerPadding),
            navController = navController,
        )
    }
}
