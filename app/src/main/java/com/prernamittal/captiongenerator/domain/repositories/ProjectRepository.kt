package com.prernamittal.captiongenerator.domain.repositories

import com.prernamittal.captiongenerator.domain.models.VideoProject
import kotlinx.coroutines.flow.Flow

interface ProjectRepository {
    fun getAllProjects(): Flow<List<VideoProject>>
    suspend fun getProjectById(id: String): VideoProject?
    suspend fun saveProject(project: VideoProject)
    suspend fun deleteProject(id: String)
}
