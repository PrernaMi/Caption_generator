package com.example.offlinecaption.features.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.offlinecaption.domain.models.CaptionAnimation
import com.example.offlinecaption.domain.models.CaptionSegment
import com.example.offlinecaption.domain.models.CaptionStyle
import com.example.offlinecaption.domain.models.RecognizedWord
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
                segment.copy(text = newText, words = retimedWords(segment, newText))
            } else {
                segment
            }
        }
        persistProjectUpdate(current.copy(segments = updatedSegments, modifiedAtEpochMs = System.currentTimeMillis()))
    }

    /** Keeps each word's timing when the word count is unchanged, otherwise shares out the time. */
    private fun retimedWords(segment: CaptionSegment, newText: String): List<RecognizedWord> {
        val texts = newText.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (texts.size == segment.words.size) {
            return segment.words.zip(texts) { word, text -> word.copy(text = text) }
        }
        if (texts.isEmpty()) return emptyList()
        val perWord = (segment.endMs - segment.startMs).coerceAtLeast(1) / texts.size
        return texts.mapIndexed { index, text ->
            val start = segment.startMs + index * perWord
            val end = if (index == texts.lastIndex) segment.endMs else start + perWord
            RecognizedWord(id = "${segment.id}_$index", text = text, startMs = start, endMs = end)
        }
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
