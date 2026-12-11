package com.prernamittal.captiongenerator.domain.models

enum class ExportResolution(val width: Int, val height: Int, val label: String) {
    SD_720P(1280, 720, "720p HD"),
    FHD_1080P(1920, 1080, "1080p Full HD"),
    UHD_4K(3840, 2160, "4K Ultra HD")
}

data class ExportConfiguration(
    val projectId: String,
    val outputFormat: String = "mp4",
    val resolution: ExportResolution = ExportResolution.FHD_1080P,
    val targetBitrateBps: Int = 8_000_000,
    val frameRate: Int = 30,
    val burnSubtitles: Boolean = true,
    val exportSrtFile: Boolean = true,
    val exportVttFile: Boolean = false
)

enum class ExportStatus {
    QUEUED,
    PROCESSING,
    COMPLETED,
    FAILED,
    CANCELLED
}

data class ExportJob(
    val id: String,
    val projectId: String,
    val outputPath: String? = null,
    val progressPercentage: Float = 0f,
    val status: ExportStatus = ExportStatus.QUEUED,
    val errorReason: String? = null,
    val startedAtEpochMs: Long = System.currentTimeMillis(),
    val finishedAtEpochMs: Long? = null
)
