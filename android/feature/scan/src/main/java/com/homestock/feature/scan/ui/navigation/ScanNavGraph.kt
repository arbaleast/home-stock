package com.homestock.feature.scan.ui.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.homestock.feature.scan.ui.screens.ocrcapture.OcrCaptureScreen
import com.homestock.feature.scan.ui.screens.scan.ScanScreen

const val SCAN_ROUTE = "scan"
const val OCR_CAPTURE_ROUTE = "ocr_capture"

fun NavGraphBuilder.registerScanRoutes(navController: NavHostController) {
    composable(SCAN_ROUTE) {
        ScanScreen(
            onNavigateToAddItem = { barcode, name, brand, category, unit, expiryDays ->
                navController.navigate(
                    buildString {
                        append("additem/")
                        append(java.net.URLEncoder.encode(barcode, "UTF-8")).append("/")
                        append(java.net.URLEncoder.encode(name, "UTF-8")).append("/")
                        append(java.net.URLEncoder.encode(brand ?: "", "UTF-8")).append("/")
                        append(java.net.URLEncoder.encode(category, "UTF-8")).append("/")
                        append(java.net.URLEncoder.encode(unit, "UTF-8")).append("/")
                        append(expiryDays)
                    }
                )
            },
            onNavigateToOcr = { navController.navigate(OCR_CAPTURE_ROUTE) }
        )
    }

    composable(OCR_CAPTURE_ROUTE) {
        OcrCaptureScreen(
            onNavigateToAddItem = { barcode, name, brand, category, unit, expiryDays ->
                navController.navigate(
                    buildString {
                        append("additem/")
                        append(java.net.URLEncoder.encode(barcode, "UTF-8")).append("/")
                        append(java.net.URLEncoder.encode(name, "UTF-8")).append("/")
                        append(java.net.URLEncoder.encode(brand ?: "", "UTF-8")).append("/")
                        append(java.net.URLEncoder.encode(category, "UTF-8")).append("/")
                        append(java.net.URLEncoder.encode(unit, "UTF-8")).append("/")
                        append(expiryDays)
                    }
                )
            },
            onNavigateBack = { navController.popBackStack() }
        )
    }
}
