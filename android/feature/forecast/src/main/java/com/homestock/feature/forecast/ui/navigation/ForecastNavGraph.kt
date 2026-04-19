package com.homestock.feature.forecast.ui.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.homestock.feature.forecast.ui.screens.forecast.ForecastScreen

const val FORECAST_ROUTE = "forecast"

fun NavGraphBuilder.registerForecastRoutes(navController: NavHostController) {
    composable(FORECAST_ROUTE) {
        ForecastScreen()
    }
}
