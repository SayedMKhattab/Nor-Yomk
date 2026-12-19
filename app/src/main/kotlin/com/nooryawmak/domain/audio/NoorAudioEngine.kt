package com.nooryawmak.domain.audio

import android.content.Context
import android.media.audiofx.LoudnessEnhancer
import android.net.Uri
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.nooryawmak.data.model.AudioAvailability
import com.nooryawmak.data.model.AudioCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

data class AudioPlaybackState(
    val activeCategory: AudioCategory? = null,
    val activeTitle: String = "",
    val activeFileName: String = "",
    val isPlaying: Boolean = false,
    val missingFileErrorAr: String? = null
)

/**
 * Strictly isolated 4-category audio engine (ADHAN, DHIKR, QURAN, DUA).
 * Never substitutes one category's audio for another category's file.
 * Handles missing MP3 files safely without crashing, and applies LoudnessEnhancer
 * gain boost so Adhan and Dhikr/Dua reminders sound clear and loud.
 */
class NoorAudioEngine(private val context: Context) {

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private var player: ExoPlayer? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var enhancerSessionId: Int = C.AUDIO_SESSION_ID_UNSET
    private var currentUsage: Int = C.USAGE_MEDIA
    private var currentTargetGainMb: Int = 950

    private fun releaseEnhancer() {
        runCatching { loudnessEnhancer?.release() }
        loudnessEnhancer = null
        enhancerSessionId = C.AUDIO_SESSION_ID_UNSET
    }

    private fun applyLoudnessBoost(audioSessionId: Int) {
        if (audioSessionId == C.AUDIO_SESSION_ID_UNSET || audioSessionId == 0) return
        runCatching {
            if (enhancerSessionId != audioSessionId || loudnessEnhancer == null) {
                releaseEnhancer()
                loudnessEnhancer = LoudnessEnhancer(audioSessionId)
                enhancerSessionId = audioSessionId
            }
            loudnessEnhancer?.apply {
                setTargetGain(currentTargetGainMb)
                enabled = true
            }
        }
    }

    private fun targetGainMbFor(category: AudioCategory): Int = when (category) {
        AudioCategory.ADHAN -> 1100 // +11 dB for crisp, commanding Adhan & Qiyam
        AudioCategory.DHIKR, AudioCategory.DUA -> 950 // +9.5 dB for random Dhikr & Dua
        AudioCategory.QURAN -> 750 // +7.5 dB warm boost for Quran recitations
    }

    private fun buildAudioAttributes(usage: Int): AudioAttributes {
        return AudioAttributes.Builder()
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
            .setUsage(usage)
            .build()
    }

    private fun ensurePlayer(usage: Int): ExoPlayer {
        val existing = player
        if (existing != null) {
            if (currentUsage != usage) {
                currentUsage = usage
                existing.setAudioAttributes(buildAudioAttributes(usage), true)
            }
            existing.volume = 1.0f
            return existing
        }

        currentUsage = usage
        return ExoPlayer.Builder(context)
            .setAudioAttributes(buildAudioAttributes(usage), true)
            .build().apply {
                volume = 1.0f
                addListener(object : Player.Listener {
                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        _state.value = _state.value.copy(isPlaying = isPlaying)
                    }

                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (playbackState == Player.STATE_ENDED) {
                            _state.value = _state.value.copy(isPlaying = false)
                        }
                    }

                    override fun onAudioSessionIdChanged(audioSessionId: Int) {
                        applyLoudnessBoost(audioSessionId)
                    }
                })
                player = this
            }
    }

    fun resolveAudioSource(category: AudioCategory, fileName: String): Pair<AudioAvailability, Uri?> {
        if (fileName.isBlank()) return AudioAvailability.MISSING to null

        // 1. Check user-imported external files inside app-private category directory
        val userCategoryDir = File(context.filesDir, category.assetFolder)
        val userFile = File(userCategoryDir, fileName)
        if (userFile.exists() && userFile.length() > 0L) {
            return AudioAvailability.AVAILABLE_USER_FILE to Uri.fromFile(userFile)
        }

        // 2. Check bundled assets inside category-specific folder ONLY (never cross-category!)
        val assetPath = "${category.assetFolder}/$fileName"
        val existsInAssets = runCatching {
            context.assets.openFd(assetPath).use { true }
        }.getOrElse {
            runCatching {
                context.assets.open(assetPath).use { true }
            }.getOrDefault(false)
        }
        return if (existsInAssets) {
            AudioAvailability.AVAILABLE_ASSET to Uri.parse("asset:///$assetPath")
        } else {
            AudioAvailability.MISSING to null
        }
    }

    fun checkAvailability(category: AudioCategory, fileName: String): AudioAvailability {
        return resolveAudioSource(category, fileName).first
    }

    fun play(
        category: AudioCategory,
        fileName: String,
        title: String,
        useAlarmUsage: Boolean = false
    ): Boolean {
        val (availability, uri) = resolveAudioSource(category, fileName)
        if (availability == AudioAvailability.MISSING || uri == null) {
            _state.value = AudioPlaybackState(
                activeCategory = category,
                activeTitle = title,
                activeFileName = fileName,
                isPlaying = false,
                missingFileErrorAr = if (category == AudioCategory.QURAN) {
                    "التلاوة الصوتية للقرآن الكريم غير متوفرة حالياً، ستُضاف قريباً."
                } else {
                    "التسجيل الصوتي غير متوفر حالياً."
                }
            )
            return false
        }

        val desiredUsage = if (useAlarmUsage) C.USAGE_ALARM else C.USAGE_MEDIA
        currentTargetGainMb = targetGainMbFor(category)
        val exo = ensurePlayer(desiredUsage)
        exo.stop()
        exo.volume = 1.0f
        exo.setMediaItem(MediaItem.fromUri(uri))
        exo.prepare()
        exo.play()
        applyLoudnessBoost(exo.audioSessionId)
        _state.value = AudioPlaybackState(
            activeCategory = category,
            activeTitle = title,
            activeFileName = fileName,
            isPlaying = true,
            missingFileErrorAr = null
        )
        return true
    }

    fun pause() {
        player?.pause()
    }

    fun resume() {
        player?.play()
    }

    fun stop() {
        player?.stop()
        releaseEnhancer()
        _state.value = AudioPlaybackState()
    }

    fun userImportDirectory(category: AudioCategory): File {
        return File(context.filesDir, category.assetFolder).apply { mkdirs() }
    }

    fun clearError() {
        _state.value = _state.value.copy(missingFileErrorAr = null)
    }

    fun syncExternalPlaybackState(
        category: AudioCategory?,
        title: String,
        fileName: String,
        isPlaying: Boolean
    ) {
        _state.value = AudioPlaybackState(
            activeCategory = if (isPlaying) category else null,
            activeTitle = if (isPlaying) title else "",
            activeFileName = if (isPlaying) fileName else "",
            isPlaying = isPlaying,
            missingFileErrorAr = null
        )
    }

    fun release() {
        releaseEnhancer()
        player?.release()
        player = null
    }

    companion object {
        @Volatile
        private var INSTANCE: NoorAudioEngine? = null

        fun getInstance(context: Context): NoorAudioEngine {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: NoorAudioEngine(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
