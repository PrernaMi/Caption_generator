package com.prernamittal.captiongenerator.features.editor

import com.prernamittal.captiongenerator.domain.models.CaptionStyle
import com.prernamittal.captiongenerator.domain.models.VideoProject
import com.prernamittal.captiongenerator.domain.repositories.ProjectRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EditorViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeProjectRepository(initialProject: VideoProject? = null) : ProjectRepository {
        private val projectsFlow = MutableStateFlow<List<VideoProject>>(
            if (initialProject != null) listOf(initialProject) else emptyList()
        )

        override fun getAllProjects(): Flow<List<VideoProject>> = projectsFlow.asStateFlow()

        override suspend fun getProjectById(id: String): VideoProject? {
            return projectsFlow.value.find { it.id == id }
        }

        override suspend fun saveProject(project: VideoProject) {
            projectsFlow.value = projectsFlow.value.filterNot { it.id == project.id } + project
        }

        override suspend fun deleteProject(id: String) {
            projectsFlow.value = projectsFlow.value.filterNot { it.id == id }
        }
    }

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadProject_loadsExistingProjectDetails() = runTest {
        val testProject = VideoProject(
            id = "proj-1",
            name = "Test Project",
            sourceVideoUri = "content://test.mp4"
        )
        val repo = FakeProjectRepository(testProject)
        val viewModel = EditorViewModel("proj-1", repo)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.project)
        assertEquals("Test Project", state.project?.name)
    }

    @Test
    fun updateCaptionStyle_persistsNewStyleInProject() = runTest {
        val testProject = VideoProject(
            id = "proj-2",
            name = "Style Test",
            sourceVideoUri = "content://test.mp4"
        )
        val repo = FakeProjectRepository(testProject)
        val viewModel = EditorViewModel("proj-2", repo)

        advanceUntilIdle()

        val newStyle = CaptionStyle(fontSizeSp = 28f, primaryColorHex = 0xFF00E5FF)
        viewModel.updateCaptionStyle(newStyle)
        advanceUntilIdle()

        val updated = repo.getProjectById("proj-2")
        assertEquals(28f, updated?.style?.fontSizeSp ?: 0f, 0.1f)
        assertEquals(0xFF00E5FF, updated?.style?.primaryColorHex)
    }

    @Test
    fun updateProjectName_persistsTrimmedNameAndIgnoresBlank() = runTest {
        val testProject = VideoProject(
            id = "proj-3",
            name = "Video_7557.mp4",
            sourceVideoUri = "content://test.mp4"
        )
        val repo = FakeProjectRepository(testProject)
        val viewModel = EditorViewModel("proj-3", repo)
        advanceUntilIdle()

        viewModel.updateProjectName("   ")
        advanceUntilIdle()
        assertEquals("Video_7557.mp4", repo.getProjectById("proj-3")?.name)

        viewModel.updateProjectName("  Fitness Reel  ")
        advanceUntilIdle()
        assertEquals("Fitness Reel", repo.getProjectById("proj-3")?.name)
    }

    private fun viewModelWithClock(now: () -> Long): EditorViewModel {
        val project = VideoProject(id = "undo", name = "Undo", sourceVideoUri = "file:///v.mp4")
        return EditorViewModel("undo", FakeProjectRepository(project), clock = now)
    }

    @Test
    fun undoAndRedo_stepThroughSeparateEdits() = runTest {
        var now = 10_000L
        val viewModel = viewModelWithClock { now }
        advanceUntilIdle()

        viewModel.updateStyle { it.copy(fontSizeSp = 30f) }
        now += 5_000
        viewModel.updateStyle { it.copy(fontSizeSp = 40f) }
        assertEquals(true, viewModel.uiState.value.canUndo)
        assertEquals(false, viewModel.uiState.value.canRedo)

        viewModel.undo()
        assertEquals(30f, viewModel.uiState.value.project?.style?.fontSizeSp)
        viewModel.undo()
        assertEquals(CaptionStyle().fontSizeSp, viewModel.uiState.value.project?.style?.fontSizeSp)
        assertEquals(false, viewModel.uiState.value.canUndo)

        viewModel.redo()
        viewModel.redo()
        assertEquals(40f, viewModel.uiState.value.project?.style?.fontSizeSp)
        assertEquals(false, viewModel.uiState.value.canRedo)
    }

    @Test
    fun quickChanges_areOneUndoStep() = runTest {
        var now = 10_000L
        val viewModel = viewModelWithClock { now }
        advanceUntilIdle()

        // A slider drag: many changes a few milliseconds apart
        for (size in 21..40) {
            now += 16
            viewModel.updateStyle { it.copy(fontSizeSp = size.toFloat()) }
        }
        viewModel.undo()
        assertEquals(CaptionStyle().fontSizeSp, viewModel.uiState.value.project?.style?.fontSizeSp)
        assertEquals(false, viewModel.uiState.value.canUndo)
    }

    @Test
    fun aNewEdit_clearsRedoAndUndoIsSaved() = runTest {
        var now = 10_000L
        val repository = FakeProjectRepository(VideoProject(id = "undo", name = "Undo", sourceVideoUri = "file:///v.mp4"))
        val viewModel = EditorViewModel("undo", repository, clock = { now })
        advanceUntilIdle()

        viewModel.updateStyle { it.copy(isUppercase = true) }
        now += 5_000
        viewModel.undo()
        advanceUntilIdle()
        assertEquals(false, repository.getProjectById("undo")?.style?.isUppercase)
        assertEquals(true, viewModel.uiState.value.canRedo)

        // Straight after an undo the next edit is still a step of its own
        viewModel.updateProject { it.copy(trimStartMs = 500) }
        assertEquals(false, viewModel.uiState.value.canRedo)
        viewModel.undo()
        assertEquals(0L, viewModel.uiState.value.project?.trimStartMs)
    }
}
