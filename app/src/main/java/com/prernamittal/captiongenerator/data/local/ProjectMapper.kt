package com.prernamittal.captiongenerator.data.local

import com.prernamittal.captiongenerator.domain.models.AnimationType
import com.prernamittal.captiongenerator.domain.models.CaptionAnimation
import com.prernamittal.captiongenerator.domain.models.CaptionSegment
import com.prernamittal.captiongenerator.domain.models.CaptionStyle
import com.prernamittal.captiongenerator.domain.models.ProjectStatus
import com.prernamittal.captiongenerator.domain.models.RecognizedWord
import com.prernamittal.captiongenerator.domain.models.VideoProject
import org.json.JSONArray
import org.json.JSONObject

object ProjectMapper {

    fun toEntity(domain: VideoProject): ProjectEntity {
        return ProjectEntity(
            id = domain.id,
            name = domain.name,
            sourceVideoUri = domain.sourceVideoUri,
            createdAtEpochMs = domain.createdAtEpochMs,
            modifiedAtEpochMs = domain.modifiedAtEpochMs,
            durationMs = domain.durationMs,
            width = domain.width,
            height = domain.height,
            selectedLanguageCode = domain.selectedLanguageCode,
            selectedModelId = domain.selectedModelId,
            status = domain.status.name,
            segmentsJson = serializeSegments(domain.segments),
            styleJson = serializeStyle(domain.style),
            animationJson = serializeAnimation(domain.animation)
        )
    }

    fun toDomain(entity: ProjectEntity): VideoProject {
        return VideoProject(
            id = entity.id,
            name = entity.name,
            sourceVideoUri = entity.sourceVideoUri,
            createdAtEpochMs = entity.createdAtEpochMs,
            modifiedAtEpochMs = entity.modifiedAtEpochMs,
            durationMs = entity.durationMs,
            width = entity.width,
            height = entity.height,
            selectedLanguageCode = entity.selectedLanguageCode,
            selectedModelId = entity.selectedModelId,
            status = try { ProjectStatus.valueOf(entity.status) } catch (e: Exception) { ProjectStatus.DRAFT },
            segments = deserializeSegments(entity.segmentsJson),
            style = deserializeStyle(entity.styleJson),
            animation = deserializeAnimation(entity.animationJson)
        )
    }

    private fun serializeSegments(segments: List<CaptionSegment>): String {
        val array = JSONArray()
        for (seg in segments) {
            val segObj = JSONObject().apply {
                put("id", seg.id)
                put("text", seg.text)
                put("startMs", seg.startMs)
                put("endMs", seg.endMs)
                seg.speakerTag?.let { put("speakerTag", it) }

                val wordsArray = JSONArray()
                for (w in seg.words) {
                    val wObj = JSONObject().apply {
                        put("id", w.id)
                        put("text", w.text)
                        put("startMs", w.startMs)
                        put("endMs", w.endMs)
                        put("confidence", w.confidence.toDouble())
                    }
                    wordsArray.put(wObj)
                }
                put("words", wordsArray)
            }
            array.put(segObj)
        }
        return array.toString()
    }

