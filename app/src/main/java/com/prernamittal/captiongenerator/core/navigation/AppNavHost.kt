package com.prernamittal.captiongenerator.core.navigation

import com.prernamittal.captiongenerator.core.analytics.Analytics
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.prernamittal.captiongenerator.domain.models.ProjectStatus
import kotlinx.coroutines.launch
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.prernamittal.captiongenerator.core.common.AppContainer
import com.prernamittal.captiongenerator.features.animations.AnimationSelectorScreen
import com.prernamittal.captiongenerator.features.captions.FontColorSelectorScreen
import com.prernamittal.captiongenerator.features.editor.EditorScreen
import com.prernamittal.captiongenerator.features.editor.EditorViewModel
import com.prernamittal.captiongenerator.features.export.ExportConfigScreen
import com.prernamittal.captiongenerator.features.export.ExportProgressScreen
import com.prernamittal.captiongenerator.features.history.HistoryScreen
import com.prernamittal.captiongenerator.features.home.HomeScreen
import com.prernamittal.captiongenerator.features.home.HomeViewModel
import com.prernamittal.captiongenerator.features.importvideo.VideoPickerScreen
import com.prernamittal.captiongenerator.features.importvideo.VideoPreviewScreen
import com.prernamittal.captiongenerator.features.languages.LanguageSelectionScreen
import com.prernamittal.captiongenerator.features.languages.LanguagesViewModel
import com.prernamittal.captiongenerator.features.modelmanager.ModelManagerScreen
import com.prernamittal.captiongenerator.features.modelmanager.ModelManagerViewModel
import com.prernamittal.captiongenerator.features.premium.PremiumPaywallScreen
import com.prernamittal.captiongenerator.features.recognition.CaptionGenerationViewModel
import com.prernamittal.captiongenerator.features.recognition.GenerationProgressScreen
import com.prernamittal.captiongenerator.features.settings.SettingsStorageScreen
import com.prernamittal.captiongenerator.features.settings.SettingsViewModel
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

