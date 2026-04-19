package com.homestock.feature.settings.ui.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.homestock.feature.settings.ui.screens.log.LogScreen
import com.homestock.feature.settings.ui.screens.settings.SettingsScreen

const val SETTINGS_ROUTE = "settings"
const val LOG_ROUTE = "log"

fun NavGraphBuilder.registerSettingsRoutes(navController: NavHostController) {
    composable(SETTINGS_ROUTE) {
        SettingsScreen(
            onNavigateToCategory = { navController.navigate("category") },
            onNavigateToStats = { navController.navigate("stats") },
            onNavigateToShoppingList = { navController.navigate("shopping_list") },
            onNavigateToBatchImport = { navController.navigate("batch_import") },
            onNavigateToLog = { navController.navigate(LOG_ROUTE) }
        )
    }
    composable(LOG_ROUTE) {
        LogScreen(onBack = { navController.popBackStack() })
    }
}
