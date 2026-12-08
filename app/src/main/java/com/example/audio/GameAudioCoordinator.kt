package com.example.audio

import com.example.story.StoryContact
import com.example.ui.state.GameStage

/**
 * Single audio coordinator enforcing strict mutual exclusion between background music,
 * phone ringtone/ringback, and voice playback across all scene transitions.
 */
class GameAudioCoordinator(
    private val backgroundMusicPlayer: BackgroundMusicPlayer,
    private val callSoundController: CallSoundController,
    private val callerVoicePlayer: CallerVoicePlayer
) {
    private var currentStage: GameStage = GameStage.START
    private var activeCallContact: StoryContact? = null
    private var callSessionToken: Long = 0L

    val hasUploadedBackgroundMusic: Boolean
        get() = backgroundMusicPlayer.hasUploadedTrack()

    val hasPlayableBackgroundMusic: Boolean
        get() = backgroundMusicPlayer.hasPlayableTrack()

    val isBackgroundMusicPlaying: Boolean
        get() = backgroundMusicPlayer.isPlaying

    val isRingtonePlaying: Boolean
        get() = callSoundController.isRingtonePlaying

    val isRingbackPlaying: Boolean
        get() = callSoundController.isRingbackPlaying

    val isCallerVoicePlaying: Boolean
        get() = callerVoicePlayer.isPlaying

    fun hasVoiceRecording(cueId: String): Boolean = callerVoicePlayer.hasRecording(cueId)

    fun onEnterStart() {
        callSessionToken++
        activeCallContact = null
        currentStage = GameStage.START
        callSoundController.stopRingtone()
        callSoundController.stopRingbackTone()
        callerVoicePlayer.stop()
        backgroundMusicPlayer.startOrResumeLoop(
            targetVolume = BackgroundMusicPlayer.DEFAULT_AMBIENT_VOLUME,
            fadeDurationMs = 1400L
        )
    }

    fun onEnterBlackScreenIntro() {
        callSessionToken++
        activeCallContact = null
        currentStage = GameStage.BLACK_SCREEN_INTRO
        callSoundController.stopRingtone()
        callSoundController.stopRingbackTone()
        callerVoicePlayer.stop()
        backgroundMusicPlayer.startOrResumeLoop(
            targetVolume = BackgroundMusicPlayer.DEFAULT_AMBIENT_VOLUME,
            fadeDurationMs = 1000L
        )
    }

    fun onEnterIncomingCall() {
        val token = ++callSessionToken
        activeCallContact = null
        currentStage = GameStage.INCOMING_CALL
        callerVoicePlayer.stop()
        callSoundController.stopRingbackTone()
        callSoundController.stopRingtone()
        backgroundMusicPlayer.fadeOutAndStop(fadeDurationMs = 550L) {
            if (token == callSessionToken && currentStage == GameStage.INCOMING_CALL) {
                callSoundController.startRingtone()
            }
        }
    }

    fun onAnswerCall() {
        callSessionToken++
        activeCallContact = null
        currentStage = GameStage.ACTIVE_CALL
        callSoundController.stopRingtone()
        callSoundController.stopRingbackTone()
        backgroundMusicPlayer.stopImmediately()
        callerVoicePlayer.stop()
        callSoundController.playConnectCue()
    }

    fun onDeclineCall() {
        callSessionToken++
        activeCallContact = null
        currentStage = GameStage.GAME_OVER
        callSoundController.stopRingtone()
        callSoundController.stopRingbackTone()
        callerVoicePlayer.stop()
        backgroundMusicPlayer.stopImmediately()
    }

    fun onEndCallAndContinueStory() {
        callSessionToken++
        activeCallContact = null
        currentStage = GameStage.POST_CALL_THOUGHT
        callSoundController.stopRingtone()
        callSoundController.stopRingbackTone()
        callerVoicePlayer.stop()
        callSoundController.playHangUpCue()
        backgroundMusicPlayer.startOrResumeLoop(
            targetVolume = BackgroundMusicPlayer.DEFAULT_AMBIENT_VOLUME,
            fadeDurationMs = 1500L
        )
    }

    fun onEnterStoryScene(stage: GameStage) {
        callSessionToken++
        activeCallContact = null
        currentStage = stage
        callSoundController.stopRingtone()
        callSoundController.stopRingbackTone()
        callerVoicePlayer.stop()
        backgroundMusicPlayer.startOrResumeLoop(
            targetVolume = BackgroundMusicPlayer.DEFAULT_AMBIENT_VOLUME,
            fadeDurationMs = 1400L
        )
    }

    /**
     * Initiates a phone call to one of the five contacts.
     * Smoothly lowers background music to complete silence before/during phone recordings,
     * prevents overlapping voices, and keeps music silent until the call scene ends.
     */
    fun onEnterContactCall(contact: StoryContact) {
        val token = ++callSessionToken
        activeCallContact = contact
        currentStage = GameStage.CONTACT_BRANCH
        callSoundController.stopRingtone()
        callSoundController.stopRingbackTone()
        callerVoicePlayer.stop()

        when (contact) {
            StoryContact.GHAITH -> {
                backgroundMusicPlayer.fadeOutAndStop(fadeDurationMs = 450L)
                callSoundController.startRingbackTone()
            }
            StoryContact.ILYAS -> {
                backgroundMusicPlayer.fadeOutAndStop(fadeDurationMs = 450L)
                callSoundController.playBeepCue()
            }
            StoryContact.HANI,
            StoryContact.NIHAD,
            StoryContact.ASMAA -> {
                callSoundController.playConnectCue()
                backgroundMusicPlayer.fadeOutAndStop(fadeDurationMs = 650L) {
                    if (token == callSessionToken &&
                        currentStage == GameStage.CONTACT_BRANCH &&
                        activeCallContact == contact
                    ) {
                        val cueId = contact.voiceCueId
                        if (cueId != null && callerVoicePlayer.hasRecording(cueId)) {
                            callerVoicePlayer.play(cueId) {
                                if (token == callSessionToken &&
                                    currentStage == GameStage.CONTACT_BRANCH &&
                                    activeCallContact == contact
                                ) {
                                    backgroundMusicPlayer.startOrResumeLoop(
                                        targetVolume = BackgroundMusicPlayer.DEFAULT_AMBIENT_VOLUME,
                                        fadeDurationMs = 1500L
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    fun playCallerVoice(cueId: String, onCompleted: () -> Unit = {}) {
        if (currentStage != GameStage.ACTIVE_CALL && currentStage != GameStage.CONTACT_BRANCH) return
        backgroundMusicPlayer.stopImmediately()
        callSoundController.stopRingtone()
        callerVoicePlayer.play(cueId, onCompleted)
    }

    fun prepareCallerVoice(cueId: String): Boolean {
        return callerVoicePlayer.prepare(cueId)
    }

    fun setMuted(muted: Boolean) {
        callSoundController.setMuted(muted)
    }

    fun setSpeakerphone(enabled: Boolean) {
        callSoundController.setSpeakerphone(enabled)
        callerVoicePlayer.setVolumeScale(if (enabled) 1.0f else 0.78f)
    }

    fun onAppPaused() {
        callSessionToken++
        callSoundController.stopRingtone()
        callSoundController.stopRingbackTone()
        callerVoicePlayer.stop()
        backgroundMusicPlayer.pauseForLifecycle()
    }

    fun onAppResumed(stage: GameStage) {
        currentStage = stage
        when (stage) {
            GameStage.START,
            GameStage.BLACK_SCREEN_INTRO,
            GameStage.POST_CALL_THOUGHT,
            GameStage.CONTACT_SELECTION,
            GameStage.DESTINATION_SELECTION -> {
                callSessionToken++
                activeCallContact = null
                callSoundController.stopRingtone()
                callSoundController.stopRingbackTone()
                callerVoicePlayer.stop()
                backgroundMusicPlayer.startOrResumeLoop(
                    targetVolume = BackgroundMusicPlayer.DEFAULT_AMBIENT_VOLUME,
                    fadeDurationMs = 900L
                )
            }

            GameStage.INCOMING_CALL -> {
                callSessionToken++
                activeCallContact = null
                backgroundMusicPlayer.stopImmediately()
                callSoundController.stopRingbackTone()
                callerVoicePlayer.stop()
                callSoundController.startRingtone()
            }

            GameStage.ACTIVE_CALL,
            GameStage.CONTACT_BRANCH -> {
                backgroundMusicPlayer.stopImmediately()
                callSoundController.stopRingtone()
                if (stage == GameStage.CONTACT_BRANCH && activeCallContact == StoryContact.GHAITH) {
                    callSoundController.startRingbackTone()
                }
            }

            GameStage.GAME_OVER -> {
                callSessionToken++
                activeCallContact = null
                backgroundMusicPlayer.stopImmediately()
                callSoundController.stopRingtone()
                callSoundController.stopRingbackTone()
                callerVoicePlayer.stop()
            }
        }
    }

    fun release() {
        callSessionToken++
        activeCallContact = null
        callSoundController.release()
        callerVoicePlayer.release()
        backgroundMusicPlayer.release()
    }
}
