package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Plays looping offline background music from local app assets (assets/audio/)
 * or res/raw/bg_music.* with smooth fade-in and fade-out transitions.
 */
interface BackgroundMusicPlayer {
    val isPlaying: Boolean
    val currentVolume: Float
    fun hasUploadedTrack(): Boolean
    fun hasPlayableTrack(): Boolean
    fun startOrResumeLoop(targetVolume: Float = DEFAULT_AMBIENT_VOLUME, fadeDurationMs: Long = 1200L)
    fun fadeOutAndStop(fadeDurationMs: Long = 450L, onStopped: () -> Unit = {})
    fun stopImmediately()
    fun pauseForLifecycle()
    fun release()

    companion object {
        const val DEFAULT_AMBIENT_VOLUME = 0.22f
    }
}

class NoOpBackgroundMusicPlayer : BackgroundMusicPlayer {
    override val isPlaying: Boolean = false
    override val currentVolume: Float = 0f
    override fun hasUploadedTrack(): Boolean = false
    override fun hasPlayableTrack(): Boolean = false
    override fun startOrResumeLoop(targetVolume: Float, fadeDurationMs: Long) = Unit
    override fun fadeOutAndStop(fadeDurationMs: Long, onStopped: () -> Unit) = onStopped()
    override fun stopImmediately() = Unit
    override fun pauseForLifecycle() = Unit
    override fun release() = Unit
}

