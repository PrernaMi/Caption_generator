package com.example.offlinecaption.data.repositories

import com.example.offlinecaption.data.local.ProjectDao
import com.example.offlinecaption.data.local.ProjectMapper
import com.example.offlinecaption.domain.models.VideoProject
import com.example.offlinecaption.domain.repositories.ProjectRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LocalProjectRepository(
    private val projectDao: ProjectDao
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
        val entity = ProjectMapper.toEntity(project)
        projectDao.insertProject(entity)
    }

    override suspend fun deleteProject(id: String) {
        projectDao.deleteProjectById(id)
    }
}
