package com.nooryawmak.domain.audio

import android.content.Context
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
 * Handles missing MP3 files safely without crashing.
 */
class NoorAudioEngine(private val context: Context) {

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private var player: ExoPlayer? = null

    private fun ensurePlayer(): ExoPlayer {
        return player ?: ExoPlayer.Builder(context)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
                    .setUsage(C.USAGE_MEDIA)
                    .build(),
                true
            )
            .build().apply {
                addListener(object : Player.Listener {
                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        _state.value = _state.value.copy(isPlaying = isPlaying)
                    }

                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (playbackState == Player.STATE_ENDED) {
                            _state.value = _state.value.copy(isPlaying = false)
                        }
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

    fun play(category: AudioCategory, fileName: String, title: String): Boolean {
        val (availability, uri) = resolveAudioSource(category, fileName)
        if (availability == AudioAvailability.MISSING || uri == null) {
            _state.value = AudioPlaybackState(
                activeCategory = category,
                activeTitle = title,
                activeFileName = fileName,
                isPlaying = false,
                missingFileErrorAr = "ملف الصوت غير مرفق بعد في مجلد ${category.displayNameAr}: $fileName"
            )
            return false
        }

        val exo = ensurePlayer()
        exo.stop()
        exo.setMediaItem(MediaItem.fromUri(uri))
        exo.prepare()
        exo.play()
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
        _state.value = AudioPlaybackState()
    }

    fun userImportDirectory(category: AudioCategory): File {
        return File(context.filesDir, category.assetFolder).apply { mkdirs() }
    }

    fun clearError() {
        _state.value = _state.value.copy(missingFileErrorAr = null)
    }

    fun release() {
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
