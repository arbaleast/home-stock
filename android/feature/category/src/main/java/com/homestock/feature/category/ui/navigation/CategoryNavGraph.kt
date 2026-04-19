package com.homestock.feature.category.ui.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.homestock.feature.category.ui.screens.category.CategoryScreen

const val CATEGORY_ROUTE = "category"

fun NavGraphBuilder.registerCategoryRoutes(navController: NavHostController) {
    composable(CATEGORY_ROUTE) {
        CategoryScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
}
