package com.example.smartstudy.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.smartstudy.ui.*
import com.example.smartstudy.viewmodel.FlashcardViewModel

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Home : Screen("home")
    object Subject : Screen("subject/{subjectName}") {
        fun createRoute(subjectName: String) = "subject/$subjectName"
    }
    object AddFlashcard : Screen("add_flashcard/{subjectName}") {
        fun createRoute(subjectName: String) = "add_flashcard/$subjectName"
    }
    object EditFlashcard : Screen("edit_flashcard/{flashcardId}") {
        fun createRoute(flashcardId: Int) = "edit_flashcard/$flashcardId"
    }
    object Study : Screen("study/{subjectName}") {
        fun createRoute(subjectName: String) = "study/$subjectName"
    }
}

@Composable
fun NavGraph(
    navController: NavHostController,
    viewModel: FlashcardViewModel
) {
    val onboardingComplete by viewModel.onboardingComplete.collectAsState()

    val startDestination = if (onboardingComplete) Screen.Home.route else Screen.Onboarding.route

    NavHost(navController = navController, startDestination = startDestination) {

        // Onboarding
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onGetStarted = {
                    viewModel.completeOnboarding()
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        // Home Screen
        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onSubjectClick = { subjectName ->
                    navController.navigate(Screen.Subject.createRoute(subjectName))
                }
            )
        }

        // Subject Screen
        composable(
            route = Screen.Subject.route,
            arguments = listOf(navArgument("subjectName") { type = NavType.StringType })
        ) { backStackEntry ->
            val subjectName = backStackEntry.arguments?.getString("subjectName") ?: return@composable

            SubjectScreen(
                subjectName = subjectName,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onAddFlashcard = { navController.navigate(Screen.AddFlashcard.createRoute(subjectName)) },
                onEditFlashcard = { flashcardId ->
                    navController.navigate(Screen.EditFlashcard.createRoute(flashcardId))
                },
                onStudyMode = {
                    navController.navigate(Screen.Study.createRoute(subjectName))
                }
            )
        }

        // Add Flashcard Screen
        composable(
            route = Screen.AddFlashcard.route,
            arguments = listOf(navArgument("subjectName") { type = NavType.StringType })
        ) { backStackEntry ->
            val subjectName = backStackEntry.arguments?.getString("subjectName") ?: return@composable
            AddFlashcardScreen(
                subjectName = subjectName,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onSave = { navController.popBackStack() }
            )
        }

        // Edit Flashcard Screen
        composable(
            route = Screen.EditFlashcard.route,
            arguments = listOf(navArgument("flashcardId") { type = NavType.IntType })
        ) { backStackEntry ->
            val flashcardId = backStackEntry.arguments?.getInt("flashcardId") ?: return@composable
            EditFlashcardScreen(
                flashcardId = flashcardId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onSave = { navController.popBackStack() }
            )
        }

        // Study Screen
        composable(
            route = Screen.Study.route,
            arguments = listOf(navArgument("subjectName") { type = NavType.StringType })
        ) { backStackEntry ->
            val subjectName = backStackEntry.arguments?.getString("subjectName") ?: return@composable
            StudyScreen(
                subjectName = subjectName,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
