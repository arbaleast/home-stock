package com.homestock.feature.shopping.ui.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.homestock.feature.shopping.ui.screens.shopping.ShoppingListScreen

const val SHOPPING_LIST_ROUTE = "shopping_list"

fun NavGraphBuilder.registerShoppingRoutes(navController: NavHostController) {
    composable(SHOPPING_LIST_ROUTE) {
        ShoppingListScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
}
