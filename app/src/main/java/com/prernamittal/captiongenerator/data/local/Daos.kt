package com.prernamittal.captiongenerator.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY modifiedAtEpochMs DESC")
    fun getAllProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :id")
    suspend fun getProjectById(id: String): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity): Long

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteProjectById(id: String): Int
}

@Dao
interface ModelInstallationDao {
    @Query("SELECT * FROM model_installations")
    fun getAllInstallations(): Flow<List<ModelInstallationEntity>>

    @Query("SELECT * FROM model_installations WHERE modelId = :modelId")
    suspend fun getInstallation(modelId: String): ModelInstallationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInstallation(installation: ModelInstallationEntity): Long

    @Query("DELETE FROM model_installations WHERE modelId = :modelId")
    suspend fun deleteInstallation(modelId: String): Int
}
