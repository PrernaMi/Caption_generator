package com.prernamittal.captiongenerator.domain.models

/** [height] is the short side of the exported video, whichever way the video is turned. */
enum class ExportResolution(val width: Int, val height: Int, val label: String, val shortLabel: String) {
    SD_720P(1280, 720, "720p HD", "720p"),
    FHD_1080P(1920, 1080, "1080p Full HD", "1080p"),
    QHD_1440P(2560, 1440, "1440p Quad HD", "1440p"),
    UHD_4K(3840, 2160, "4K Ultra HD", "4K");

    /**
     * Frame of the exported video for a source of the given upright size: the short side becomes
     * [height] and the shape of the picture is kept. Both sides are even, as video encoders require.
     */
    fun frameFor(sourceWidth: Int, sourceHeight: Int): FrameSize {
        if (sourceWidth <= 0 || sourceHeight <= 0) return FrameSize(height, width)
        val scale = height.toFloat() / minOf(sourceWidth, sourceHeight)
        fun even(value: Float) = (Math.round(value) / 2) * 2
        return FrameSize(even(sourceWidth * scale), even(sourceHeight * scale))
    }
}

data class FrameSize(val width: Int, val height: Int)

/** Picture quality of the export. More bits for each pixel look better and make a larger file. */
enum class ExportQuality(val label: String, val bitsPerPixel: Float) {
    STANDARD("Standard", 0.08f),
    HIGH("High", 0.14f),
    MAXIMUM("Maximum", 0.22f)
}

/** HEVC reaches the same quality as H.264 with about two thirds of the data, but fewer apps play it. */
enum class ExportCodec(val label: String, val mimeType: String, val bitrateFactor: Float) {
    H264("H.264", "video/avc", 1f),
    HEVC("HEVC", "video/hevc", 0.65f)
}

data class ExportConfiguration(
    val projectId: String,
    val outputFormat: String = "mp4",
    val resolution: ExportResolution = ExportResolution.FHD_1080P,
    val targetBitrateBps: Int = 8_000_000,
    /** Upper limit. A video recorded at a lower frame rate keeps its own. */
    val frameRate: Int = 30,
    val quality: ExportQuality = ExportQuality.HIGH,
    val codec: ExportCodec = ExportCodec.H264,
    val burnSubtitles: Boolean = true,
    val exportSrtFile: Boolean = true,
    val exportVttFile: Boolean = false
) {
    /** Video bitrate the encoder is asked for at this frame size. */
    fun videoBitrateBps(frame: FrameSize): Int {
        val raw = frame.width.toDouble() * frame.height * frameRate * quality.bitsPerPixel * codec.bitrateFactor
        return raw.coerceIn(MIN_VIDEO_BITRATE_BPS.toDouble(), MAX_VIDEO_BITRATE_BPS.toDouble()).toInt()
    }

    /** Largest file the export should produce, in bytes: video plus sound for the whole duration. */
    fun estimatedMaxBytes(frame: FrameSize, durationMs: Long): Long =
        (videoBitrateBps(frame).toLong() + AUDIO_BITRATE_BPS) * durationMs / 1000 / 8

    private companion object {
        const val MIN_VIDEO_BITRATE_BPS = 1_000_000
        // Phone encoders become unreliable above this
        const val MAX_VIDEO_BITRATE_BPS = 80_000_000
        const val AUDIO_BITRATE_BPS = 192_000
    }
}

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
