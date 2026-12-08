package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer

/**
 * Offline voice player for mysterious caller and contact voice recordings.
 * Checks assets/audio/contacts/, assets/audio/caller/, and res/raw/.
 */
interface CallerVoicePlayer {
    val isPlaying: Boolean
    val preparedCueId: String?
    fun hasRecording(cueId: String): Boolean
    fun prepare(cueId: String): Boolean
    fun play(cueId: String, onCompleted: () -> Unit = {})
    fun setVolumeScale(scale: Float)
    fun stop()
    fun release()

    companion object {
        const val CUE_UNKNOWN_CALLER = "voice_unknown_caller"
    }
}

class NoOpCallerVoicePlayer : CallerVoicePlayer {
    override val isPlaying: Boolean = false
    override val preparedCueId: String? = null
    override fun hasRecording(cueId: String): Boolean = false
    override fun prepare(cueId: String): Boolean = false
    override fun play(cueId: String, onCompleted: () -> Unit) = Unit
    override fun setVolumeScale(scale: Float) = Unit
    override fun stop() = Unit
    override fun release() = Unit
}

class AndroidCallerVoicePlayer(
    private val context: Context
) : CallerVoicePlayer {

    private var mediaPlayer: MediaPlayer? = null
    private var volumeScale: Float = 0.90f

    private var _isPlaying: Boolean = false
    override val isPlaying: Boolean
        get() = _isPlaying

    private var _preparedCueId: String? = null
    override val preparedCueId: String?
        get() = _preparedCueId

    private var _activePlayingCueId: String? = null

    private val supportedExtensions = listOf("wav", "mp3", "ogg", "m4a")
    private val assetDirectories = listOf("audio/contacts", "audio/caller", "audio")

    override fun hasRecording(cueId: String): Boolean {
        if (cueId.isBlank()) return false
        return findAssetVoicePath(cueId) != null || findRawResId(cueId) != 0
    }

    override fun prepare(cueId: String): Boolean {
        stop()
        if (cueId.isBlank()) return false

        val assetPath = findAssetVoicePath(cueId)
        val created = if (assetPath != null) {
            createFromAsset(assetPath)
        } else {
            val resId = findRawResId(cueId)
            if (resId != 0) createFromRaw(resId) else null
        }

        mediaPlayer = created
        _preparedCueId = if (created != null) cueId else null
        return created != null
    }

    override fun play(cueId: String, onCompleted: () -> Unit) {
        if (_isPlaying && _activePlayingCueId == cueId) {
            return
        }

        if (_preparedCueId != cueId || mediaPlayer == null) {
            if (!prepare(cueId)) {
                _isPlaying = false
                _activePlayingCueId = null
                onCompleted()
                return
            }
        }

        val player = mediaPlayer ?: run {
            _isPlaying = false
            _activePlayingCueId = null
            onCompleted()
            return
        }

        try {
            player.setVolume(volumeScale, volumeScale)
            player.setOnCompletionListener {
                _isPlaying = false
                _activePlayingCueId = null
                onCompleted()
            }
            player.setOnErrorListener { _, _, _ ->
                _isPlaying = false
                _activePlayingCueId = null
                onCompleted()
                true
            }
            _activePlayingCueId = cueId
            _isPlaying = true
            player.start()
        } catch (_: Throwable) {
            _isPlaying = false
            _activePlayingCueId = null
            onCompleted()
        }
    }

    override fun setVolumeScale(scale: Float) {
        volumeScale = scale.coerceIn(0f, 1f)
        try {
            mediaPlayer?.setVolume(volumeScale, volumeScale)
        } catch (_: Throwable) {
        }
    }

    override fun stop() {
        try {
            mediaPlayer?.let { player ->
                if (player.isPlaying) {
                    player.stop()
                }
                player.release()
            }
        } catch (_: Throwable) {
        }
        mediaPlayer = null
        _isPlaying = false
        _activePlayingCueId = null
        _preparedCueId = null
    }

    override fun release() {
        stop()
    }

    private fun resolveCandidateBaseNames(cueId: String): List<String> = when (cueId.lowercase()) {
        "voice_unknown_caller", "unknown_caller", "up" ->
            listOf("up", "voice_unknown_caller", "unknown_caller")
        "voice_hani", "hani" -> listOf("hani", "voice_hani")
        "voice_nihad", "nihad" -> listOf("nihad", "voice_nihad")
        "voice_asmaa_nadia", "asma", "asmaa", "voice_asmaa" ->
            listOf("asma", "asmaa", "voice_asmaa_nadia", "voice_asmaa")
        else -> listOf(cueId)
    }

    internal fun findAssetVoicePath(cueId: String): String? {
        val candidateNames = resolveCandidateBaseNames(cueId)
        for (dir in assetDirectories) {
            try {
                val files = context.assets.list(dir).orEmpty()
                for (candidateBase in candidateNames) {
                    val match = files.firstOrNull { fileName ->
                        val base = fileName.substringBeforeLast('.').lowercase()
                        val ext = fileName.substringAfterLast('.', "").lowercase()
                        base == candidateBase.lowercase() && ext in supportedExtensions
                    }
                    if (match != null) {
                        return if (dir.isEmpty()) match else "$dir/$match"
                    }
                }
            } catch (_: Throwable) {
            }
        }
        return null
    }

    private fun findRawResId(cueId: String): Int {
        for (candidateBase in resolveCandidateBaseNames(cueId)) {
            val resId = try {
                context.resources.getIdentifier(candidateBase.lowercase(), "raw", context.packageName)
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
                    player.setAudioAttributes(buildSpeechAttributes())
                    player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    player.isLooping = false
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
                player.setAudioAttributes(buildSpeechAttributes())
                player.setDataSource(cachedFile.absolutePath)
                player.isLooping = false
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

    private fun createFromRaw(resId: Int): MediaPlayer? {
        return try {
            context.resources.openRawResourceFd(resId).use { afd ->
                MediaPlayer().apply {
                    setAudioAttributes(buildSpeechAttributes())
                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    isLooping = false
                    prepare()
                }
            }
        } catch (_: Throwable) {
            null
        }
    }

    private fun buildSpeechAttributes(): AudioAttributes {
        return AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
    }
}