    private fun deserializeSegments(json: String): List<CaptionSegment> {
        if (json.isBlank()) return emptyList()
        val list = mutableListOf<CaptionSegment>()
        return try {
            val array = JSONArray(json)
            for (i in 0 until array.length()) {
                val segObj = array.getJSONObject(i)
                val wordsList = mutableListOf<RecognizedWord>()
                val wordsArray = segObj.optJSONArray("words")
                if (wordsArray != null) {
                    for (j in 0 until wordsArray.length()) {
                        val wObj = wordsArray.getJSONObject(j)
                        wordsList.add(
                            RecognizedWord(
                                id = wObj.getString("id"),
                                text = wObj.getString("text"),
                                startMs = wObj.getLong("startMs"),
                                endMs = wObj.getLong("endMs"),
                                confidence = wObj.optDouble("confidence", 1.0).toFloat()
                            )
                        )
                    }
                }
                list.add(
                    CaptionSegment(
                        id = segObj.getString("id"),
                        text = segObj.getString("text"),
                        startMs = segObj.getLong("startMs"),
                        endMs = segObj.getLong("endMs"),
                        words = wordsList,
                        speakerTag = if (segObj.has("speakerTag")) segObj.getString("speakerTag") else null
                    )
                )
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun serializeStyle(style: CaptionStyle): String {
        return JSONObject().apply {
            put("fontName", style.fontName)
            put("fontSizeSp", style.fontSizeSp.toDouble())
            put("primaryColorHex", style.primaryColorHex)
            put("highlightColorHex", style.highlightColorHex)
            put("strokeColorHex", style.strokeColorHex)
            put("strokeWidthDp", style.strokeWidthDp.toDouble())
            put("shadowColorHex", style.shadowColorHex)
            put("shadowRadiusDp", style.shadowRadiusDp.toDouble())
            put("backgroundColorHex", style.backgroundColorHex)
            put("cornerRadiusDp", style.cornerRadiusDp.toDouble())
            put("boxBorderColorHex", style.boxBorderColorHex)
            put("verticalPositionBias", style.verticalPositionBias.toDouble())
            put("horizontalOffsetFraction", style.horizontalOffsetFraction.toDouble())
            put("isUppercase", style.isUppercase)
            put("maxLines", style.maxLines)
            put("textAlign", style.textAlign)
        }.toString()
    }

    private fun deserializeStyle(json: String): CaptionStyle {
        if (json.isBlank()) return CaptionStyle()
        return try {
            val obj = JSONObject(json)
            CaptionStyle(
                fontName = obj.optString("fontName", "Inter"),
                fontSizeSp = obj.optDouble("fontSizeSp", 22.0).toFloat(),
                primaryColorHex = obj.optLong("primaryColorHex", 0xFFFFFFFF),
                highlightColorHex = obj.optLong("highlightColorHex", 0xFF00E5FF),
                strokeColorHex = obj.optLong("strokeColorHex", 0xFF000000),
                strokeWidthDp = obj.optDouble("strokeWidthDp", 2.5).toFloat(),
                shadowColorHex = obj.optLong("shadowColorHex", 0xAA000000),
                shadowRadiusDp = obj.optDouble("shadowRadiusDp", 4.0).toFloat(),
                backgroundColorHex = obj.optLong("backgroundColorHex", 0x66000000),
                cornerRadiusDp = obj.optDouble("cornerRadiusDp", 8.0).toFloat(),
                boxBorderColorHex = obj.optLong("boxBorderColorHex", 0L),
                verticalPositionBias = obj.optDouble("verticalPositionBias", 0.85).toFloat(),
                horizontalOffsetFraction = obj.optDouble("horizontalOffsetFraction", 0.0).toFloat(),
                isUppercase = obj.optBoolean("isUppercase", false),
                maxLines = obj.optInt("maxLines", 2),
                textAlign = obj.optString("textAlign", "center")
            )
        } catch (e: Exception) {
            CaptionStyle()
        }
    }

    private fun serializeAnimation(anim: CaptionAnimation): String {
        return JSONObject().apply {
            put("type", anim.type.name)
            put("durationPerWordMs", anim.durationPerWordMs)
            put("activeScaleMultiplier", anim.activeScaleMultiplier.toDouble())
        }.toString()
    }

    private fun deserializeAnimation(json: String): CaptionAnimation {
        if (json.isBlank()) return CaptionAnimation()
        return try {
            val obj = JSONObject(json)
            val typeStr = obj.optString("type", AnimationType.KARAOKE_HIGHLIGHT.name)
            CaptionAnimation(
                type = try { AnimationType.valueOf(typeStr) } catch (e: Exception) { AnimationType.KARAOKE_HIGHLIGHT },
                durationPerWordMs = obj.optLong("durationPerWordMs", 200L),
                activeScaleMultiplier = obj.optDouble("activeScaleMultiplier", 1.15).toFloat()
            )
        } catch (e: Exception) {
            CaptionAnimation()
        }
    }
}
