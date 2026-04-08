package com.rebuildingminds.mandalaflow.ui.navigation

import androidx.compose.animation.*
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rebuildingminds.mandalaflow.ui.screens.*

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Gallery : Screen("gallery")
    data object Coloring : Screen("coloring/{index}") {
        fun createRoute(index: Int) = "coloring/$index"
    }
    data object Drawing : Screen("drawing")
}

@Composable
fun MandalaFlowApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        enterTransition = { fadeIn() + slideInHorizontally { it / 4 } },
        exitTransition = { fadeOut() + slideOutHorizontally { -it / 4 } },
        popEnterTransition = { fadeIn() + slideInHorizontally { -it / 4 } },
        popExitTransition = { fadeOut() + slideOutHorizontally { it / 4 } }
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToGallery = { navController.navigate(Screen.Gallery.route) },
                onNavigateToDrawing = { navController.navigate(Screen.Drawing.route) }
            )
        }

        composable(Screen.Gallery.route) {
            GalleryScreen(
                onBack = { navController.popBackStack() },
                onSelectMandala = { index ->
                    navController.navigate(Screen.Coloring.createRoute(index))
                }
            )
        }

        composable(
            route = Screen.Coloring.route,
            arguments = listOf(navArgument("index") { type = NavType.IntType })
        ) { backStackEntry ->
            val index = backStackEntry.arguments?.getInt("index") ?: 0
            ColoringScreen(
                mandalaIndex = index,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Drawing.route) {
            DrawingScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
