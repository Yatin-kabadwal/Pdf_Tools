package com.pdftools.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.pdftools.app.ui.screens.compress.CompressPdfScreen
import com.pdftools.app.ui.screens.history.HistoryScreen
import com.pdftools.app.ui.screens.home.HomeScreen
import com.pdftools.app.ui.screens.imagetopdf.ImageToPdfScreen
import com.pdftools.app.ui.screens.mergepdf.MergePdfScreen
import com.pdftools.app.ui.screens.onboarding.OnboardingScreen
import com.pdftools.app.ui.screens.pdfviewer.PdfViewerScreen
import com.pdftools.app.ui.screens.rotatepdf.RotatePdfScreen
import com.pdftools.app.ui.screens.scanner.ScannerScreen
import com.pdftools.app.ui.screens.splitpdf.SplitPdfScreen
import com.pdftools.app.ui.screens.tools.ToolsScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(NavRoutes.ONBOARDING) {
            OnboardingScreen(navController = navController)
        }
        composable(NavRoutes.HOME) {
            HomeScreen(navController = navController)
        }
        composable(NavRoutes.TOOLS) {
            ToolsScreen(navController = navController)
        }
        composable(NavRoutes.HISTORY) {
            HistoryScreen(navController = navController)
        }
        composable(NavRoutes.IMAGE_TO_PDF) {
            ImageToPdfScreen(navController = navController)
        }
        composable(NavRoutes.MERGE_PDF) {
            MergePdfScreen(navController = navController)
        }
        composable(NavRoutes.COMPRESS_PDF) {
            CompressPdfScreen(navController = navController)
        }
        composable(NavRoutes.SCANNER) {
            ScannerScreen(navController = navController)
        }
        composable(NavRoutes.SPLIT_PDF) {
            SplitPdfScreen(navController = navController)
        }
        composable(NavRoutes.ROTATE_PDF) {
            RotatePdfScreen(navController = navController)
        }
        composable(
            route = NavRoutes.PDF_VIEWER,
            arguments = listOf(navArgument("filePath") { type = NavType.StringType })
        ) { backStackEntry ->
            val encoded = backStackEntry.arguments?.getString("filePath") ?: ""
            val filePath = java.net.URLDecoder.decode(encoded, "UTF-8")
            PdfViewerScreen(navController = navController, filePath = filePath)
        }
    }
}