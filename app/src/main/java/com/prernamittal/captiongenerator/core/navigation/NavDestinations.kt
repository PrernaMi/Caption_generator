package com.prernamittal.captiongenerator.core.navigation

import java.net.URLEncoder
import java.nio.charset.StandardCharsets

sealed class NavDestination(val route: String) {
    object Home : NavDestination("home")
    object VideoPicker : NavDestination("video_picker")
    object VideoPreview : NavDestination("video_preview/{videoUri}/{videoName}") {
        fun createRoute(uri: String, name: String): String {
            val encodedUri = URLEncoder.encode(uri, StandardCharsets.UTF_8.toString())
            val encodedName = URLEncoder.encode(name, StandardCharsets.UTF_8.toString())
            return "video_preview/$encodedUri/$encodedName"
        }
    }
    object LanguageSelection : NavDestination("languages?projectId={projectId}") {
        fun createRoute(projectId: String? = null): String {
            return if (projectId != null) "languages?projectId=$projectId" else "languages"
        }
    }
    object ModelManager : NavDestination("model_manager")
    object GenerationProgress : NavDestination("generation_progress/{projectId}") {
        fun createRoute(projectId: String): String = "generation_progress/$projectId"
    }
    object Editor : NavDestination("editor/{projectId}") {
        fun createRoute(projectId: String): String = "editor/$projectId"
    }
    object FontColorSelector : NavDestination("font_color_selector/{projectId}") {
        fun createRoute(projectId: String): String = "font_color_selector/$projectId"
    }
    object AnimationSelector : NavDestination("animation_selector/{projectId}") {
        fun createRoute(projectId: String): String = "animation_selector/$projectId"
    }
    object ExportConfig : NavDestination("export_config/{projectId}") {
        fun createRoute(projectId: String): String = "export_config/$projectId"
    }
    object ExportProgress : NavDestination("export_progress/{jobId}") {
        fun createRoute(jobId: String): String = "export_progress/$jobId"
    }
    object History : NavDestination("history")
    object SettingsStorage : NavDestination("settings_storage")
    object Premium : NavDestination("premium")
}
