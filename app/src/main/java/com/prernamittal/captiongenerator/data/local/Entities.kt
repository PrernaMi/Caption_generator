package com.prernamittal.captiongenerator.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val sourceVideoUri: String,
    val createdAtEpochMs: Long,
    val modifiedAtEpochMs: Long,
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val selectedLanguageCode: String,
    val selectedModelId: String?,
    val status: String,
    val segmentsJson: String,
    val styleJson: String,
    val animationJson: String,
    /** Project settings added after version 1: canvas, trim, audio, caption language. */
    @ColumnInfo(defaultValue = "{}") val extrasJson: String = "{}"
)

@Entity(tableName = "model_installations")
data class ModelInstallationEntity(
    @PrimaryKey val modelId: String,
    val installedPath: String?,
    val status: String,
    val installedAtEpochMs: Long?,
    val modelSizeBytes: Long
)
