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
}
