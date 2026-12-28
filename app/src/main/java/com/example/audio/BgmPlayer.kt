package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import androidx.annotation.RawRes

/**
 * Looping background music player backed by MediaPlayer for local raw MP3 assets.
 * Automatically stays synchronized with mute state and Activity lifecycle pauses.
 */
class BgmPlayer(context: Context) {
    private val appContext = context.applicationContext
    private val audioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
        .build()

    private var mediaPlayer: MediaPlayer? = null
    private var activeResId: Int? = null
    private var isAppPaused: Boolean = false

    var isMuted: Boolean = false
        set(value) {
            field = value
            if (value) {
                pauseInternal()
            } else {
                resumeIfAllowed()
            }
        }

    fun play(@RawRes resId: Int, volume: Float = DEFAULT_BGM_VOLUME) {
        stop()
        activeResId = resId
        val clampedVolume = volume.coerceIn(0f, 1f)
        val player = runCatching {
            MediaPlayer.create(
                appContext,
                resId,
                audioAttributes,
                AudioManager.AUDIO_SESSION_ID_GENERATE,
            )
        }.getOrNull() ?: return

        mediaPlayer = player
        runCatching {
            player.isLooping = true
            player.setVolume(clampedVolume, clampedVolume)
            if (!isMuted && !isAppPaused) {
                player.start()
            }
        }.onFailure {
            stop()
        }
    }

    fun stop() {
        activeResId = null
        val player = mediaPlayer
        mediaPlayer = null
        if (player != null) {
            runCatching {
                if (player.isPlaying) {
                    player.stop()
                }
            }
            runCatching { player.release() }
        }
    }

    fun onAppPause() {
        isAppPaused = true
        pauseInternal()
    }

    fun onAppResume() {
        isAppPaused = false
        resumeIfAllowed()
    }

    fun release() {
        stop()
    }

    private fun pauseInternal() {
        val player = mediaPlayer ?: return
        runCatching {
            if (player.isPlaying) {
                player.pause()
            }
        }
    }

    private fun resumeIfAllowed() {
        if (isMuted || isAppPaused || activeResId == null) return
        val player = mediaPlayer ?: return
        runCatching {
            if (!player.isPlaying) {
                player.start()
            }
        }
    }

    companion object {
        // Lowered so Neru-sensei's spoken voice and SFX cut through clearly above the hot-mastered BGM.
        private const val DEFAULT_BGM_VOLUME = 0.15f
    }
}
