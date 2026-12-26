package com.prernamittal.captiongenerator.media.rendering

import android.media.MediaCodecList
import com.prernamittal.captiongenerator.domain.models.ExportCodec
import com.prernamittal.captiongenerator.domain.models.FrameSize

/** Tells which export settings this phone's video encoders can produce. */
object ExportSupport {

    fun canEncode(codec: ExportCodec, frame: FrameSize): Boolean {
        val longSide = maxOf(frame.width, frame.height)
        val shortSide = minOf(frame.width, frame.height)
        return encoderSizeChecks(codec).any { isSizeSupported ->
            // Many encoders list landscape sizes only and still encode the same frame upright
            isSizeSupported(longSide, shortSide) || isSizeSupported(shortSide, longSide)
        }
    }

    fun hasEncoder(codec: ExportCodec): Boolean = encoderSizeChecks(codec).isNotEmpty()

    private fun encoderSizeChecks(codec: ExportCodec): List<(Int, Int) -> Boolean> =
        runCatching {
            MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos
                .filter { it.isEncoder }
                .mapNotNull { info ->
                    val type = info.supportedTypes.firstOrNull { it.equals(codec.mimeType, ignoreCase = true) }
                    type?.let { info.getCapabilitiesForType(it).videoCapabilities }
                }
                .map { capabilities -> { w: Int, h: Int -> capabilities.isSizeSupported(w, h) } }
        }.getOrDefault(emptyList())
}