class AndroidBackgroundMusicPlayer(
    private val context: Context
) : BackgroundMusicPlayer {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var fadeJob: Job? = null

    private var _isPlaying: Boolean = false
    override val isPlaying: Boolean
        get() = _isPlaying

    private var _currentVolume: Float = 0f
    override val currentVolume: Float
        get() = _currentVolume

    private val supportedExtensions = setOf("mp3", "ogg", "wav", "m4a", "aac", "flac")
    private val defaultAmbientFilename = "ambient_theme_default.wav"
    private val preferredMusicBaseNames = listOf("wake", "bg_music")
    private val nonMusicBasePrefixes = listOf("up", "hani", "nihad", "asma", "asmaa", "voice_", "ringtone", "call_")

    override fun hasUploadedTrack(): Boolean {
        return findRawTrackResId() != 0 || findUserUploadedAssetTrackPath() != null
    }

    override fun hasPlayableTrack(): Boolean {
        return hasUploadedTrack() || findDefaultAmbientAssetPath() != null
    }

    private var audioTrackFallbackJob: Job? = null
    private var targetFadeVolume: Float? = null
    private var isFadingOut: Boolean = false

    override fun startOrResumeLoop(targetVolume: Float, fadeDurationMs: Long) {
        val clampedTarget = targetVolume.coerceIn(0f, 1f)

        // Avoid restarting or stuttering if already playing seamlessly at the requested volume
        if (_isPlaying && !isFadingOut &&
            (targetFadeVolume == clampedTarget ||
                (fadeJob == null && kotlin.math.abs(_currentVolume - clampedTarget) < 0.01f))
        ) {
            return
        }

        fadeJob?.cancel()
        fadeJob = null
        isFadingOut = false
        targetFadeVolume = clampedTarget

        val player = ensureMediaPlayer()
        if (player == null) {
            startAmbientAudioTrackFallback(clampedTarget)
            return
        }

        try {
            if (!player.isPlaying) {
                // Resume from paused position (or 0 on first launch) at silent/current volume, then fade up
                _currentVolume = 0f
                player.setVolume(0f, 0f)
                player.start()
            }
            _isPlaying = true
            fadeVolumeTo(player, clampedTarget, fadeDurationMs)
        } catch (_: Throwable) {
            startAmbientAudioTrackFallback(clampedTarget)
        }
    }

    override fun fadeOutAndStop(fadeDurationMs: Long, onStopped: () -> Unit) {
        fadeJob?.cancel()
        fadeJob = null
        audioTrackFallbackJob?.cancel()
        audioTrackFallbackJob = null
        targetFadeVolume = 0f

        val player = mediaPlayer
        if (player == null || !_isPlaying) {
            isFadingOut = false
            _isPlaying = false
            _currentVolume = 0f
            onStopped()
            return
        }

        if (fadeDurationMs <= 0L || _currentVolume <= 0.005f) {
            pauseSilent()
            onStopped()
            return
        }

        isFadingOut = true
        val startVol = _currentVolume
        fadeJob = scope.launch {
            val steps = 16
            val stepDelay = (fadeDurationMs / steps).coerceAtLeast(15L)
            for (step in 1..steps) {
                if (!isActive) return@launch
                val fraction = 1f - (step.toFloat() / steps)
                val vol = (startVol * fraction).coerceIn(0f, 1f)
                setPlayerVolumeSafely(player, vol)
                delay(stepDelay)
            }
            pauseSilent()
            onStopped()
        }
    }

    override fun stopImmediately() {
        pauseSilent()
    }

    private fun pauseSilent() {
        fadeJob?.cancel()
        fadeJob = null
        audioTrackFallbackJob?.cancel()
        audioTrackFallbackJob = null
        isFadingOut = false
        targetFadeVolume = 0f
        try {
            mediaPlayer?.let { player ->
                if (player.isPlaying) {
                    player.pause()
                }
                player.setVolume(0f, 0f)
            }
        } catch (_: Throwable) {
        }
        _isPlaying = false
        _currentVolume = 0f
    }

    override fun pauseForLifecycle() {
        fadeJob?.cancel()
        fadeJob = null
        audioTrackFallbackJob?.cancel()
        audioTrackFallbackJob = null
        isFadingOut = false
        targetFadeVolume = null
        try {
            mediaPlayer?.let { player ->
                if (player.isPlaying) {
                    player.pause()
                }
            }
        } catch (_: Throwable) {
        }
        _isPlaying = false
    }

    override fun release() {
        fadeJob?.cancel()
        fadeJob = null
        audioTrackFallbackJob?.cancel()
        audioTrackFallbackJob = null
        isFadingOut = false
        targetFadeVolume = null
        try {
            mediaPlayer?.release()
        } catch (_: Throwable) {
        }
        mediaPlayer = null
        _isPlaying = false
        _currentVolume = 0f
        scope.cancel()
    }

    private fun fadeVolumeTo(player: MediaPlayer, target: Float, durationMs: Long) {
        if (durationMs <= 0L) {
            setPlayerVolumeSafely(player, target)
            return
        }
        val startVol = _currentVolume
        fadeJob = scope.launch {
            val steps = 16
            val stepDelay = (durationMs / steps).coerceAtLeast(15L)
            for (step in 1..steps) {
                if (!isActive) return@launch
                val fraction = step.toFloat() / steps
                val vol = (startVol + (target - startVol) * fraction).coerceIn(0f, 1f)
                setPlayerVolumeSafely(player, vol)
                delay(stepDelay)
            }
            setPlayerVolumeSafely(player, target)
            fadeJob = null
        }
    }

    private fun setPlayerVolumeSafely(player: MediaPlayer, volume: Float) {
        _currentVolume = volume
        try {
            player.setVolume(volume, volume)
        } catch (_: Throwable) {
        }
    }

    private fun ensureMediaPlayer(): MediaPlayer? {
        mediaPlayer?.let { return it }

        val rawResId = findRawTrackResId()
        if (rawResId != 0) {
            return createFromRaw(rawResId)?.also { mediaPlayer = it }
        }

        val uploadedAssetPath = findUserUploadedAssetTrackPath()
        if (uploadedAssetPath != null) {
            return createFromAsset(uploadedAssetPath)?.also { mediaPlayer = it }
        }

        val defaultAssetPath = findDefaultAmbientAssetPath()
        if (defaultAssetPath != null) {
            return createFromAsset(defaultAssetPath)?.also { mediaPlayer = it }
        }

        return null
    }

    internal fun findUserUploadedAssetTrackPath(): String? {
        return try {
            val files = context.assets.list("audio").orEmpty()
            val candidate = files
                .filter { name ->
                    val lower = name.lowercase()
                    val base = lower.substringBeforeLast('.')
                    val ext = lower.substringAfterLast('.', "")
                    ext in supportedExtensions &&
                        !lower.equals(defaultAmbientFilename, ignoreCase = true) &&
                        nonMusicBasePrefixes.none { prefix -> base.startsWith(prefix) }
                }
                .sortedWith(
                    compareBy<String> { name ->
                        val base = name.lowercase().substringBeforeLast('.')
                        val idx = preferredMusicBaseNames.indexOf(base)
                        if (idx >= 0) idx else preferredMusicBaseNames.size
                    }.thenBy { it.lowercase() }
                )
                .firstOrNull()
            candidate?.let { "audio/$it" }
        } catch (_: Throwable) {
            null
        }
    }

    internal fun findDefaultAmbientAssetPath(): String? {
        return try {
            val files = context.assets.list("audio").orEmpty()
            if (files.any { it.equals(defaultAmbientFilename, ignoreCase = true) }) {
                "audio/$defaultAmbientFilename"
            } else {
                null
            }
        } catch (_: Throwable) {
            null
        }
    }

    internal fun findRawTrackResId(): Int {
        for (rawName in preferredMusicBaseNames) {
            val resId = try {
                context.resources.getIdentifier(rawName, "raw", context.packageName)
            } catch (_: Throwable) {
                0
            }
            if (resId != 0) return resId
        }
        return 0
    }

    private fun createFromAsset(assetPath: String): MediaPlayer? {
        try {
            context.assets.openFd(assetPath).use { afd ->
                val player = MediaPlayer()
                try {
                    player.setAudioAttributes(buildMusicAttributes())
                    player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    player.isLooping = true
                    player.prepare()
                    return player
                } catch (t: Throwable) {
                    runCatching { player.release() }
                    throw t
                }
            }
        } catch (_: Throwable) {
        }

        return try {
            val cachedFile = java.io.File(context.cacheDir, assetPath.replace('/', '_'))
            context.assets.open(assetPath).use { input ->
                cachedFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            val player = MediaPlayer()
            try {
                player.setAudioAttributes(buildMusicAttributes())
                player.setDataSource(cachedFile.absolutePath)
                player.isLooping = true
                player.prepare()
                player
            } catch (t: Throwable) {
                runCatching { player.release() }
                throw t
            }
        } catch (_: Throwable) {
            null
        }
    }

    private fun startAmbientAudioTrackFallback(targetVolume: Float) {
        if (!hasPlayableTrack()) {
            _isPlaying = false
            _currentVolume = 0f
            return
        }
        audioTrackFallbackJob?.cancel()
        _isPlaying = true
        _currentVolume = targetVolume
        audioTrackFallbackJob = scope.launch(Dispatchers.IO) {
            val sampleRate = 22050
            val durSec = 2.0
            val count = (sampleRate * durSec).toInt()
            val samples = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val pad = 0.5 * kotlin.math.sin(2.0 * kotlin.math.PI * 110.0 * t) +
                    0.3 * kotlin.math.sin(2.0 * kotlin.math.PI * 165.0 * t)
                samples[i] = (pad * 5500.0).toInt().toShort()
            }
            val track = try {
                val minBuf = android.media.AudioTrack.getMinBufferSize(
                    sampleRate,
                    android.media.AudioFormat.CHANNEL_OUT_MONO,
                    android.media.AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(samples.size * 2)
                android.media.AudioTrack.Builder()
                    .setAudioAttributes(buildMusicAttributes())
                    .setAudioFormat(
                        android.media.AudioFormat.Builder()
                            .setEncoding(android.media.AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(android.media.AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(android.media.AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Throwable) {
                null
            }
            try {
                track?.setVolume(targetVolume)
                track?.play()
                while (isActive && _isPlaying) {
                    track?.write(samples, 0, samples.size)
                    delay(10L)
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

    private fun createFromRaw(resId: Int): MediaPlayer? {
        return try {
            context.resources.openRawResourceFd(resId).use { afd ->
                MediaPlayer().apply {
                    setAudioAttributes(buildMusicAttributes())
                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    isLooping = true
                    prepare()
                }
            }
        } catch (_: Throwable) {
            null
        }
    }

    private fun buildMusicAttributes(): AudioAttributes {
        return AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
    }
}
