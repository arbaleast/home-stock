package com.homestock.feature.history.ui.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.homestock.feature.history.ui.screens.history.HistoryScreen

const val HISTORY_ROUTE = "history"

fun NavGraphBuilder.registerHistoryRoutes(navController: NavHostController) {
    composable(HISTORY_ROUTE) {
        HistoryScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
}
