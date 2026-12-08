package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/**
 * Self-contained offline sea waves and coastal night wind ambience generator
 * for the Arzew Lighthouse beach & abandoned boat scene.
 * Runs independently without altering existing music or call audio systems.
 */
class BeachAmbiencePlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var playbackJob: Job? = null

    fun start() {
        if (playbackJob?.isActive == true) return
        playbackJob = scope.launch {
            val sampleRate = 22050
            val loopSeconds = 6.0
            val sampleCount = (sampleRate * loopSeconds).toInt()
            val pcmBuffer = synthesizeWavesAndWindLoop(sampleCount, sampleRate)

            val minBuf = try {
                AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(4096)
            } catch (_: Throwable) {
                return@launch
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
            } ?: return@launch

            try {
                track.setVolume(0.20f)
                track.play()
                val chunkSize = 2048
                var offset = 0
                while (isActive) {
                    val count = minOf(chunkSize, pcmBuffer.size - offset)
                    val written = track.write(pcmBuffer, offset, count)
                    if (written <= 0) break
                    offset += count
                    if (offset >= pcmBuffer.size) {
                        offset = 0
                    }
                }
            } catch (_: Throwable) {
            } finally {
                try {
                    track.stop()
                } catch (_: Throwable) {
                }
                try {
                    track.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    fun stopAndRelease() {
        playbackJob?.cancel()
        playbackJob = null
        scope.cancel()
    }

    private fun synthesizeWavesAndWindLoop(sampleCount: Int, sampleRate: Int): ShortArray {
        val out = ShortArray(sampleCount)
        var seed = 48271L
        var lowPass = 0.0
        var bandPass = 0.0
        var prevSample = 0.0

        for (i in 0 until sampleCount) {
            val t = i.toDouble() / sampleRate
            // Periodic PRNG white noise
            seed = (seed * 1103515245L + 12345L) and 0x7fffffffL
            val white = ((seed % 2000L).toDouble() / 1000.0) - 1.0

            // Filtered surf noise (low-pass) + wind whisper (gentle band-pass)
            lowPass += 0.045 * (white - lowPass)
            val highDelta = lowPass - prevSample
            prevSample = lowPass
            bandPass += 0.08 * (highDelta - bandPass)

            // Periodic 6-second seamless wave surge (0..1..0)
            val wavePhase = (2.0 * PI * t) / 6.0
            val waveSwell = 0.25 + 0.75 * ((1.0 - cos(wavePhase)) * 0.5).pow(1.4)

            // Subtle coastal night wind gust harmonic modulation
            val windGust = 0.35 + 0.65 * (0.5 + 0.5 * sin((2.0 * PI * 2.0 * t) / 6.0 + 0.7))
            val windTone = sin(2.0 * PI * 185.0 * t) * 0.03 + sin(2.0 * PI * 240.0 * t) * 0.02

            val mixed = (lowPass * 0.72 * waveSwell) +
                ((bandPass * 1.45 + windTone) * 0.35 * windGust)

            out[i] = (mixed * 11500.0).coerceIn(-32767.0, 32767.0).toInt().toShort()
        }
        return out
    }
}
