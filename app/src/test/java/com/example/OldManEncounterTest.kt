package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.audio.BackgroundMusicPlayer
import com.example.audio.CallSoundController
import com.example.audio.CallerVoicePlayer
import com.example.audio.GameAudioCoordinator
import com.example.data.InMemoryPlayerPreferencesRepository
import com.example.story.CollectedClue
import com.example.story.DestinationRouteStep
import com.example.story.OldManEncounterStep
import com.example.story.StoryContact
import com.example.ui.state.GameStage
import com.example.ui.state.WakeUpViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OldManEncounterTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private class FakeMusicPlayer : BackgroundMusicPlayer {
        override var isPlaying: Boolean = false
        override var currentVolume: Float = 0f
        override fun hasUploadedTrack(): Boolean = false
        override fun hasPlayableTrack(): Boolean = true
        override fun startOrResumeLoop(targetVolume: Float, fadeDurationMs: Long) {
            isPlaying = true
            currentVolume = targetVolume
        }
        override fun fadeOutAndStop(fadeDurationMs: Long, onStopped: () -> Unit) {
            isPlaying = false
            onStopped()
        }
        override fun stopImmediately() { isPlaying = false }
        override fun pauseForLifecycle() { isPlaying = false }
        override fun release() { isPlaying = false }
    }

    private class FakeCallSound : CallSoundController {
        override var isRingtonePlaying: Boolean = false
        override var isRingbackPlaying: Boolean = false
        override fun startRingtone() { isRingtonePlaying = true }
        override fun stopRingtone() { isRingtonePlaying = false }
        override fun startRingbackTone() { isRingbackPlaying = true }
        override fun stopRingbackTone() { isRingbackPlaying = false }
        override fun playConnectCue() {}
        override fun playHangUpCue() {}
        override fun playBeepCue() {}
        override fun setMuted(muted: Boolean) {}
        override fun setSpeakerphone(enabled: Boolean) {}
        override fun release() {}
    }

    private class FakeVoicePlayer : CallerVoicePlayer {
        override var isPlaying: Boolean = false
        override var preparedCueId: String? = null
        override fun hasRecording(cueId: String): Boolean = false
        override fun prepare(cueId: String): Boolean = false
        override fun play(cueId: String, onCompleted: () -> Unit) {}
        override fun setVolumeScale(scale: Float) {}
        override fun stop() {}
        override fun release() {}
    }

    @Test
    fun `cinematic intro renders progressive setting and leads to audio prompt`() {
        val viewModel = createViewModel()
        composeTestRule.setContent { WakeUpApp(viewModel = viewModel) }

        composeTestRule.onNodeWithTag("start_game_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals(GameStage.BLACK_SCREEN_INTRO, viewModel.uiState.value.stage)
        composeTestRule.onNodeWithTag("cinematic_intro_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("ليلة هادئة، والظلام يلفّ الغرفة بصمتٍ ثقيل…").assertIsDisplayed()

        // Tap through the 3 intro narrative beats to reach the black screen audio prompt
        composeTestRule.onNodeWithTag("black_screen_tap_area").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("تجلس بشرى قرب النافذة، تراقب السكون في الخارج مع اقتراب منتصف الليل.")
            .assertIsDisplayed()

        composeTestRule.onNodeWithTag("black_screen_tap_area").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("وفجأة، يوشك هذا الهدوء أن ينكسر…").assertIsDisplayed()

        composeTestRule.onNodeWithTag("black_screen_tap_area").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("black_screen_message").assertIsDisplayed()
    }

    @Test
    fun `broken bus and club phone transitions display وين نروح الآن`() {
        val viewModel = createViewModel()
        navigateToDestinationSelection(viewModel)

        composeTestRule.onNodeWithTag("dest_choice_university").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("university_bus_continue_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("university_bus_cinematic_shot").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("هل هذه إشارة؟").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("وين نروح الآن؟").performScrollTo().assertIsDisplayed()

        // Follow university choice to club and unlock Ghaith's phone
        composeTestRule.onNodeWithTag("uni_choice_club").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("club_inspect_phone_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        listOf('2', '0', '0', '6').forEach { digit ->
            composeTestRule.onNodeWithTag("pin_key_$digit").performScrollTo().performClick()
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("أنا بانتظارك عند شاطئ CNS لنذهب معاً إلى المنارة.").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("أنا قادم.").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("وين نروح الآن؟").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `old man wael and who choices reply accurately and return to initial question`() {
        val viewModel = createViewModel()
        navigateToLighthouseInside(viewModel)

        composeTestRule.onNodeWithText("على من راكي تحوسي بشرى؟").performScrollTo().assertIsDisplayed()

        // Choice 2: Looking for Wael
        composeTestRule.onNodeWithTag("old_man_choice_wael").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(OldManEncounterStep.WAEL_RESPONSE, viewModel.uiState.value.oldManStep)
        composeTestRule.onNodeWithText("صايي هذاك دار لي عليه، كثر خيره.").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("old_man_back_to_question_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(OldManEncounterStep.INITIAL_QUESTION, viewModel.uiState.value.oldManStep)
        composeTestRule.onNodeWithText("على من راكي تحوسي بشرى؟").performScrollTo().assertIsDisplayed()

        // Choice 3: How do you know my name?
        composeTestRule.onNodeWithTag("old_man_choice_who").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(OldManEncounterStep.WHO_ARE_YOU_RESPONSE, viewModel.uiState.value.oldManStep)
        composeTestRule.onNodeWithText("أنا نعرفكم قاع بصح حتى واحد فيكم ما يعرفني.").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("old_man_back_to_question_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(OldManEncounterStep.INITIAL_QUESTION, viewModel.uiState.value.oldManStep)
        composeTestRule.onNodeWithTag("old_man_choice_ghaith").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `old man ghaith yes path converges on تبعيني and enters final blackout`() {
        val viewModel = createViewModel()
        navigateToLighthouseInside(viewModel)

        composeTestRule.onNodeWithTag("old_man_choice_ghaith").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("نسيه راه في عالم آخر، ماراكيش تشوفي بلي سمح حتى في خاتم...").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("ديني عنده.").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("راكي متأكدة؟").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("old_man_confirm_yes_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(OldManEncounterStep.GHAITH_YES_WARNING, viewModel.uiState.value.oldManStep)
        composeTestRule.onNodeWithText("ما غاديش تتحملي.").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("نتحمل، مهم نشوفه.").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("old_man_converge_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(OldManEncounterStep.GHAITH_FOLLOW_ME, viewModel.uiState.value.oldManStep)
        composeTestRule.onNodeWithText("تبعيني.").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("old_man_follow_darkness_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(OldManEncounterStep.FINAL_WALK_AND_BLACKOUT, viewModel.uiState.value.oldManStep)
        composeTestRule.onNodeWithTag("lighthouse_final_black_screen").assertIsDisplayed()
    }

    @Test
    fun `old man ghaith no path shows consequence automatic reply and converges on تبعيني`() {
        val viewModel = createViewModel()
        navigateToLighthouseInside(viewModel)

        composeTestRule.onNodeWithTag("old_man_choice_ghaith").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("old_man_confirm_no_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(OldManEncounterStep.GHAITH_NO_CONSEQUENCE, viewModel.uiState.value.oldManStep)
        composeTestRule.onNodeWithText("نتي الخاسرة.").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("صايي ديني عنده.").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("old_man_converge_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(OldManEncounterStep.GHAITH_FOLLOW_ME, viewModel.uiState.value.oldManStep)
        composeTestRule.onNodeWithText("تبعيني.").performScrollTo().assertIsDisplayed()
        assertTrue(CollectedClue.NUMBER_TWO in viewModel.uiState.value.collectedClues)
    }

    private fun createViewModel(): WakeUpViewModel {
        return WakeUpViewModel(
            preferencesRepository = InMemoryPlayerPreferencesRepository(),
            audioCoordinator = GameAudioCoordinator(
                backgroundMusicPlayer = FakeMusicPlayer(),
                callSoundController = FakeCallSound(),
                callerVoicePlayer = FakeVoicePlayer()
            )
        )
    }

    private fun navigateToDestinationSelection(viewModel: WakeUpViewModel) {
        composeTestRule.setContent { WakeUpApp(viewModel = viewModel) }
        composeTestRule.runOnIdle {
            viewModel.onStartGameClicked()
            viewModel.onBlackScreenSequenceFinished()
            viewModel.onAnswerCallClicked()
            viewModel.onEndCallClicked()
            viewModel.onContinueToContactSelection()
            viewModel.onSelectContact(StoryContact.ILYAS)
            viewModel.onReturnToContactSelection()
            viewModel.onContinueToDestinationSelection()
        }
        composeTestRule.waitForIdle()
        assertEquals(GameStage.DESTINATION_SELECTION, viewModel.uiState.value.stage)
    }

    private fun navigateToLighthouseInside(viewModel: WakeUpViewModel) {
        navigateToDestinationSelection(viewModel)
        composeTestRule.runOnIdle {
            viewModel.onChooseDestination(com.example.story.DestinationChoice.ARZEW_LIGHTHOUSE)
            viewModel.onProceedToLighthouseEntrance()
            viewModel.onLighthouseEnterClicked()
        }
        composeTestRule.waitForIdle()
        assertEquals(DestinationRouteStep.LIGHTHOUSE_INSIDE, viewModel.uiState.value.destinationRouteStep)
    }
}
