package com.prernamittal.captiongenerator.data.repositories

import com.prernamittal.captiongenerator.core.files.ProjectAudioStore
import com.prernamittal.captiongenerator.core.files.ProjectVideoStore
import com.prernamittal.captiongenerator.data.local.ProjectDao
import com.prernamittal.captiongenerator.data.local.ProjectMapper
import com.prernamittal.captiongenerator.domain.models.VideoProject
import com.prernamittal.captiongenerator.domain.repositories.ProjectRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LocalProjectRepository(
    private val projectDao: ProjectDao,
    private val videoStore: ProjectVideoStore,
    private val audioStore: ProjectAudioStore? = null
) : ProjectRepository {

    override fun getAllProjects(): Flow<List<VideoProject>> {
        return projectDao.getAllProjects().map { list ->
            list.map { ProjectMapper.toDomain(it) }
        }
    }

    override suspend fun getProjectById(id: String): VideoProject? {
        val entity = projectDao.getProjectById(id) ?: return null
        return ProjectMapper.toDomain(entity)
    }

    override suspend fun saveProject(project: VideoProject) {
        val stored = project.copy(sourceVideoUri = videoStore.keep(project.id, project.sourceVideoUri))
        val entity = ProjectMapper.toEntity(stored)
        projectDao.insertProject(entity)
    }

    override suspend fun deleteProject(id: String) {
        projectDao.deleteProjectById(id)
        videoStore.delete(id)
        audioStore?.deleteAll(id)
    }
}
