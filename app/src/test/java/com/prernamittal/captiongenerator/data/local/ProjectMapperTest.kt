package com.prernamittal.captiongenerator.data.local

import com.prernamittal.captiongenerator.domain.models.AnimationType
import com.prernamittal.captiongenerator.domain.models.CaptionAnimation
import com.prernamittal.captiongenerator.domain.models.CaptionSegment
import com.prernamittal.captiongenerator.domain.models.CaptionStyle
import com.prernamittal.captiongenerator.domain.models.ProjectStatus
import com.prernamittal.captiongenerator.domain.models.RecognizedWord
import com.prernamittal.captiongenerator.domain.models.VideoProject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ProjectMapperTest {

    @Test
    fun projectMapper_convertsDomainToEntityAndBack_withFullFidelity() {
        val word1 = RecognizedWord(
            id = "w1",
            text = "Welcome",
            startMs = 0,
            endMs = 500,
            confidence = 0.98f
        )
        val word2 = RecognizedWord(
            id = "w2",
            text = "back",
            startMs = 520,
            endMs = 900,
            confidence = 0.95f
        )
        val segment = CaptionSegment(
            id = "seg-1",
            text = "Welcome back",
            startMs = 0,
            endMs = 900,
            words = listOf(word1, word2),
            speakerTag = "Speaker 1"
        )
        val style = CaptionStyle(
            fontName = "Inter",
            fontSizeSp = 24f,
            primaryColorHex = 0xFFFFFFFF,
            highlightColorHex = 0xFF00E5FF,
            strokeWidthDp = 3f,
            maxLines = 2
        )
        val animation = CaptionAnimation(
            type = AnimationType.KARAOKE_HIGHLIGHT,
            durationPerWordMs = 250L,
            activeScaleMultiplier = 1.2f
        )

        val domain = VideoProject(
            id = "proj-123",
            name = "Travel Vlog Episode 1",
            sourceVideoUri = "content://media/external/video/media/100",
            durationMs = 60000L,
            width = 1920,
            height = 1080,
            selectedLanguageCode = "en",
            selectedModelId = "whisper-tiny-en",
            segments = listOf(segment),
            style = style,
            animation = animation,
            status = ProjectStatus.READY_FOR_EDITING
        )

        val entity = ProjectMapper.toEntity(domain)
        assertEquals("proj-123", entity.id)
        assertEquals("Travel Vlog Episode 1", entity.name)
        assertEquals(ProjectStatus.READY_FOR_EDITING.name, entity.status)

        val restored = ProjectMapper.toDomain(entity)
        assertEquals(domain.id, restored.id)
        assertEquals(domain.name, restored.name)
        assertEquals(domain.sourceVideoUri, restored.sourceVideoUri)
        assertEquals(domain.status, restored.status)
        assertEquals(1, restored.segments.size)

        val restoredSeg = restored.segments.first()
        assertEquals("Welcome back", restoredSeg.text)
        assertEquals("Speaker 1", restoredSeg.speakerTag)
        assertEquals(2, restoredSeg.words.size)
        assertEquals("Welcome", restoredSeg.words[0].text)
        assertEquals(0.98f, restoredSeg.words[0].confidence, 0.01f)

        assertEquals(24f, restored.style.fontSizeSp, 0.1f)
        assertEquals(0xFF00E5FF, restored.style.highlightColorHex)
        assertEquals(AnimationType.KARAOKE_HIGHLIGHT, restored.animation.type)
        assertEquals(1.2f, restored.animation.activeScaleMultiplier, 0.01f)
    }

    @Test
    fun projectSettingsAddedLater_surviveARoundTrip() {
        val project = VideoProject(
            id = "p",
            name = "Clip",
            sourceVideoUri = "file:///clip.mp4",
            segments = listOf(
                CaptionSegment(
                    id = "s",
                    text = "namaste dosto",
                    startMs = 0,
                    endMs = 1_000,
                    words = listOf(
                        RecognizedWord("w0", "namaste", 0, 500, emphasized = true),
                        RecognizedWord("w1", "dosto", 500, 1_000)
                    ),
                    translation = "hello friends"
                )
            ),
            canvasRatio = com.prernamittal.captiongenerator.domain.models.CanvasRatio.SQUARE,
            fillCanvas = true,
            trimStartMs = 1_500,
            trimEndMs = 9_000,
            captionLanguageMode = com.prernamittal.captiongenerator.domain.models.CaptionLanguageMode.BOTH,
            audio = com.prernamittal.captiongenerator.domain.models.ProjectAudio(
                originalVolume = 0.25f,
                voiceOver = com.prernamittal.captiongenerator.domain.models.AudioTrack("file:///voice", "voice.m4a", 0.8f),
                music = com.prernamittal.captiongenerator.domain.models.AudioTrack("file:///music", "song.mp3", 0.35f)
            )
        )
        assertEquals(project, ProjectMapper.toDomain(ProjectMapper.toEntity(project)))
    }

    @Test
    fun aRowSavedBeforeTheNewSettings_loadsWithDefaults() {
        val entity = ProjectMapper.toEntity(VideoProject(id = "old", name = "Old", sourceVideoUri = "file:///old.mp4"))
            .copy(extrasJson = "{}")
        val loaded = ProjectMapper.toDomain(entity)
        assertEquals(com.prernamittal.captiongenerator.domain.models.CanvasRatio.ORIGINAL, loaded.canvasRatio)
        assertEquals(0L, loaded.trimEndMs)
        assertEquals(1f, loaded.audio.originalVolume)
        assertEquals(null, loaded.audio.music)
        assertEquals(false, loaded.isTrimmed)
    }

    @Test
    fun aSavedLook_readsBackTheSame() {
        val style = CaptionStyle(fontName = "Poppins", fontSizeSp = 31f, isUppercase = true, highlightColorHex = 0xFFFFD60AL)
        val animation = CaptionAnimation(type = AnimationType.POP_IN)
        assertEquals(style to animation, ProjectMapper.styleFromJson(ProjectMapper.styleToJson(style, animation)))
        assertEquals(null, ProjectMapper.styleFromJson("not json"))
    }
}
