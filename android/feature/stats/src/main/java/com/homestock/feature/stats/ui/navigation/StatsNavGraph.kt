package com.homestock.feature.stats.ui.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.homestock.feature.stats.ui.screens.stats.StatsScreen

const val STATS_ROUTE = "stats"

fun NavGraphBuilder.registerStatsRoutes(navController: NavHostController) {
    composable(STATS_ROUTE) {
        StatsScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
}
