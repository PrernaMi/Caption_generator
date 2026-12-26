package com.prernamittal.captiongenerator.domain.models

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExportModelsTest {

    @Test
    fun `upright video gets the chosen short side and keeps its shape`() {
        assertEquals(FrameSize(1080, 1920), ExportResolution.FHD_1080P.frameFor(720, 1280))
        assertEquals(FrameSize(720, 1280), ExportResolution.SD_720P.frameFor(2160, 3840))
    }

    @Test
    fun `landscape video gets the chosen short side as its height`() {
        assertEquals(FrameSize(2560, 1440), ExportResolution.QHD_1440P.frameFor(1920, 1080))
    }

    @Test
    fun `frame sides are always even`() {
        val frame = ExportResolution.SD_720P.frameFor(1000, 1777)
        assertEquals(0, frame.width % 2)
        assertEquals(0, frame.height % 2)
    }

    @Test
    fun `unknown source size falls back to an upright frame`() {
        assertEquals(FrameSize(1080, 1920), ExportResolution.FHD_1080P.frameFor(0, 0))
    }

    @Test
    fun `higher quality and frame rate ask for more bitrate and HEVC for less`() {
        val frame = FrameSize(1080, 1920)
        val base = ExportConfiguration(projectId = "p")
        val standard = base.copy(quality = ExportQuality.STANDARD).videoBitrateBps(frame)
        val high = base.videoBitrateBps(frame)
        val maximum = base.copy(quality = ExportQuality.MAXIMUM).videoBitrateBps(frame)
        assertTrue(standard < high && high < maximum)
        assertTrue(base.copy(frameRate = 60).videoBitrateBps(frame) > high)
        assertTrue(base.copy(codec = ExportCodec.HEVC).videoBitrateBps(frame) < high)
    }

    @Test
    fun `bitrate stays inside the limits encoders handle`() {
        val huge = ExportConfiguration(projectId = "p", frameRate = 60, quality = ExportQuality.MAXIMUM)
            .videoBitrateBps(FrameSize(2160, 3840))
        assertEquals(80_000_000, huge)
        val tiny = ExportConfiguration(projectId = "p", quality = ExportQuality.STANDARD)
            .videoBitrateBps(FrameSize(160, 120))
        assertEquals(1_000_000, tiny)
    }

    @Test
    fun `estimated size is bitrate times duration`() {
        val frame = FrameSize(1080, 1920)
        val config = ExportConfiguration(projectId = "p")
        val expected = (config.videoBitrateBps(frame) + 192_000L) * 10 / 8
        assertEquals(expected, config.estimatedMaxBytes(frame, durationMs = 10_000))
    }
}
