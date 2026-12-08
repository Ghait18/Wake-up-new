package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

interface CallSoundController {
    val isRingtonePlaying: Boolean
    val isRingbackPlaying: Boolean
    fun startRingtone()
    fun stopRingtone()
    fun startRingbackTone()
    fun stopRingbackTone()
    fun playConnectCue()
    fun playHangUpCue()
    fun playBeepCue()
    fun setMuted(muted: Boolean)
    fun setSpeakerphone(enabled: Boolean)
    fun release()
}

class NoOpCallSoundController : CallSoundController {
    override var isRingtonePlaying: Boolean = false
        private set
    override var isRingbackPlaying: Boolean = false
        private set

    override fun startRingtone() {
        isRingtonePlaying = true
    }

    override fun stopRingtone() {
        isRingtonePlaying = false
    }

    override fun startRingbackTone() {
        isRingbackPlaying = true
    }

    override fun stopRingbackTone() {
        isRingbackPlaying = false
    }

    override fun playConnectCue() = Unit
    override fun playHangUpCue() = Unit
    override fun playBeepCue() = Unit
    override fun setMuted(muted: Boolean) = Unit
    override fun setSpeakerphone(enabled: Boolean) = Unit
    override fun release() {
        isRingtonePlaying = false
        isRingbackPlaying = false
    }
}

/**
 * Plays real offline phone call sounds (incoming ringtone, outgoing ringback,
 * voicemail beep, connect/hangup cues) via MediaPlayer on USAGE_MEDIA with
 * synchronized vibration and AudioTrack fallback.
 */
