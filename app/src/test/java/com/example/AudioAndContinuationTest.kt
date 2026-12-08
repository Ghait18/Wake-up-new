package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AndroidBackgroundMusicPlayer
import com.example.audio.AndroidCallSoundController
import com.example.audio.AndroidCallerVoicePlayer
import com.example.audio.BackgroundMusicPlayer
import com.example.audio.CallSoundController
import com.example.audio.CallerVoicePlayer
import com.example.audio.GameAudioCoordinator
import com.example.data.InMemoryPlayerPreferencesRepository
import com.example.story.CollectedClue
import com.example.story.StoryContact
import com.example.ui.state.GameStage
import com.example.ui.state.WakeUpViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AudioAndContinuationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private class RecordingBackgroundMusicPlayer : BackgroundMusicPlayer {
        override var isPlaying: Boolean = false
        override var currentVolume: Float = 0f
        var lastRequestedFadeMs: Long = -1L
        var fadeOutCount: Int = 0
        var immediateStopCount: Int = 0
        var pauseCount: Int = 0

        override fun hasUploadedTrack(): Boolean = false
        override fun hasPlayableTrack(): Boolean = true

        override fun startOrResumeLoop(targetVolume: Float, fadeDurationMs: Long) {
            isPlaying = true
            currentVolume = targetVolume
            lastRequestedFadeMs = fadeDurationMs
        }

        override fun fadeOutAndStop(fadeDurationMs: Long, onStopped: () -> Unit) {
            fadeOutCount++
            isPlaying = false
            currentVolume = 0f
            lastRequestedFadeMs = fadeDurationMs
            onStopped()
        }

        override fun stopImmediately() {
            immediateStopCount++
            isPlaying = false
            currentVolume = 0f
        }

        override fun pauseForLifecycle() {
            pauseCount++
            isPlaying = false
        }

        override fun release() {
            isPlaying = false
            currentVolume = 0f
        }
    }

    private class RecordingCallSoundController : CallSoundController {
        override var isRingtonePlaying: Boolean = false
        override var isRingbackPlaying: Boolean = false
        var startRingtoneCount: Int = 0
        var stopRingtoneCount: Int = 0
        var connectCueCount: Int = 0
        var hangUpCueCount: Int = 0
        var beepCueCount: Int = 0
        var lastMuted: Boolean = false
        var lastSpeaker: Boolean = false

        override fun startRingtone() {
            startRingtoneCount++
            isRingtonePlaying = true
        }

        override fun stopRingtone() {
            if (isRingtonePlaying) {
                stopRingtoneCount++
            }
            isRingtonePlaying = false
        }

        override fun startRingbackTone() {
            isRingbackPlaying = true
        }

        override fun stopRingbackTone() {
            isRingbackPlaying = false
        }

        override fun playConnectCue() {
            connectCueCount++
        }

        override fun playHangUpCue() {
            hangUpCueCount++
        }

        override fun playBeepCue() {
            beepCueCount++
        }

        override fun setMuted(muted: Boolean) {
            lastMuted = muted
        }

        override fun setSpeakerphone(enabled: Boolean) {
            lastSpeaker = enabled
        }

        override fun release() {
            isRingtonePlaying = false
            isRingbackPlaying = false
        }
    }

    private class RecordingCallerVoicePlayer : CallerVoicePlayer {
        override var isPlaying: Boolean = false
        override var preparedCueId: String? = null
        var lastVolumeScale: Float = 0.90f
        var stopCount: Int = 0

        override fun hasRecording(cueId: String): Boolean = false

        override fun prepare(cueId: String): Boolean {
            preparedCueId = cueId
            return true
        }

        override fun play(cueId: String, onCompleted: () -> Unit) {
            preparedCueId = cueId
            isPlaying = true
        }

        override fun setVolumeScale(scale: Float) {
            lastVolumeScale = scale
        }

        override fun stop() {
            if (isPlaying) {
                stopCount++
            }
            isPlaying = false
        }

        override fun release() {
            isPlaying = false
        }
    }

    @Test
    fun `real android wav assets exist and audio players execute playback without error`() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        val rawAudioIds = listOf(
            R.raw.ringtone,
            R.raw.call_beep,
            R.raw.call_connect,
            R.raw.call_hangup,
            R.raw.call_ringback
        )
        rawAudioIds.forEach { resId ->
            context.resources.openRawResourceFd(resId).use { afd ->
                assertTrue("Raw audio resource $resId must be non-empty", afd.length > 1000L)
            }
        }

        val requiredAssets = listOf(
            "audio/wake.mp3",
            "audio/contacts/hani.wav",
            "audio/contacts/nihad.wav",
            "audio/contacts/asma.wav"
        )
        requiredAssets.forEach { assetPath ->
            context.assets.openFd(assetPath).use { afd ->
                assertTrue("Bundled audio asset $assetPath must be non-empty", afd.length > 1000L)
            }
        }

        val bgPlayer = AndroidBackgroundMusicPlayer(context)
        val voicePlayer = AndroidCallerVoicePlayer(context)
        val soundController = AndroidCallSoundController(context)

        assertTrue("wake.mp3 background music must be playable", bgPlayer.hasPlayableTrack())
        assertTrue("wake.mp3 must be detected as integrated music track", bgPlayer.hasUploadedTrack())
        assertEquals("audio/wake.mp3", bgPlayer.findUserUploadedAssetTrackPath())

        bgPlayer.startOrResumeLoop(targetVolume = 0.22f, fadeDurationMs = 0L)
        assertTrue("Background music should start playing in Robolectric/Android", bgPlayer.isPlaying)
        bgPlayer.stopImmediately()
        assertFalse(bgPlayer.isPlaying)

        soundController.startRingtone()
        assertTrue(soundController.isRingtonePlaying)
        soundController.stopRingtone()
        assertFalse(soundController.isRingtonePlaying)

        soundController.startRingbackTone()
        assertTrue(soundController.isRingbackPlaying)
        soundController.stopRingbackTone()
        assertFalse(soundController.isRingbackPlaying)

        soundController.playBeepCue()
        soundController.playConnectCue()
        soundController.playHangUpCue()

        assertTrue(voicePlayer.hasRecording("voice_hani"))
        assertEquals("audio/contacts/hani.wav", voicePlayer.findAssetVoicePath("voice_hani"))
        assertTrue(voicePlayer.hasRecording("voice_nihad"))
        assertEquals("audio/contacts/nihad.wav", voicePlayer.findAssetVoicePath("voice_nihad"))
        assertTrue(voicePlayer.hasRecording("voice_asmaa_nadia"))
        assertEquals("audio/contacts/asma.wav", voicePlayer.findAssetVoicePath("voice_asmaa_nadia"))

        bgPlayer.release()
        voicePlayer.release()
        soundController.release()
    }

    @Test
    fun `audio transitions prevent overlap across start call answer end contact calls and decline`() {
        val music = RecordingBackgroundMusicPlayer()
        val ring = RecordingCallSoundController()
        val voice = RecordingCallerVoicePlayer()
        val coordinator = GameAudioCoordinator(music, ring, voice)
        val viewModel = WakeUpViewModel(
            preferencesRepository = InMemoryPlayerPreferencesRepository(),
            audioCoordinator = coordinator
        )

        assertTrue(music.isPlaying)
        assertFalse(ring.isRingtonePlaying)

        viewModel.onStartGameClicked()
        assertTrue(music.isPlaying)

        viewModel.onBlackScreenSequenceFinished()
        assertEquals(1, music.fadeOutCount)
        assertFalse(music.isPlaying)
        assertTrue(ring.isRingtonePlaying)

        viewModel.onAnswerCallClicked()
        assertFalse(ring.isRingtonePlaying)
        assertFalse(music.isPlaying)
        assertEquals(1, ring.connectCueCount)

        viewModel.onEndCallClicked()
        assertEquals(1, ring.hangUpCueCount)
        assertTrue(music.isPlaying)

        viewModel.onContinueToContactSelection()
        assertTrue(music.isPlaying)

        // Calling Ghaith stops background music and starts ringback
        viewModel.onSelectContact(StoryContact.GHAITH)
        assertFalse(music.isPlaying)
        assertTrue(ring.isRingbackPlaying)

        // Returning stops ringback and resumes background music
        viewModel.onReturnToContactSelection()
        assertFalse(ring.isRingbackPlaying)
        assertTrue(music.isPlaying)

        // Calling Ilyas stops background music and triggers beep
        viewModel.onSelectContact(StoryContact.ILYAS)
        assertFalse(music.isPlaying)
        assertEquals(1, ring.beepCueCount)

        // Continuing to destination selection resumes background music
        viewModel.onReturnToContactSelection()
        assertTrue(music.isPlaying)
        viewModel.onContinueToDestinationSelection()
        assertTrue(music.isPlaying)
    }

    @Test
    fun `hani nihad and asma recordings fade out music completely during calls and fade back in after`() {
        val music = object : BackgroundMusicPlayer {
            override var isPlaying: Boolean = false
            override var currentVolume: Float = 0f
            var fadeOutCalls = 0
            var resumeCalls = 0
            var holdFadeCallback = false
            var pendingStopCallback: (() -> Unit)? = null

            override fun hasUploadedTrack(): Boolean = true
            override fun hasPlayableTrack(): Boolean = true

            override fun startOrResumeLoop(targetVolume: Float, fadeDurationMs: Long) {
                resumeCalls++
                isPlaying = true
                currentVolume = targetVolume
            }

            override fun fadeOutAndStop(fadeDurationMs: Long, onStopped: () -> Unit) {
                fadeOutCalls++
                isPlaying = false
                currentVolume = 0f
                if (holdFadeCallback) {
                    pendingStopCallback = onStopped
                } else {
                    onStopped()
                }
            }

            override fun stopImmediately() {
                isPlaying = false
                currentVolume = 0f
            }

            override fun pauseForLifecycle() {
                isPlaying = false
            }

            override fun release() {
                isPlaying = false
            }
        }
        val ring = RecordingCallSoundController()
        val playedCues = mutableListOf<String>()
        var voiceCompleteCallback: (() -> Unit)? = null
        val voice = object : CallerVoicePlayer {
            override var isPlaying: Boolean = false
            override var preparedCueId: String? = null
            var stopCalls = 0

            override fun hasRecording(cueId: String): Boolean =
                cueId in setOf("voice_hani", "voice_nihad", "voice_asmaa_nadia")

            override fun prepare(cueId: String): Boolean = true

            override fun play(cueId: String, onCompleted: () -> Unit) {
                // Music must be completely silent before voice starts
                assertFalse("Background music must be silent when $cueId starts", music.isPlaying)
                assertEquals(0f, music.currentVolume, 0.001f)
                playedCues.add(cueId)
                preparedCueId = cueId
                isPlaying = true
                voiceCompleteCallback = {
                    isPlaying = false
                    onCompleted()
                }
            }

            override fun setVolumeScale(scale: Float) = Unit

            override fun stop() {
                if (isPlaying) stopCalls++
                isPlaying = false
            }

            override fun release() {
                isPlaying = false
            }
        }

        val viewModel = WakeUpViewModel(
            preferencesRepository = InMemoryPlayerPreferencesRepository(),
            audioCoordinator = GameAudioCoordinator(music, ring, voice)
        )

        // Start & intro keep background music playing smoothly
        assertTrue(music.isPlaying)
        viewModel.onStartGameClicked()
        assertTrue(music.isPlaying)
        viewModel.onBlackScreenSequenceFinished()
        viewModel.onAnswerCallClicked()
        viewModel.onEndCallClicked()
        viewModel.onContinueToContactSelection()
        assertTrue(music.isPlaying)
        assertTrue("Voice must not play automatically before answering a contact", playedCues.isEmpty())

        // Hani, Nihad, and Asmaa calls: music fades out -> voice plays alone -> music stays silent -> fades back in on exit
        val expectedSequence = listOf(
            StoryContact.HANI to "voice_hani",
            StoryContact.NIHAD to "voice_nihad",
            StoryContact.ASMAA to "voice_asmaa_nadia"
        )
        expectedSequence.forEachIndexed { idx, (contact, cueId) ->
            val prevFadeOuts = music.fadeOutCalls
            val prevResumes = music.resumeCalls

            viewModel.onSelectContact(contact)
            assertEquals(prevFadeOuts + 1, music.fadeOutCalls)
            assertFalse("Background music must remain silent during $cueId", music.isPlaying)
            assertTrue("Voice $cueId must play on $contact call", voice.isPlaying)
            assertEquals(cueId, playedCues.last())
            assertEquals(idx + 1, playedCues.size)

            // Recording finishes while on call screen -> background music fades back in smoothly
            voiceCompleteCallback?.invoke()
            assertFalse(voice.isPlaying)
            assertEquals(prevResumes + 1, music.resumeCalls)
            assertTrue("Background music restores after $contact recording completes", music.isPlaying)

            // Leaving call scene keeps music playing seamlessly without restarting
            viewModel.onReturnToContactSelection()
            assertTrue("Background music remains playing after returning from $contact call", music.isPlaying)
        }

        // Exiting early before recording finishes stops voice and restores background music
        val prevResumesEarly = music.resumeCalls
        viewModel.onSelectContact(StoryContact.HANI)
        assertFalse(music.isPlaying)
        assertTrue(voice.isPlaying)
        viewModel.onReturnToContactSelection()
        assertFalse(voice.isPlaying)
        assertEquals(prevResumesEarly + 1, music.resumeCalls)
        assertTrue(music.isPlaying)

        // Anti-overlap guard: leaving a call while music is still fading out cancels delayed voice playback
        music.holdFadeCallback = true
        val countBeforeCancelledCall = playedCues.size
        viewModel.onSelectContact(StoryContact.HANI)
        viewModel.onReturnToContactSelection()
        music.pendingStopCallback?.invoke()
        assertEquals("Cancelled call must not trigger late voice playback", countBeforeCancelledCall, playedCues.size)
    }

    @Test
    fun `ghaith contact is unanswered and returns to contact list`() {
        val repo = InMemoryPlayerPreferencesRepository()
        val music = RecordingBackgroundMusicPlayer()
        val ring = RecordingCallSoundController()
        val viewModel = WakeUpViewModel(repo, ring, music)

        navigateToContactList(viewModel)

        composeTestRule.onNodeWithTag("contact_choice_ghaith").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertEquals(GameStage.CONTACT_BRANCH, viewModel.uiState.value.stage)
        assertEquals(StoryContact.GHAITH, viewModel.uiState.value.selectedContact)
        assertTrue(ring.isRingbackPlaying)
        composeTestRule.onNodeWithText("لا يوجد رد…").assertIsDisplayed()

        composeTestRule.onNodeWithTag("return_to_contacts_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(GameStage.CONTACT_SELECTION, viewModel.uiState.value.stage)
        assertFalse(ring.isRingbackPlaying)
    }

    @Test
    fun `ilyas contact shows out of service message plays beep saves clue 2 and returns`() {
        val repo = InMemoryPlayerPreferencesRepository()
        val music = RecordingBackgroundMusicPlayer()
        val ring = RecordingCallSoundController()
        val viewModel = WakeUpViewModel(repo, ring, music)

        navigateToContactList(viewModel)

        composeTestRule.onNodeWithTag("contact_choice_ilyas").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertEquals(1, ring.beepCueCount)
        assertTrue(CollectedClue.NUMBER_TWO in viewModel.uiState.value.collectedClues)
        val savedClues = runBlocking { repo.collectedCluesFlow.first() }
        assertTrue(CollectedClue.NUMBER_TWO.id in savedClues)

        composeTestRule.runOnIdle { viewModel.onAdvanceDialogue() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText(
            "هذا الرقم خارج الخدمة، اضغط على الرقم 2 واترك رسالة صوتية بعد سماع الصافرة."
        ).assertIsDisplayed()
        composeTestRule.onNodeWithTag("saved_clue_badge").assertIsDisplayed()

        composeTestRule.onNodeWithTag("return_to_contacts_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(GameStage.CONTACT_SELECTION, viewModel.uiState.value.stage)
    }

    @Test
    fun `hani contact shows exact dialogue voice placeholder and working continue button`() {
        val repo = InMemoryPlayerPreferencesRepository()
        val viewModel = WakeUpViewModel(repo, RecordingCallSoundController(), RecordingBackgroundMusicPlayer())

        navigateToContactList(viewModel)

        composeTestRule.onNodeWithTag("contact_choice_hani").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.runOnIdle { viewModel.onAdvanceDialogue() }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("voice_recording_placeholder").assertIsDisplayed()
        composeTestRule.onNodeWithText(
            "وي بشرى، إذا باغيا تسقسيني على غيث خليته في المنارة... تبالي مكانش مليح، تهلي في روحك."
        ).assertIsDisplayed()

        composeTestRule.onNodeWithTag("branch_continue_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(GameStage.CONTACT_SELECTION, viewModel.uiState.value.stage)
    }

    @Test
    fun `nihad contact shows exact dialogue saves vitamin C clue has voice slot and continues`() {
        val repo = InMemoryPlayerPreferencesRepository()
        val viewModel = WakeUpViewModel(repo, RecordingCallSoundController(), RecordingBackgroundMusicPlayer())

        navigateToContactList(viewModel)

        composeTestRule.onNodeWithTag("contact_choice_nihad").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertTrue(CollectedClue.VITAMIN_C in viewModel.uiState.value.collectedClues)
        val savedClues = runBlocking { repo.collectedCluesFlow.first() }
        assertTrue(CollectedClue.VITAMIN_C.id in savedClues)

        composeTestRule.runOnIdle { viewModel.onAdvanceDialogue() }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("voice_recording_placeholder").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText(
            "أهلا بشرى، سمحيلي راني مريضة شويا لاقريب وكملي فيتامين C، وماغاديش نروح تقرى اليوم، تهلي في روحك."
        ).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("saved_clue_badge").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("branch_continue_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(GameStage.CONTACT_SELECTION, viewModel.uiState.value.stage)
    }

    @Test
    fun `asmaa contact displays nadia dialogue saves clue 2 with voice placeholder and continues`() {
        val repo = InMemoryPlayerPreferencesRepository()
        val viewModel = WakeUpViewModel(repo, RecordingCallSoundController(), RecordingBackgroundMusicPlayer())

        navigateToContactList(viewModel)

        composeTestRule.onNodeWithTag("contact_choice_asmaa").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertTrue(CollectedClue.NUMBER_TWO in viewModel.uiState.value.collectedClues)
        val savedClues = runBlocking { repo.collectedCluesFlow.first() }
        assertTrue(CollectedClue.NUMBER_TWO.id in savedClues)

        composeTestRule.runOnIdle { viewModel.onAdvanceDialogue() }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("voice_recording_placeholder").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("dialogue_box").performScrollTo()
        composeTestRule.onNodeWithTag("dialogue_speaker_name", useUnmergedTree = true)
            .assertTextEquals("نهاد")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText(
            "ويي بشرى، أنا نهاد، توجور نسات تليفونها عندي كيما مداري... غادي تطلع في الكوس تع 2 خاطرش تقرى قاع مع الحشية."
        ).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("saved_clue_badge").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("branch_continue_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(GameStage.CONTACT_SELECTION, viewModel.uiState.value.stage)
    }

    @Test
    fun `player can continue to destination selection without calling all five contacts`() {
        val repo = InMemoryPlayerPreferencesRepository()
        val viewModel = WakeUpViewModel(repo, RecordingCallSoundController(), RecordingBackgroundMusicPlayer())

        navigateToContactList(viewModel)

        // Call only one contact (Ilyas) then immediately press متابعة to continue
        composeTestRule.onNodeWithTag("contact_choice_ilyas").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("return_to_contacts_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("contacts_continue_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals(GameStage.DESTINATION_SELECTION, viewModel.uiState.value.stage)
        composeTestRule.onNodeWithTag("destination_selection_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("collected_clues_section").assertIsDisplayed()
        composeTestRule.onNodeWithText("الرقم 2").assertIsDisplayed()
    }

    private fun navigateToContactList(viewModel: WakeUpViewModel) {
        composeTestRule.setContent {
            WakeUpApp(viewModel = viewModel)
        }
        composeTestRule.runOnIdle {
            viewModel.onStartGameClicked()
            viewModel.onBlackScreenSequenceFinished()
            viewModel.onAnswerCallClicked()
            viewModel.onEndCallClicked()
            viewModel.onContinueToContactSelection()
        }
        composeTestRule.waitForIdle()
        assertEquals(GameStage.CONTACT_SELECTION, viewModel.uiState.value.stage)
    }
}
