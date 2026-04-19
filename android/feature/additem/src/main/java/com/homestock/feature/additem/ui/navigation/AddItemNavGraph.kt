package com.homestock.feature.additem.ui.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.homestock.feature.additem.ui.screens.additem.AddItemScreen
import com.homestock.feature.additem.ui.screens.batchimport.BatchImportScreen

const val ADD_ITEM_ROUTE = "additem"
const val ADD_ITEM_PREVIEW_ROUTE = "additem/{barcode}/{name}/{brand}/{category}/{unit}/{expiryDays}"
const val BATCH_IMPORT_ROUTE = "batch_import"

fun NavGraphBuilder.registerAddItemRoutes(navController: NavHostController) {
    composable(ADD_ITEM_ROUTE) {
        AddItemScreen()
    }

    composable(
        route = ADD_ITEM_PREVIEW_ROUTE,
        arguments = listOf(
            navArgument("barcode") { type = androidx.navigation.NavType.StringType },
            navArgument("name") { type = androidx.navigation.NavType.StringType },
            navArgument("brand") { type = androidx.navigation.NavType.StringType },
            navArgument("category") { type = androidx.navigation.NavType.StringType },
            navArgument("unit") { type = androidx.navigation.NavType.StringType },
            navArgument("expiryDays") { type = androidx.navigation.NavType.IntType }
        )
    ) { backStackEntry ->
        AddItemScreen(
            preFillBarcode = backStackEntry.arguments?.getString("barcode") ?: "",
            preFillName = decodeUrl(backStackEntry.arguments?.getString("name") ?: ""),
            preFillBrand = decodeUrl(backStackEntry.arguments?.getString("brand") ?: "").takeIf { it.isNotBlank() },
            preFillCategory = decodeUrl(backStackEntry.arguments?.getString("category") ?: ""),
            preFillUnit = decodeUrl(backStackEntry.arguments?.getString("unit") ?: ""),
            preFillExpiryDays = backStackEntry.arguments?.getInt("expiryDays") ?: 0
        )
    }

    composable(BATCH_IMPORT_ROUTE) {
        BatchImportScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
}

private fun decodeUrl(value: String): String = try {
    java.net.URLDecoder.decode(value, "UTF-8")
} catch (e: Exception) { value }
