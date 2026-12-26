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
    val errorMessage: String? = null,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false
)

class EditorViewModel(
    private val projectId: String,
    private val projectRepository: ProjectRepository,
    private val clock: () -> Long = { System.nanoTime() / 1_000_000 }
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditorUiState(isLoading = true))
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    private var saveJob: Job? = null

    // Edit history. A run of quick changes, such as one slider drag, is a single step.
    private val undoStack = ArrayDeque<VideoProject>()
    private val redoStack = ArrayDeque<VideoProject>()
    private var lastEditAtMs = 0L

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

    fun setWordEmphasis(segmentId: String, wordIndex: Int, emphasized: Boolean) =
        editSegments { CaptionEditing.setWordEmphasis(it, segmentId, wordIndex, emphasized) }

    fun retimeWord(segmentId: String, wordIndex: Int, startMs: Long, endMs: Long) =
        editSegments { CaptionEditing.retimeWord(it, segmentId, wordIndex, startMs, endMs) }

    /** Replaces every caption, for example with an imported subtitle file. */
    fun replaceSegments(segments: List<CaptionSegment>) = editSegments { segments.sortedBy { it.startMs } }

    /** Any other change to the project: canvas, trim, audio, caption language. */
    fun updateProject(transform: (VideoProject) -> VideoProject) {
        val current = _uiState.value.project ?: return
        val updated = transform(current)
        if (updated == current) return
        persistProjectUpdate(updated.copy(modifiedAtEpochMs = System.currentTimeMillis()))
    }

    fun undo() {
        val current = _uiState.value.project ?: return
        val previous = undoStack.removeLastOrNull() ?: return
        redoStack.addLast(current)
        restore(previous)
    }

    fun redo() {
        val current = _uiState.value.project ?: return
        val next = redoStack.removeLastOrNull() ?: return
        undoStack.addLast(current)
        restore(next)
    }

    private fun restore(snapshot: VideoProject) {
        // The next edit must start a new step, however soon it comes
        lastEditAtMs = 0L
        save(snapshot.copy(modifiedAtEpochMs = System.currentTimeMillis()))
    }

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
        val current = _uiState.value.project
        val now = clock()
        if (current != null && now - lastEditAtMs > STEP_GAP_MS) {
            undoStack.addLast(current)
            if (undoStack.size > MAX_STEPS) undoStack.removeFirst()
        }
        lastEditAtMs = now
        redoStack.clear()
        save(updated)
    }

    private fun save(updated: VideoProject) {
        _uiState.value = _uiState.value.copy(
            project = updated,
            canUndo = undoStack.isNotEmpty(),
            canRedo = redoStack.isNotEmpty()
        )
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            projectRepository.saveProject(updated)
        }
    }

    companion object {
        /** Changes closer together than this are one undo step. */
        const val STEP_GAP_MS = 600L
        const val MAX_STEPS = 60

        fun provideFactory(projectId: String, projectRepository: ProjectRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return EditorViewModel(projectId, projectRepository) as T
                }
            }
    }
}
