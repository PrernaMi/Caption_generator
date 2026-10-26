package com.example.offlinecaption.core.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.offlinecaption.core.common.AppContainer
import com.example.offlinecaption.features.editor.EditorScreen
import com.example.offlinecaption.features.editor.EditorViewModel
import com.example.offlinecaption.features.home.HomeScreen
import com.example.offlinecaption.features.home.HomeViewModel
import com.example.offlinecaption.features.importvideo.ImportVideoScreen
import com.example.offlinecaption.features.languages.LanguagesScreen
import com.example.offlinecaption.features.languages.LanguagesViewModel
import com.example.offlinecaption.features.modelmanager.ModelManagerScreen
import com.example.offlinecaption.features.modelmanager.ModelManagerViewModel
import com.example.offlinecaption.features.premium.PremiumScreen
import com.example.offlinecaption.features.settings.SettingsScreen
import com.example.offlinecaption.features.settings.SettingsViewModel

@Composable
fun AppNavHost(
    navController: NavHostController,
    container: AppContainer
) {
    NavHost(
        navController = navController,
        startDestination = NavDestination.Home.route
    ) {
        composable(NavDestination.Home.route) {
            val viewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.provideFactory(container.projectRepository)
            )
            HomeScreen(
                viewModel = viewModel,
                onNavigateToImport = {
                    navController.navigate(NavDestination.ImportVideo.route)
                },
                onNavigateToEditor = { projectId ->
                    navController.navigate(NavDestination.Editor.createRoute(projectId))
                },
                onNavigateToModels = {
                    navController.navigate(NavDestination.ModelManager.route)
                },
                onNavigateToLanguages = {
                    navController.navigate(NavDestination.Languages.route)
                },
                onNavigateToSettings = {
                    navController.navigate(NavDestination.Settings.route)
                },
                onNavigateToPremium = {
                    navController.navigate(NavDestination.Premium.route)
                }
            )
        }

        composable(NavDestination.ImportVideo.route) {
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.provideFactory(container.projectRepository)
            )
            ImportVideoScreen(
                onBack = { navController.popBackStack() },
                onCreateProject = { name, uri ->
                    homeViewModel.createNewProject(name, uri)
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = NavDestination.Editor.route,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId").orEmpty()
            val viewModel: EditorViewModel = viewModel(
                factory = EditorViewModel.provideFactory(projectId, container.projectRepository)
            )
            EditorScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(NavDestination.ModelManager.route) {
            val viewModel: ModelManagerViewModel = viewModel(
                factory = ModelManagerViewModel.provideFactory(container.modelRepository)
            )
            ModelManagerScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(NavDestination.Languages.route) {
            val viewModel: LanguagesViewModel = viewModel(
                factory = LanguagesViewModel.provideFactory(container.languageRepository)
            )
            LanguagesScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(NavDestination.Settings.route) {
            val viewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModel.provideFactory(container.settingsRepository)
            )
            SettingsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(NavDestination.Premium.route) {
            PremiumScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
