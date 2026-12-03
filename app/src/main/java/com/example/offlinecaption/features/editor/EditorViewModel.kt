package com.example.offlinecaption.features.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.offlinecaption.domain.models.CaptionAnimation
import com.example.offlinecaption.domain.models.CaptionSegment
import com.example.offlinecaption.domain.models.CaptionStyle
import com.example.offlinecaption.domain.models.VideoProject
import com.example.offlinecaption.domain.repositories.ProjectRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EditorUiState(
    val project: VideoProject? = null,
    val isLoading: Boolean = false,
    val selectedSegment: CaptionSegment? = null,
    val errorMessage: String? = null
)

class EditorViewModel(
    private val projectId: String,
    private val projectRepository: ProjectRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditorUiState(isLoading = true))
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    private var saveJob: Job? = null

    init {
        loadProject()
    }

    private fun loadProject() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val project = projectRepository.getProjectById(projectId)
            if (project != null) {
                _uiState.value = _uiState.value.copy(
                    project = project,
                    isLoading = false
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Project not found"
                )
            }
        }
    }

    fun selectSegment(segment: CaptionSegment?) {
        _uiState.value = _uiState.value.copy(selectedSegment = segment)
    }

    fun updateSegmentText(segmentId: String, newText: String) {
        val current = _uiState.value.project ?: return
        val updatedSegments = current.segments.map { segment ->
            if (segment.id == segmentId) {
                segment.copy(text = newText)
            } else {
                segment
            }
        }
        persistProjectUpdate(current.copy(segments = updatedSegments, modifiedAtEpochMs = System.currentTimeMillis()))
    }

    fun updateProjectName(newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        val current = _uiState.value.project ?: return
        persistProjectUpdate(current.copy(name = trimmed, modifiedAtEpochMs = System.currentTimeMillis()))
    }

    fun updateCaptionStyle(newStyle: CaptionStyle) {
        val current = _uiState.value.project ?: return
        persistProjectUpdate(current.copy(style = newStyle, modifiedAtEpochMs = System.currentTimeMillis()))
    }

    fun updateStyle(transform: (CaptionStyle) -> CaptionStyle) {
        val current = _uiState.value.project ?: return
        val updatedStyle = transform(current.style)
        persistProjectUpdate(current.copy(style = updatedStyle, modifiedAtEpochMs = System.currentTimeMillis()))
    }

    fun updateCaptionAnimation(newAnim: CaptionAnimation) {
        val current = _uiState.value.project ?: return
        persistProjectUpdate(current.copy(animation = newAnim, modifiedAtEpochMs = System.currentTimeMillis()))
    }

    fun updateAnimation(transform: (CaptionAnimation) -> CaptionAnimation) {
        val current = _uiState.value.project ?: return
        val updatedAnim = transform(current.animation)
        persistProjectUpdate(current.copy(animation = updatedAnim, modifiedAtEpochMs = System.currentTimeMillis()))
    }

    private fun persistProjectUpdate(updated: VideoProject) {
        _uiState.value = _uiState.value.copy(project = updated)
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            projectRepository.saveProject(updated)
        }
    }

    companion object {
        fun provideFactory(projectId: String, projectRepository: ProjectRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return EditorViewModel(projectId, projectRepository) as T
                }
            }
    }
}
