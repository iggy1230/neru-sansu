package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * Arcade sound effects combining a SoundPool cat-meow attack sample (R.raw.cat_nya)
 * with lightweight procedural 8-bit chiptune effects synthesized via AudioTrack.
 */
class RetroSoundPlayer(context: Context) {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()

    @Volatile
    private var catMeowLoaded = false
    private val catMeowSoundId: Int

    @Volatile
    var isMuted: Boolean = false

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0 && sampleId == catMeowSoundId) {
                catMeowLoaded = true
            }
        }
        catMeowSoundId = soundPool.load(context.applicationContext, R.raw.cat_nya, 1)
    }

    private enum class Wave { SQUARE, SINE, TRIANGLE, NOISE }

    private data class Note(
        val freqStart: Double,
        val freqEnd: Double = freqStart,
        val durationMs: Int,
        val volume: Float = 0.25f,
        val wave: Wave = Wave.SQUARE,
        val delayMs: Int = 0,
    )

    fun playTap() {
        playSequence(
            listOf(Note(freqStart = 720.0, freqEnd = 560.0, durationMs = 35, volume = 0.14f, wave = Wave.TRIANGLE)),
        )
    }

    fun playErase() {
        playSequence(
            listOf(Note(freqStart = 320.0, freqEnd = 220.0, durationMs = 45, volume = 0.14f, wave = Wave.TRIANGLE)),
        )
    }

    fun playCatMeow(rate: Float = 1.0f, volume: Float = 0.95f) {
        if (isMuted || !catMeowLoaded) return
        soundPool.play(catMeowSoundId, volume, volume, 1, 0, rate.coerceIn(0.5f, 2.0f))
    }

    fun playCorrect() {
        if (catMeowLoaded) {
            playCatMeow(rate = 1.0f, volume = 0.95f)
        } else {
            playSequence(
                listOf(
                    Note(freqStart = 523.25, durationMs = 70, volume = 0.22f, wave = Wave.SQUARE),
                    Note(freqStart = 659.25, durationMs = 70, volume = 0.22f, wave = Wave.SQUARE, delayMs = 60),
                    Note(freqStart = 783.99, durationMs = 130, volume = 0.24f, wave = Wave.SQUARE, delayMs = 120),
                ),
            )
        }
    }

    fun playCritical() {
        if (catMeowLoaded) {
            playCatMeow(rate = 1.16f, volume = 1.0f)
        }
        playCriticalChime()
    }

    fun playCriticalChime() {
        playSequence(
            listOf(
                Note(freqStart = 880.00, durationMs = 55, volume = 0.16f, wave = Wave.SQUARE, delayMs = 40),
                Note(freqStart = 1174.66, durationMs = 65, volume = 0.18f, wave = Wave.SQUARE, delayMs = 90),
                Note(freqStart = 1567.98, durationMs = 130, volume = 0.18f, wave = Wave.SINE, delayMs = 145),
            ),
        )
    }

    fun playWrong() {
        playSequence(
            listOf(
                Note(freqStart = 210.0, freqEnd = 160.0, durationMs = 120, volume = 0.24f, wave = Wave.SQUARE),
                Note(freqStart = 165.0, freqEnd = 120.0, durationMs = 190, volume = 0.22f, wave = Wave.SQUARE, delayMs = 110),
            ),
        )
    }

    fun playLevelUp() {
        playSequence(
            listOf(
                Note(freqStart = 523.25, durationMs = 75, volume = 0.22f, wave = Wave.SQUARE),
                Note(freqStart = 659.25, durationMs = 75, volume = 0.22f, wave = Wave.SQUARE, delayMs = 75),
                Note(freqStart = 783.99, durationMs = 75, volume = 0.22f, wave = Wave.SQUARE, delayMs = 150),
                Note(freqStart = 1046.50, durationMs = 200, volume = 0.25f, wave = Wave.SQUARE, delayMs = 225),
            ),
        )
    }

    fun playSpecial() {
        playSequence(
            listOf(
                Note(freqStart = 320.0, freqEnd = 1400.0, durationMs = 190, volume = 0.25f, wave = Wave.SQUARE),
                Note(freqStart = 240.0, freqEnd = 55.0, durationMs = 340, volume = 0.30f, wave = Wave.NOISE, delayMs = 170),
                Note(freqStart = 880.0, freqEnd = 1760.0, durationMs = 200, volume = 0.24f, wave = Wave.SINE, delayMs = 220),
                Note(freqStart = 1174.66, durationMs = 220, volume = 0.24f, wave = Wave.SQUARE, delayMs = 340),
            ),
        )
    }

    fun playClearFanfare() {
        playSequence(
            listOf(
                Note(freqStart = 523.25, durationMs = 95, volume = 0.22f, wave = Wave.SQUARE),
                Note(freqStart = 659.25, durationMs = 95, volume = 0.22f, wave = Wave.SQUARE, delayMs = 95),
                Note(freqStart = 783.99, durationMs = 95, volume = 0.22f, wave = Wave.SQUARE, delayMs = 190),
                Note(freqStart = 1046.50, durationMs = 280, volume = 0.26f, wave = Wave.SQUARE, delayMs = 285),
            ),
        )
    }

    fun release() {
        scope.cancel()
        runCatching { soundPool.release() }
    }

    private fun playSequence(notes: List<Note>) {
        if (isMuted) return
        scope.launch {
            runCatching {
                val totalMs = notes.maxOfOrNull { it.delayMs + it.durationMs } ?: return@launch
                val totalSamples = (sampleRate * totalMs / 1000).coerceAtLeast(1)
                val mixBuffer = DoubleArray(totalSamples)

                var noiseSeed = 1337L
                for (note in notes) {
                    val startSample = sampleRate * note.delayMs / 1000
                    val noteSamples = (sampleRate * note.durationMs / 1000).coerceAtLeast(1)
                    var phase = 0.0
                    for (i in 0 until noteSamples) {
                        val idx = startSample + i
                        if (idx >= totalSamples) break
                        val t = i.toDouble() / noteSamples
                        val freq = note.freqStart + (note.freqEnd - note.freqStart) * t
                        phase += freq / sampleRate
                        val raw = when (note.wave) {
                            Wave.SQUARE -> if (sin(2.0 * PI * phase) >= 0.0) 1.0 else -1.0
                            Wave.SINE -> sin(2.0 * PI * phase)
                            Wave.TRIANGLE -> {
                                val frac = phase - phase.toLong()
                                if (frac < 0.5) 4.0 * frac - 1.0 else 3.0 - 4.0 * frac
                            }
                            Wave.NOISE -> {
                                noiseSeed = (noiseSeed * 1103515245L + 12345L) and 0x7fffffffL
                                (noiseSeed.toDouble() / 0x7fffffffL) * 2.0 - 1.0
                            }
                        }
                        // Fast attack, smooth decay envelope to avoid clicking
                        val attack = (i / (sampleRate * 0.004)).coerceAtMost(1.0)
                        val release = ((noteSamples - i) / (sampleRate * 0.025)).coerceIn(0.0, 1.0)
                        val env = attack * release
                        mixBuffer[idx] += raw * note.volume * env
                    }
                }

                val pcm = ShortArray(totalSamples) { idx ->
                    (mixBuffer[idx].coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
                }
                val bufferBytes = pcm.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setBufferSizeInBytes(bufferBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val sleepMs = totalMs + 60L
                Thread.sleep(sleepMs)
                track.stop()
                track.release()
            }
        }
    }
}
