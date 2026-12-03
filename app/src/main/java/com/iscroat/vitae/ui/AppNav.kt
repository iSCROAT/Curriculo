package com.iscroat.vitae.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.iscroat.vitae.ui.screens.HomeScreen
import com.iscroat.vitae.ui.screens.PreviewScreen
import com.iscroat.vitae.ui.screens.TemplatesScreen
import com.iscroat.vitae.ui.screens.WizardScreen

object Routes {
    const val HOME = "home"
    const val TEMPLATES = "templates"
    const val WIZARD = "wizard/{resumeId}"
    const val PREVIEW = "preview/{resumeId}"
    fun wizard(id: String) = "wizard/$id"
    fun preview(id: String) = "preview/$id"
}

@Composable
fun VitaeNavGraph() {
    val navController = rememberNavController()
    val motion = MaterialTheme.motionScheme

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        enterTransition = {
            slideInHorizontally(motion.defaultSpatialSpec()) { it / 5 } + fadeIn()
        },
        exitTransition = {
            slideOutHorizontally(motion.defaultSpatialSpec()) { -it / 5 } + fadeOut()
        },
        popEnterTransition = {
            slideInHorizontally(motion.defaultSpatialSpec()) { -it / 5 } + fadeIn()
        },
        popExitTransition = {
            slideOutHorizontally(motion.defaultSpatialSpec()) { it / 5 } + fadeOut()
        },
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onCreateClick = { navController.navigate(Routes.TEMPLATES) },
                onOpenResume = { id -> navController.navigate(Routes.preview(id)) },
            )
        }
        composable(Routes.TEMPLATES) {
            TemplatesScreen(
                onBack = { navController.popBackStack() },
                onTemplateChosen = { id ->
                    navController.navigate(Routes.wizard(id)) {
                        popUpTo(Routes.TEMPLATES) { inclusive = true }
                    }
                },
            )
        }
        composable(
            Routes.WIZARD,
            arguments = listOf(navArgument("resumeId") { type = NavType.StringType }),
        ) { entry ->
            val id = entry.arguments?.getString("resumeId").orEmpty()
            WizardScreen(
                resumeId = id,
                onBack = { navController.popBackStack() },
                onPreview = { navController.navigate(Routes.preview(id)) },
            )
        }
        composable(
            Routes.PREVIEW,
            arguments = listOf(navArgument("resumeId") { type = NavType.StringType }),
        ) { entry ->
            val id = entry.arguments?.getString("resumeId").orEmpty()
            PreviewScreen(
                resumeId = id,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Routes.wizard(id)) },
            )
        }
    }
}
