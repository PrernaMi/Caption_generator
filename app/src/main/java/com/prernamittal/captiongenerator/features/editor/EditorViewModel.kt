package com.prernamittal.captiongenerator.features.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.prernamittal.captiongenerator.domain.models.CaptionAnimation
import com.prernamittal.captiongenerator.domain.models.CaptionSegment
import com.prernamittal.captiongenerator.domain.models.CaptionStyle
import com.prernamittal.captiongenerator.domain.models.VideoProject
import com.prernamittal.captiongenerator.domain.repositories.ProjectRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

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

    fun updateSegment(segmentId: String, text: String, startMs: Long, endMs: Long) =
        editSegments { CaptionEditing.update(it, segmentId, text, startMs, endMs) }

    fun addSegment(text: String, range: CaptionEditing.Range) =
        editSegments { CaptionEditing.add(it, UUID.randomUUID().toString(), text, range) }

    fun deleteSegment(segmentId: String) = editSegments { CaptionEditing.delete(it, segmentId) }

    fun splitSegment(segmentId: String, positionMs: Long) =
        editSegments { CaptionEditing.split(it, segmentId, positionMs, UUID.randomUUID().toString()) }

    fun mergeWithNext(segmentId: String) = editSegments { CaptionEditing.mergeWithNext(it, segmentId) }

    private fun editSegments(transform: (List<CaptionSegment>) -> List<CaptionSegment>) {
        val current = _uiState.value.project ?: return
        val updated = transform(current.segments)
        if (updated == current.segments) return
        persistProjectUpdate(current.copy(segments = updated, modifiedAtEpochMs = System.currentTimeMillis()))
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
