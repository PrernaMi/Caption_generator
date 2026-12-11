package com.prernamittal.captiongenerator.media.rendering

import com.prernamittal.captiongenerator.domain.models.ExportConfiguration
import com.prernamittal.captiongenerator.domain.models.VideoProject

interface VideoExporter {
    suspend fun exportVideoWithSubtitles(
        config: ExportConfiguration,
        project: VideoProject,
        onProgress: (Float) -> Unit
    ): Result<String>
}