class AndroidCallSoundController(
    private val context: Context
) : CallSoundController {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var ringtonePlayer: MediaPlayer? = null
    private var ringbackPlayer: MediaPlayer? = null
    private var cuePlayer: MediaPlayer? = null
    private var vibrationJob: Job? = null
    private var fallbackRingJob: Job? = null

    @Volatile
    private var isSpeakerOn: Boolean = false

    @Volatile
    private var isMuted: Boolean = false

    @Volatile
    private var _isRingtonePlaying: Boolean = false
    override val isRingtonePlaying: Boolean
        get() = _isRingtonePlaying

    @Volatile
    private var _isRingbackPlaying: Boolean = false
    override val isRingbackPlaying: Boolean
        get() = _isRingbackPlaying

    override fun startRingtone() {
        if (_isRingtonePlaying) return
        stopRingbackTone()
        _isRingtonePlaying = true

        val startedMediaPlayer = startLoopingRawPlayer(
            resId = R.raw.ringtone,
            volume = if (isSpeakerOn) 0.95f else 0.78f,
            assign = { ringtonePlayer = it }
        )

        if (!startedMediaPlayer) {
            startFallbackRingtoneAudioTrack()
        }

        vibrationJob?.cancel()
        vibrationJob = scope.launch {
            while (isActive && _isRingtonePlaying) {
                triggerRingVibration()
                delay(2800L)
            }
        }
    }

    override fun stopRingtone() {
        _isRingtonePlaying = false
        vibrationJob?.cancel()
        vibrationJob = null
        fallbackRingJob?.cancel()
        fallbackRingJob = null
        releaseMediaPlayerSafely(ringtonePlayer)
        ringtonePlayer = null
        cancelVibration()
    }

    private var fallbackRingbackJob: Job? = null

    override fun startRingbackTone() {
        if (_isRingbackPlaying) return
        stopRingtone()
        _isRingbackPlaying = true
        val started = startLoopingRawPlayer(
            resId = R.raw.call_ringback,
            volume = if (isSpeakerOn) 0.80f else 0.58f,
            assign = { ringbackPlayer = it }
        )
        if (!started) {
            startFallbackRingbackAudioTrack()
        }
    }

    override fun stopRingbackTone() {
        _isRingbackPlaying = false
        fallbackRingbackJob?.cancel()
        fallbackRingbackJob = null
        releaseMediaPlayerSafely(ringbackPlayer)
        ringbackPlayer = null
    }

    override fun playConnectCue() {
        playOneShotRaw(R.raw.call_connect, volume = if (isMuted) 0.25f else 0.65f)
    }

    override fun playHangUpCue() {
        playOneShotRaw(R.raw.call_hangup, volume = 0.65f)
    }

    override fun playBeepCue() {
        playOneShotRaw(R.raw.call_beep, volume = if (isSpeakerOn) 0.90f else 0.72f)
    }

    override fun setMuted(muted: Boolean) {
        isMuted = muted
    }

    override fun setSpeakerphone(enabled: Boolean) {
        isSpeakerOn = enabled
        val ringVol = if (enabled) 0.95f else 0.78f
        val rbVol = if (enabled) 0.80f else 0.58f
        try {
            ringtonePlayer?.setVolume(ringVol, ringVol)
            ringbackPlayer?.setVolume(rbVol, rbVol)
        } catch (_: Throwable) {
        }
    }

    override fun release() {
        stopRingtone()
        stopRingbackTone()
        releaseMediaPlayerSafely(cuePlayer)
        cuePlayer = null
        scope.cancel()
    }

    private fun startLoopingRawPlayer(
        resId: Int,
        volume: Float,
        assign: (MediaPlayer?) -> Unit
    ): Boolean {
        return try {
            val player = MediaPlayer().apply {
                setAudioAttributes(buildMediaAttributes())
                context.resources.openRawResourceFd(resId).use { afd ->
                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                }
                isLooping = true
                prepare()
                setVolume(volume, volume)
                start()
            }
            assign(player)
            true
        } catch (_: Throwable) {
            assign(null)
            false
        }
    }

    private fun playOneShotRaw(resId: Int, volume: Float) {
        releaseMediaPlayerSafely(cuePlayer)
        cuePlayer = null
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(buildMediaAttributes())
                context.resources.openRawResourceFd(resId).use { afd ->
                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                }
                isLooping = false
                prepare()
                setVolume(volume, volume)
                setOnCompletionListener { mp ->
                    releaseMediaPlayerSafely(mp)
                    if (cuePlayer === mp) {
                        cuePlayer = null
                    }
                }
                start()
            }
            cuePlayer = player
        } catch (_: Throwable) {
            cuePlayer = null
        }
    }

    private fun startFallbackRingtoneAudioTrack() {
        fallbackRingJob?.cancel()
        fallbackRingJob = scope.launch(Dispatchers.IO) {
            val sampleRate = 22050
            val count = (sampleRate * 1.15).toInt()
            val samples = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val env = if (t < 0.42 || (t in 0.52..1.10)) 1.0 else 0.0
                val wave = 0.5 * sin(2.0 * PI * 440.0 * t) + 0.4 * sin(2.0 * PI * 480.0 * t)
                samples[i] = (wave * env * 16000.0).toInt().toShort()
            }
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(samples.size * 2)
            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(buildMediaAttributes())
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
                while (isActive && _isRingtonePlaying) {
                    track?.write(samples, 0, samples.size)
                    delay(1650L)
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
    }

    private fun startFallbackRingbackAudioTrack() {
        fallbackRingbackJob?.cancel()
        fallbackRingbackJob = scope.launch(Dispatchers.IO) {
            val sampleRate = 22050
            val count = (sampleRate * 0.95).toInt()
            val samples = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val wave = 0.55 * sin(2.0 * PI * 425.0 * t) + 0.45 * sin(2.0 * PI * 450.0 * t)
                samples[i] = (wave * 10000.0).toInt().toShort()
            }
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(samples.size * 2)
            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(buildMediaAttributes())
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
                while (isActive && _isRingbackPlaying) {
                    track?.write(samples, 0, samples.size)
                    delay(1100L)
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
    }

    private fun releaseMediaPlayerSafely(player: MediaPlayer?) {
        if (player == null) return
        try {
            if (player.isPlaying) {
                player.stop()
            }
        } catch (_: Throwable) {
        }
        try {
            player.release()
        } catch (_: Throwable) {
        }
    }

    private fun buildMediaAttributes(): AudioAttributes {
        return AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
    }

    private fun triggerRingVibration() {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val timings = longArrayOf(0L, 420L, 120L, 520L)
                    val amplitudes = intArrayOf(0, 160, 0, 190)
                    vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(longArrayOf(0L, 420L, 120L, 520L), -1)
                }
            }
        } catch (_: Throwable) {
        }
    }

    private fun cancelVibration() {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            vibrator?.cancel()
        } catch (_: Throwable) {
        }
    }
}
