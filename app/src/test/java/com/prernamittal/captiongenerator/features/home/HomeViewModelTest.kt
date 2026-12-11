package com.prernamittal.captiongenerator.features.home

import com.prernamittal.captiongenerator.domain.models.VideoProject
import com.prernamittal.captiongenerator.domain.repositories.ProjectRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeProjectRepository : ProjectRepository {
        private val projectsFlow = MutableStateFlow<List<VideoProject>>(emptyList())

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
    fun createNewProject_savesProjectAndUpdatesUiState() = runTest {
        val repo = FakeProjectRepository()
        val viewModel = HomeViewModel(repo)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.createNewProject("Test Reel", "content://media/video/1")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(1, state.projects.size)
        assertEquals("Test Reel", state.projects.first().name)
        assertEquals("content://media/video/1", state.projects.first().sourceVideoUri)
        assertNotNull(state.userMessage)
    }

    @Test
    fun deleteProject_removesProjectFromUiState() = runTest {
        val repo = FakeProjectRepository()
        val viewModel = HomeViewModel(repo)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.createNewProject("To Delete", "content://media/video/2")
        advanceUntilIdle()
        val projectId = viewModel.uiState.value.projects.first().id

        viewModel.deleteProject(projectId)
        advanceUntilIdle()

        assertEquals(0, viewModel.uiState.value.projects.size)
    }
}
