package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaMetadataRetriever
import android.media.SoundPool
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/**
 * Low-latency SoundPool player for Neru-sensei's multiplication voice clips
 * (q_LxR.mp3 for question chants and ans_XX.mp3 for spoken answers).
 * Dynamically discovers bundled clips in res/raw so new tables activate automatically.
 */
class KukuVoicePlayer(context: Context) {
    private val appContext = context.applicationContext
    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(2)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build(),
        )
        .build()

    private val questionSoundIds = HashMap<String, Int>()
    private val answerSoundIds = HashMap<Int, Int>()
    private val answerDurationsMs = HashMap<Int, Long>()
    private val loadedIds = ConcurrentHashMap.newKeySet<Int>()

    @Volatile
    private var activeStreamId: Int = 0

    @Volatile
    var isMuted: Boolean = false
        set(value) {
            field = value
            if (value) stopAll()
        }

    @Volatile
    var volume: Float = 1.0f

    @Volatile
    var isEnabled: Boolean = true
        set(value) {
            field = value
            if (!value) stopAll()
        }

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loadedIds.add(sampleId)
            }
        }
        val res = appContext.resources
        val pkg = appContext.packageName
        val uniqueProducts = HashSet<Int>()
        for (left in 1..9) {
            for (right in 1..9) {
                uniqueProducts.add(left * right)
                val qName = "q_${left}x$right"
                val qResId = res.getIdentifier(qName, "raw", pkg)
                if (qResId != 0) {
                    val soundId = runCatching { soundPool.load(appContext, qResId, 1) }.getOrNull()
                    if (soundId != null && soundId != 0) {
                        questionSoundIds[qName] = soundId
                    }
                }
            }
        }
        val retriever = MediaMetadataRetriever()
        try {
            for (product in uniqueProducts) {
                val aName = String.format(Locale.US, "ans_%02d", product)
                val aResId = res.getIdentifier(aName, "raw", pkg)
                if (aResId != 0) {
                    val soundId = runCatching { soundPool.load(appContext, aResId, 1) }.getOrNull()
                    if (soundId != null && soundId != 0) {
                        answerSoundIds[product] = soundId
                    }
                    val durationMs = runCatching {
                        val afd = res.openRawResourceFd(aResId)
                        afd.use {
                            retriever.setDataSource(it.fileDescriptor, it.startOffset, it.length)
                            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                                ?.toLongOrNull()
                        }
                    }.getOrNull()
                    if (durationMs != null && durationMs > 0L) {
                        answerDurationsMs[product] = durationMs
                    }
                }
            }
        } finally {
            runCatching { retriever.release() }
        }
    }

    fun hasQuestionVoice(left: Int, right: Int): Boolean {
        return questionSoundIds.containsKey("q_${left}x$right")
    }

    fun hasAnswerVoice(answer: Int): Boolean {
        return answerSoundIds.containsKey(answer)
    }

    fun getAnswerDurationMs(answer: Int): Long {
        return answerDurationsMs[answer] ?: DEFAULT_ANSWER_DURATION_MS
    }

    fun playQuestion(left: Int, right: Int): Boolean {
        if (isMuted || !isEnabled) return false
        val soundId = questionSoundIds["q_${left}x$right"] ?: return false
        return playLoaded(soundId)
    }

    fun playAnswer(answer: Int): Boolean {
        if (isMuted || !isEnabled) return false
        val soundId = answerSoundIds[answer] ?: return false
        return playLoaded(soundId)
    }

    private fun playLoaded(soundId: Int): Boolean {
        if (!loadedIds.contains(soundId)) return false
        stopAll()
        val vol = volume.coerceIn(0f, 1f)
        val streamId = runCatching {
            soundPool.play(soundId, vol, vol, 2, 0, 1.0f)
        }.getOrDefault(0)
        if (streamId != 0) {
            activeStreamId = streamId
            return true
        }
        return false
    }

    fun stopAll() {
        val stream = activeStreamId
        if (stream != 0) {
            activeStreamId = 0
            runCatching { soundPool.stop(stream) }
        }
    }

    fun release() {
        stopAll()
        loadedIds.clear()
        questionSoundIds.clear()
        answerSoundIds.clear()
        answerDurationsMs.clear()
        runCatching { soundPool.release() }
    }

    companion object {
        private const val DEFAULT_ANSWER_DURATION_MS = 950L
    }
}
