package com.prernamittal.captiongenerator.media.rendering

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.util.Size
import androidx.annotation.OptIn
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BitmapOverlay
import androidx.media3.effect.FrameDropEffect
import androidx.media3.effect.OverlayEffect
import androidx.media3.effect.Presentation
import androidx.media3.effect.TextureOverlay
import androidx.media3.transformer.Composition
import androidx.media3.transformer.DefaultEncoderFactory
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import androidx.media3.transformer.VideoEncoderSettings
import com.prernamittal.captiongenerator.domain.models.ExportConfiguration
import com.prernamittal.captiongenerator.domain.models.VideoProject
import com.google.common.collect.ImmutableList
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

/**
 * Burns the captions into the video with Media3 Transformer, drawing every frame's caption with the
 * same [CaptionRenderer] as the editor preview, and saves the MP4 to Movies/OfflineCaptions.
 * Size, frame rate, quality and codec come from the [ExportConfiguration].
 */
@OptIn(UnstableApi::class)
class TransformerVideoExporter(
    private val context: Context
) : VideoExporter {

    override suspend fun exportVideoWithSubtitles(
        config: ExportConfiguration,
        project: VideoProject,
        onProgress: (Float) -> Unit
    ): Result<String> {
        val fileName = "CaptionGen_${System.currentTimeMillis()}.mp4"
        val tempFile = File(context.cacheDir, fileName)
        return try {
            onProgress(0.02f)
            val source = withContext(Dispatchers.IO) { readSource(Uri.parse(project.sourceVideoUri)) }
            val target = config.resolution.frameFor(source.width, source.height)
            transform(
                project = project,
                config = config,
                frame = Size(target.width, target.height),
                // Frames are dropped only when the video is clearly faster than the chosen rate
                dropFramesTo = config.frameRate.takeIf { source.frameRate > it + 1f },
                bitrateBps = config.videoBitrateBps(target),
                target = tempFile
            ) { onProgress(0.02f + it * 0.93f) }
            val savedTo = withContext(Dispatchers.IO) { saveVideoToGallery(tempFile, fileName) }
            onProgress(1f)
            Result.success(savedTo)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            // The cause names codecs and files, so it only goes to the log
            Log.e(TAG, "Export failed", e)
            Result.failure(IOException("Could not export this video. Please try again.", e))
        } finally {
            tempFile.delete()
        }
    }

    // Transformer must be driven from a thread with a Looper
    private suspend fun transform(
        project: VideoProject,
        config: ExportConfiguration,
        frame: Size,
        dropFramesTo: Int?,
        bitrateBps: Int,
        target: File,
        onProgress: (Float) -> Unit
    ) = withContext(Dispatchers.Main) {
        val finished = CompletableDeferred<Unit>()
        val transformer = Transformer.Builder(context)
            .setVideoMimeType(config.codec.mimeType)
            // If the phone cannot encode exactly this, the factory picks the nearest setting it can
            .setEncoderFactory(
                DefaultEncoderFactory.Builder(context)
                    .setRequestedVideoEncoderSettings(
                        VideoEncoderSettings.Builder().setBitrate(bitrateBps).build()
                    )
                    .build()
            )
            .addListener(object : Transformer.Listener {
                override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                    finished.complete(Unit)
                }

                override fun onError(
                    composition: Composition,
                    exportResult: ExportResult,
                    exportException: ExportException
                ) {
                    finished.completeExceptionally(exportException)
                }
            })
            .build()

        val videoEffects = ImmutableList.builder<Effect>().apply {
            if (dropFramesTo != null) add(FrameDropEffect.createDefaultFrameDropEffect(dropFramesTo.toFloat()))
            add(Presentation.createForWidthAndHeight(frame.width, frame.height, Presentation.LAYOUT_SCALE_TO_FIT))
            add(OverlayEffect(ImmutableList.of<TextureOverlay>(CaptionOverlay(project, frame))))
        }.build()
        val item = EditedMediaItem.Builder(MediaItem.fromUri(Uri.parse(project.sourceVideoUri)))
            .setEffects(Effects(ImmutableList.of(), videoEffects))
            .build()

        try {
            transformer.start(item, target.absolutePath)
            val progress = ProgressHolder()
            while (!finished.isCompleted) {
                if (transformer.getProgress(progress) == Transformer.PROGRESS_STATE_AVAILABLE) {
                    onProgress(progress.progress / 100f)
                }
                delay(200)
            }
            finished.await()
        } finally {
            if (!finished.isCompleted) transformer.cancel()
        }
    }

    /** A transparent, frame-sized layer holding the caption for the frame being encoded. */
    private inner class CaptionOverlay(
        private val project: VideoProject,
        private val frame: Size
    ) : BitmapOverlay() {
        private val renderer = CaptionRenderer(context)

        // Alternating between two bitmaps makes sure each redraw is uploaded to the GPU
        private val buffers = Array(2) { Bitmap.createBitmap(frame.width, frame.height, Bitmap.Config.ARGB_8888) }
        private var next = 0

        override fun getBitmap(presentationTimeUs: Long): Bitmap {
            val bitmap = buffers[next]
            next = 1 - next
            bitmap.eraseColor(Color.TRANSPARENT)
            renderer.draw(
                Canvas(bitmap),
                frame.width.toFloat(),
                frame.height.toFloat(),
                project,
                presentationTimeUs / 1000
            )
            return bitmap
        }
    }

    private class Source(val width: Int, val height: Int, val frameRate: Float)

    /** Upright size and frame rate of the video. The frame rate is 0 when the file does not state it. */
    private fun readSource(video: Uri): Source {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, video)
            fun read(key: Int) = retriever.extractMetadata(key)?.toLongOrNull() ?: 0L
            val w = read(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH).toInt()
            val h = read(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT).toInt()
            if (w <= 0 || h <= 0) throw IOException("Unknown video size")
            val turned = read(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION) % 180 != 0L

            // Counting the frames is exact; the rate written in the file is often missing or rounded
            val durationMs = read(MediaMetadataRetriever.METADATA_KEY_DURATION)
            val frames = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                read(MediaMetadataRetriever.METADATA_KEY_VIDEO_FRAME_COUNT)
            } else {
                0L
            }
            val frameRate = if (frames > 0 && durationMs > 0) frames * 1000f / durationMs else readFrameRate(video)
            return Source(if (turned) h else w, if (turned) w else h, frameRate)
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun readFrameRate(video: Uri): Float {
        val extractor = MediaExtractor()
        return try {
            extractor.setDataSource(context, video, null)
            (0 until extractor.trackCount)
                .map { extractor.getTrackFormat(it) }
                .firstOrNull { it.getString(MediaFormat.KEY_MIME)?.startsWith("video/") == true }
                ?.takeIf { it.containsKey(MediaFormat.KEY_FRAME_RATE) }
                // Some files store the rate as a whole number and some as a decimal
                ?.let { format ->
                    runCatching { format.getInteger(MediaFormat.KEY_FRAME_RATE).toFloat() }
                        .getOrElse { format.getFloat(MediaFormat.KEY_FRAME_RATE) }
                }
                ?: 0f
        } catch (e: Exception) {
            0f
        } finally {
            runCatching { extractor.release() }
        }
    }

    private suspend fun saveVideoToGallery(source: File, title: String): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, title)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/OfflineCaptions")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
            val collection = MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            val item = context.contentResolver.insert(collection, values)
                ?: throw IOException("Could not create MediaStore entry in Movies")
            val output = context.contentResolver.openOutputStream(item)
                ?: throw IOException("Could not open $item")
            output.use { out -> source.inputStream().use { it.copyTo(out) } }

            values.clear()
            values.put(MediaStore.Video.Media.IS_PENDING, 0)
            context.contentResolver.update(item, values, null, null)
            return item.toString()
        }
        val movies = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES)
        val folder = File(movies, "OfflineCaptions").apply { mkdirs() }
        val destination = File(folder, title)
        source.copyTo(destination, overwrite = true)
        return scan(destination)
    }

    /** Registers the file with the gallery and returns a uri that other apps are allowed to open. */
    private suspend fun scan(file: File): String = suspendCoroutine { continuation ->
        MediaScannerConnection.scanFile(context, arrayOf(file.absolutePath), arrayOf("video/mp4")) { path, uri ->
            continuation.resume(uri?.toString() ?: path)
        }
    }

    private companion object {
        const val TAG = "VideoExporter"
    }
}
