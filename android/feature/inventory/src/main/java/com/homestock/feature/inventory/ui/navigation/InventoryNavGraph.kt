package com.homestock.feature.inventory.ui.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.homestock.feature.inventory.ui.screens.inventory.InventoryScreen

/**
 * Route string for the inventory screen.
 * Must match the route used in [com.homestock.ui.navigation.Screen.Inventory].
 */
const val INVENTORY_ROUTE = "inventory"

fun NavGraphBuilder.registerInventoryRoutes(navController: NavHostController) {
    composable(INVENTORY_ROUTE) {
        InventoryScreen(
            onNavigateToHistory = { navController.navigate("history") }
        )
    }
}
