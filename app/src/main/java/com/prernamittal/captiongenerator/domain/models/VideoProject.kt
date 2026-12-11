package com.prernamittal.captiongenerator.domain.models

import java.util.UUID

enum class ProjectStatus {
    DRAFT,
    TRANSCRIBING,
    READY_FOR_EDITING,
    EXPORTING,
    COMPLETED,
    ERROR
}

data class VideoProject(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val sourceVideoUri: String,
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val modifiedAtEpochMs: Long = System.currentTimeMillis(),
    val durationMs: Long = 0L,
    val width: Int = 0,
    val height: Int = 0,
    val selectedLanguageCode: String = "en",
    val selectedModelId: String? = null,
    val segments: List<CaptionSegment> = emptyList(),
    val style: CaptionStyle = CaptionStyle(),
    val animation: CaptionAnimation = CaptionAnimation(),
    val status: ProjectStatus = ProjectStatus.DRAFT
)
