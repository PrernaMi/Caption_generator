package com.example.offlinecaption.media.rendering

import com.example.offlinecaption.domain.models.ExportConfiguration
import com.example.offlinecaption.domain.models.VideoProject

interface VideoExporter {
    suspend fun exportVideoWithSubtitles(
        config: ExportConfiguration,
        project: VideoProject,
        onProgress: (Float) -> Unit
    ): Result<String>
}
