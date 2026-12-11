package com.prernamittal.captiongenerator.media.playback

import kotlinx.coroutines.flow.StateFlow

interface VideoPlayerManager {
    val currentPositionMs: StateFlow<Long>
    val durationMs: StateFlow<Long>
    val isPlaying: StateFlow<Boolean>

    fun initialize()
    fun loadVideo(uri: String)
    fun play()
    fun pause()
    fun seekTo(positionMs: Long)
    fun release()
}
