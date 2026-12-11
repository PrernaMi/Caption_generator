package com.prernamittal.captiongenerator.domain.models

data class VideoMetadata(
    val uri: String,
    val fileName: String,
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val rotationDegrees: Int = 0,
    val frameRate: Float = 30.0f,
    val sizeBytes: Long = 0L,
    val mimeType: String = "video/mp4",
    val hasAudio: Boolean = true
)
