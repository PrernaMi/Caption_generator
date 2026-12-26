package com.prernamittal.captiongenerator.data.local

import android.content.Context
import android.util.Log
import com.prernamittal.captiongenerator.domain.models.CaptionAnimation
import com.prernamittal.captiongenerator.domain.models.CaptionStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

/** A caption look the user saved to use again on other videos. */
data class StyleTemplate(
    val id: String,
    val name: String,
    val style: CaptionStyle,
    val animation: CaptionAnimation
)

/** Saved style templates, kept in one small file in the app's storage. */
class StyleTemplateStore(context: Context) {

    private val file = File(context.filesDir, "style_templates.json")

    suspend fun load(): List<StyleTemplate> = withContext(Dispatchers.IO) { read() }

    /** Where a caption sits belongs to one video, so a template does not carry it. */
    suspend fun add(name: String, style: CaptionStyle, animation: CaptionAnimation): List<StyleTemplate> =
        withContext(Dispatchers.IO) {
            val template = StyleTemplate(UUID.randomUUID().toString(), name.trim().take(MAX_NAME_LENGTH), style, animation)
            (listOf(template) + read()).take(MAX_TEMPLATES).also(::write)
        }

    suspend fun delete(id: String): List<StyleTemplate> = withContext(Dispatchers.IO) {
        read().filterNot { it.id == id }.also(::write)
    }

    private fun read(): List<StyleTemplate> {
        if (!file.exists()) return emptyList()
        return try {
            val array = JSONArray(file.readText())
            (0 until array.length()).mapNotNull { index ->
                val item = array.getJSONObject(index)
                val (style, animation) = ProjectMapper.styleFromJson(item.getString("look")) ?: return@mapNotNull null
                StyleTemplate(item.getString("id"), item.getString("name"), style, animation)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Could not read the saved templates", e)
            emptyList()
        }
    }

    private fun write(templates: List<StyleTemplate>) {
        val array = JSONArray()
        templates.forEach { template ->
            array.put(JSONObject().apply {
                put("id", template.id)
                put("name", template.name)
                put("look", ProjectMapper.styleToJson(template.style, template.animation))
            })
        }
        // Written to a second file first, so a crash cannot leave half a file behind
        val partial = File(file.parentFile, file.name + ".part")
        partial.writeText(array.toString())
        if (!partial.renameTo(file)) {
            file.writeText(array.toString())
            partial.delete()
        }
    }

    companion object {
        const val MAX_TEMPLATES = 30
        const val MAX_NAME_LENGTH = 30
        private const val TAG = "StyleTemplateStore"
    }
}

/**
 * The saved look applied to a caption style. The caption keeps its own place on the video.
 */
fun StyleTemplate.applyTo(current: CaptionStyle): CaptionStyle = style.copy(
    verticalPositionBias = current.verticalPositionBias,
    horizontalOffsetFraction = current.horizontalOffsetFraction
)
