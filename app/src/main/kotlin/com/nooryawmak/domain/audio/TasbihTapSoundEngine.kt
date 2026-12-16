package com.nooryawmak.domain.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.nooryawmak.data.local.prefs.DEFAULT_TAP_SOUND_ID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

object TasbihTapSoundEngine {
    private const val SAMPLE_RATE = 44100
    private val executor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "NoorTapSound").apply { isDaemon = true }
    }
    private val pcmCache = ConcurrentHashMap<String, ShortArray>()

    fun playTap(soundId: String?, isCycleComplete: Boolean = false) {
        val id = soundId?.takeIf { it.isNotBlank() } ?: DEFAULT_TAP_SOUND_ID
        if (id == "tap_silent") return

        val cacheKey = if (isCycleComplete) "${id}_end" else id
        val samples = pcmCache.getOrPut(cacheKey) { synthesizePcm(id, isCycleComplete) }

        executor.execute {
            runCatching {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(samples.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.play()
                val sleepMs = ((samples.size * 1000L) / SAMPLE_RATE) + 25L
                Thread.sleep(sleepMs)
                track.stop()
                track.release()
            }
        }
    }

    private fun synthesizePcm(id: String, isCycleComplete: Boolean): ShortArray {
        val tapDurationSec = when (id) {
            "tap_crystal_whisper" -> 0.056
            "tap_water_drop" -> 0.050
            "tap_sandalwood" -> 0.044
            "tap_silk_brush" -> 0.028
            else -> 0.036
        }
        val totalSec = if (isCycleComplete) 0.185 else tapDurationSec
        val totalSamples = (SAMPLE_RATE * totalSec).roundToInt()
        val buf = ShortArray(totalSamples)

        val tapSamples = (SAMPLE_RATE * tapDurationSec).roundToInt()
        val (fStart, fEnd, amplitude, harmonicGain) = when (id) {
            "tap_sandalwood" -> Quad(235.0, 118.0, 0.20, 0.14)
            "tap_crystal_whisper" -> Quad(860.0, 820.0, 0.10, 0.30)
            "tap_water_drop" -> Quad(410.0, 720.0, 0.15, 0.08)
            "tap_silk_brush" -> Quad(320.0, 190.0, 0.11, 0.06)
            "tap_amber_clink" -> Quad(520.0, 340.0, 0.15, 0.20)
            "tap_olive_stone" -> Quad(355.0, 190.0, 0.18, 0.14)
            else -> Quad(285.0, 145.0, 0.19, 0.15)
        }

        var phase = 0.0
        var harmPhase = 0.0
        for (i in 0 until tapSamples.coerceAtMost(totalSamples)) {
            val tNorm = i.toDouble() / tapSamples.coerceAtLeast(1)
            val freq = fStart + (fEnd - fStart) * tNorm
            phase += 2.0 * PI * freq / SAMPLE_RATE
            harmPhase += 2.0 * PI * (freq * 1.52) / SAMPLE_RATE

            val attackSamples = (SAMPLE_RATE * 0.003).coerceAtLeast(1.0)
            val attack = (i / attackSamples).coerceAtMost(1.0)
            val decay = exp(-5.2 * tNorm)
            val sampleVal = (sin(phase) + harmonicGain * sin(harmPhase)) * attack * decay * amplitude
            buf[i] = (sampleVal.coerceIn(-0.9, 0.9) * Short.MAX_VALUE).toInt().toShort()
        }

        if (isCycleComplete) {
            val chimeStart = (SAMPLE_RATE * 0.065).roundToInt()
            val chimeSamples = totalSamples - chimeStart
            var cPhase = 0.0
            for (j in 0 until chimeSamples) {
                val idx = chimeStart + j
                val cNorm = j.toDouble() / chimeSamples.coerceAtLeast(1)
                cPhase += 2.0 * PI * 528.0 / SAMPLE_RATE
                val attack = (j / (SAMPLE_RATE * 0.005).coerceAtLeast(1.0)).coerceAtMost(1.0)
                val decay = exp(-4.0 * cNorm)
                val valF = sin(cPhase) * attack * decay * 0.09
                val mixed = buf[idx] + (valF * Short.MAX_VALUE).toInt()
                buf[idx] = mixed.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }

        return buf
    }

    private data class Quad(
        val fStart: Double,
        val fEnd: Double,
        val amplitude: Double,
        val harmonicGain: Double
    )
}
