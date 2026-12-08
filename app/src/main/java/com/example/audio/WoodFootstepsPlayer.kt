package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Isolated offline sound effect generator for wooden-floor footsteps
 * during the lighthouse ending sequence. Leaves the existing audio coordinator intact.
 */
object WoodFootstepsPlayer {

    suspend fun playWoodenFootsteps(stepCount: Int = 6) = withContext(Dispatchers.IO) {
        val sampleRate = 22050
        val stepDurationSec = 0.22
        val samplesPerStep = (sampleRate * stepDurationSec).toInt()

        val minBuf = try {
            AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(samplesPerStep * 2)
        } catch (_: Throwable) {
            return@withContext
        }

        val track = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (_: Throwable) {
            null
        }

        try {
            track?.play()
            for (step in 0 until stepCount) {
                val distanceScale = (1.0 - step * 0.12).coerceAtLeast(0.28)
                val stepBuffer = synthesizeWoodStep(samplesPerStep, sampleRate, distanceScale, step)
                track?.write(stepBuffer, 0, stepBuffer.size)
                delay(560L)
            }
        } catch (_: Throwable) {
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }

    private fun synthesizeWoodStep(
        sampleCount: Int,
        sampleRate: Int,
        volumeScale: Double,
        seed: Int
    ): ShortArray {
        val out = ShortArray(sampleCount)
        var noiseState = 1337L + seed * 97L
        val basePitch = if (seed % 2 == 0) 96.0 else 108.0
        for (i in 0 until sampleCount) {
            val t = i.toDouble() / sampleRate
            // Hollow wood resonance thud + subtle board creak
            val thudEnv = exp(-t * 36.0)
            val woodResonance = sin(2.0 * PI * basePitch * t) * 0.65 +
                sin(2.0 * PI * (basePitch * 1.95) * t) * 0.35

            // Short heel-tap transient noise
            noiseState = (noiseState * 1103515245L + 12345L) and 0x7fffffffL
            val rand = ((noiseState % 2000L).toDouble() / 1000.0) - 1.0
            val tapEnv = exp(-t * 85.0)

            val combined = (woodResonance * thudEnv + rand * 0.28 * tapEnv) * volumeScale
            out[i] = (combined * 16500.0).coerceIn(-32767.0, 32767.0).toInt().toShort()
        }
        return out
    }
}