@Composable
fun AppNavHost(
    navController: NavHostController,
    container: AppContainer
) {
    // Every screen change is reported once, under a short readable name
    androidx.compose.runtime.DisposableEffect(navController) {
        val listener = androidx.navigation.NavController.OnDestinationChangedListener { _, destination, _ ->
            Analytics.screen(screenName(destination.route))
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose { navController.removeOnDestinationChangedListener(listener) }
    }

    NavHost(
        navController = navController,
        startDestination = NavDestination.Home.route
    ) {
        // 1. Main Dashboard (Select Video Screen)
        composable(NavDestination.Home.route) {
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.provideFactory(container.projectRepository)
            )
            val homeUiState by homeViewModel.uiState.collectAsState()
            val generatedHistory = remember(homeUiState.projects) {
                homeUiState.projects.filter {
                    it.segments.isNotEmpty() ||
                        it.status == ProjectStatus.READY_FOR_EDITING ||
                        it.status == ProjectStatus.COMPLETED
                }
            }
            val coroutineScope = rememberCoroutineScope()
            val context = androidx.compose.ui.platform.LocalContext.current
            VideoPickerScreen(
                onBack = { (context as? android.app.Activity)?.finish() },
                onVideoSelected = { uri, name ->
                    navController.navigate(NavDestination.VideoPreview.createRoute(uri, name))
                },
                onVideoAndLanguageSelected = { uri, name, langCode, modelId ->
                    Analytics.log("video_imported", "language" to langCode)
                    coroutineScope.launch {
                        val newId = homeViewModel.createNewProjectWithDetails(name, uri, langCode, modelId)
                        navController.navigate(NavDestination.GenerationProgress.createRoute(newId))
                    }
                },
                historyProjects = generatedHistory,
                onOpenProject = { id ->
                    Analytics.log("project_opened")
                    navController.navigate(NavDestination.Editor.createRoute(id))
                },
                onDeleteProject = { id ->
                    homeViewModel.deleteProject(id)
                },
                onRenameProject = homeViewModel::renameProject,
                onOpenLanguagePacks = { navController.navigate(NavDestination.ModelManager.route) },
                onOpenStorage = { navController.navigate(NavDestination.SettingsStorage.route) }
            )
        }

        // 2. Video Picker Screen
        composable(NavDestination.VideoPicker.route) {
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.provideFactory(container.projectRepository)
            )
            val homeUiState by homeViewModel.uiState.collectAsState()
            val generatedHistory = remember(homeUiState.projects) {
                homeUiState.projects.filter {
                    it.segments.isNotEmpty() ||
                        it.status == ProjectStatus.READY_FOR_EDITING ||
                        it.status == ProjectStatus.COMPLETED
                }
            }
            val coroutineScope = rememberCoroutineScope()
            VideoPickerScreen(
                onBack = { navController.popBackStack() },
                onVideoSelected = { uri, name ->
                    navController.navigate(NavDestination.VideoPreview.createRoute(uri, name))
                },
                onVideoAndLanguageSelected = { uri, name, langCode, modelId ->
                    coroutineScope.launch {
                        val newId = homeViewModel.createNewProjectWithDetails(name, uri, langCode, modelId)
                        navController.navigate(NavDestination.GenerationProgress.createRoute(newId))
                    }
                },
                historyProjects = generatedHistory,
                onOpenProject = { id ->
                    navController.navigate(NavDestination.Editor.createRoute(id))
                },
                onDeleteProject = { id ->
                    homeViewModel.deleteProject(id)
                },
                onRenameProject = homeViewModel::renameProject
            )
        }

        // 3. Video Preview Screen
        composable(
            route = NavDestination.VideoPreview.route,
            arguments = listOf(
                navArgument("videoUri") { type = NavType.StringType },
                navArgument("videoName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val rawUri = backStackEntry.arguments?.getString("videoUri").orEmpty()
            val rawName = backStackEntry.arguments?.getString("videoName").orEmpty()
            val uri = URLDecoder.decode(rawUri, StandardCharsets.UTF_8.toString())
            val name = URLDecoder.decode(rawName, StandardCharsets.UTF_8.toString())

            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.provideFactory(container.projectRepository)
            )

            VideoPreviewScreen(
                videoUri = uri,
                videoName = name,
                onBack = { navController.popBackStack() },
                onProceedToLanguages = { vUri, vName ->
                    homeViewModel.createNewProject(vName, vUri)
                    navController.navigate(NavDestination.LanguageSelection.createRoute())
                }
            )
        }

        // 4. Language Selection Screen
        composable(
            route = NavDestination.LanguageSelection.route,
            arguments = listOf(
                navArgument("projectId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId")
            val languagesViewModel: LanguagesViewModel = viewModel(
                factory = LanguagesViewModel.provideFactory(container.languageRepository)
            )
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.provideFactory(container.projectRepository)
            )
            val coroutineScope = rememberCoroutineScope()

            LanguageSelectionScreen(
                viewModel = languagesViewModel,
                projectId = projectId,
                onBack = { navController.popBackStack() },
                onLanguageSelected = { langCode ->
                    val modelInfo = com.prernamittal.captiongenerator.ai.manager.ModelManager.getModelForLanguage(langCode)
                    coroutineScope.launch {
                        val targetId = projectId ?: homeViewModel.uiState.value.projects.firstOrNull()?.id
                        if (targetId != null) {
                            val proj = container.projectRepository.getProjectById(targetId)
                            if (proj != null) {
                                container.projectRepository.saveProject(
                                    proj.copy(selectedLanguageCode = langCode, selectedModelId = modelInfo.id)
                                )
                            }
                            navController.navigate(NavDestination.GenerationProgress.createRoute(targetId))
                        } else {
                            val newId = homeViewModel.createNewProjectWithDetails("Sample Video", "", langCode, modelInfo.id)
                            navController.navigate(NavDestination.GenerationProgress.createRoute(newId))
                        }
                    }
                },
                onNavigateToModelManager = {
                    navController.navigate(NavDestination.ModelManager.route)
                }
            )
        }

        // 5. Model Download Manager Screen
        composable(NavDestination.ModelManager.route) {
            com.prernamittal.captiongenerator.features.modelmanager.LanguagePacksScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // 6. Caption Generation Progress Screen
        composable(
            route = NavDestination.GenerationProgress.route,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId").orEmpty()
            val context = androidx.compose.ui.platform.LocalContext.current
            val generationViewModel: CaptionGenerationViewModel = viewModel(
                factory = CaptionGenerationViewModel.provideFactory(
                    projectId = projectId,
                    projectRepository = container.projectRepository,
                    audioExtractor = container.audioExtractor,
                    context = context.applicationContext
                )
            )
            GenerationProgressScreen(
                projectId = projectId,
                viewModel = generationViewModel,
                onBack = { navController.popBackStack() },
                onNavigateToEditor = { id ->
                    navController.navigate(NavDestination.Editor.createRoute(id)) {
                        popUpTo(NavDestination.Home.route)
                    }
                }
            )
        }

        // 7. Caption Editor Screen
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
                onBack = { navController.popBackStack() },
                onNavigateToStyles = { id ->
                    navController.navigate(NavDestination.FontColorSelector.createRoute(id))
                },
                onNavigateToFontSelection = { id ->
                    navController.navigate(NavDestination.FontColorSelector.createRoute(id))
                },
                onNavigateToColorSelection = { id ->
                    navController.navigate(NavDestination.FontColorSelector.createRoute(id))
                },
                onNavigateToAnimations = { id ->
                    navController.navigate(NavDestination.AnimationSelector.createRoute(id))
                },
                onNavigateToExport = { id ->
                    navController.navigate(NavDestination.ExportConfig.createRoute(id))
                },
                onGenerateCaptions = { id ->
                    navController.navigate(NavDestination.GenerationProgress.createRoute(id))
                }
            )
        }

        // 8. Font & Color Selector Screen
        composable(
            route = NavDestination.FontColorSelector.route,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId").orEmpty()
            val viewModel: EditorViewModel = viewModel(
                factory = EditorViewModel.provideFactory(projectId, container.projectRepository)
            )
            FontColorSelectorScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        // 9. Animation Selector Screen
        composable(
            route = NavDestination.AnimationSelector.route,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId").orEmpty()
            val viewModel: EditorViewModel = viewModel(
                factory = EditorViewModel.provideFactory(projectId, container.projectRepository)
            )
            AnimationSelectorScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        // 10. Export Configuration Screen
        composable(
            route = NavDestination.ExportConfig.route,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId").orEmpty()
            ExportConfigScreen(
                projectId = projectId,
                exportRepository = container.exportRepository,
                onBack = { navController.popBackStack() },
                onExportStarted = { jobId ->
                    navController.navigate(NavDestination.ExportProgress.createRoute(jobId))
                },
                onNavigateToPremium = {
                    navController.navigate(NavDestination.Premium.route)
                }
            )
        }

        // 11. Export Progress & Result Screen
        composable(
            route = NavDestination.ExportProgress.route,
            arguments = listOf(navArgument("jobId") { type = NavType.StringType })
        ) { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId").orEmpty()
            ExportProgressScreen(
                jobId = jobId,
                exportRepository = container.exportRepository,
                onBack = { navController.popBackStack() },
                onDone = {
                    navController.popBackStack(NavDestination.Home.route, inclusive = false)
                }
            )
        }

        // 12. Projects & History Screen
        composable(NavDestination.History.route) {
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.provideFactory(container.projectRepository)
            )
            HistoryScreen(
                viewModel = homeViewModel,
                onBack = { navController.popBackStack() },
                onNavigateToEditor = { projectId ->
                    navController.navigate(NavDestination.Editor.createRoute(projectId))
                },
                onStartNewProject = {
                    navController.navigate(NavDestination.VideoPicker.route)
                }
            )
        }

        // 13. Settings & Storage Screen
        composable(NavDestination.SettingsStorage.route) {
            com.prernamittal.captiongenerator.features.settings.StorageScreen(
                storageManager = container.storageManager,
                onBack = { navController.popBackStack() },
                onOpenLanguagePacks = { navController.navigate(NavDestination.ModelManager.route) }
            )
        }

        // 14. Premium Paywall Screen
        composable(NavDestination.Premium.route) {
            PremiumPaywallScreen(
                billingRepository = container.billingRepository,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

/** The name a screen is reported under: its route without the arguments, for example "editor". */
private fun screenName(route: String?): String = when (val base = route.orEmpty().substringBefore('/').substringBefore('?')) {
    NavDestination.Home.route -> "home"
    NavDestination.ModelManager.route -> "language_packs"
    NavDestination.SettingsStorage.route -> "storage"
    "" -> "unknown"
    else -> base
}
