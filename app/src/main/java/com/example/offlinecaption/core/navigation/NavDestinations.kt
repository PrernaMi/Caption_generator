package com.example.offlinecaption.core.navigation

sealed class NavDestination(val route: String) {
    object Home : NavDestination("home")
    object ImportVideo : NavDestination("import_video")
    object Editor : NavDestination("editor/{projectId}") {
        fun createRoute(projectId: String) = "editor/$projectId"
    }
    object ModelManager : NavDestination("model_manager")
    object Languages : NavDestination("languages")
    object History : NavDestination("history")
    object Settings : NavDestination("settings")
    object Premium : NavDestination("premium")
}
