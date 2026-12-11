package com.prernamittal.captiongenerator.features.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.prernamittal.captiongenerator.domain.models.VideoProject
import com.prernamittal.captiongenerator.domain.repositories.ProjectRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val projects: List<VideoProject> = emptyList(),
    val isLoading: Boolean = false,
    val userMessage: String? = null
)

class HomeViewModel(
    private val projectRepository: ProjectRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    private val _userMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<HomeUiState> = combine(
        projectRepository.getAllProjects(),
        _isLoading,
        _userMessage
    ) { projects, loading, message ->
        HomeUiState(
            projects = projects,
            isLoading = loading,
            userMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState(isLoading = true)
    )

    fun createNewProject(name: String, sourceUri: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val newProject = VideoProject(
                    name = name.ifBlank { "New Caption Project" },
                    sourceVideoUri = sourceUri
                )
                projectRepository.saveProject(newProject)
                _userMessage.value = "Project created successfully"
            } catch (e: Exception) {
                _userMessage.value = "Failed to create project: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    suspend fun createNewProjectWithDetails(
        name: String,
        sourceUri: String,
        languageCode: String,
        modelId: String
    ): String {
        val newProject = VideoProject(
            name = name.ifBlank { "Reel_${System.currentTimeMillis() % 10000}" },
            sourceVideoUri = sourceUri,
            selectedLanguageCode = languageCode,
            selectedModelId = modelId
        )
        projectRepository.saveProject(newProject)
        return newProject.id
    }

    fun renameProject(projectId: String, newName: String) {
        val name = newName.trim()
        if (name.isEmpty()) return
        viewModelScope.launch {
            try {
                // modifiedAt stays as it is, so renaming does not reorder the history
                projectRepository.getProjectById(projectId)?.let {
                    projectRepository.saveProject(it.copy(name = name))
                }
            } catch (e: Exception) {
                _userMessage.value = "Rename failed: ${e.message}"
            }
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            try {
                projectRepository.deleteProject(projectId)
                _userMessage.value = "Project deleted"
            } catch (e: Exception) {
                _userMessage.value = "Delete failed: ${e.message}"
            }
        }
    }

    fun clearUserMessage() {
        _userMessage.value = null
    }

    companion object {
        fun provideFactory(projectRepository: ProjectRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HomeViewModel(projectRepository) as T
                }
            }
    }
}
