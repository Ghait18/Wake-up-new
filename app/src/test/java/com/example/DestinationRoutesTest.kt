package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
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
import com.example.story.CollectedItem
import com.example.story.DestinationRouteStep
import com.example.story.StoryContact
import com.example.ui.state.GameStage
import com.example.ui.state.WakeUpViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DestinationRoutesTest {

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
        override fun stopImmediately() {
            isPlaying = false
        }
        override fun pauseForLifecycle() {
            isPlaying = false
        }
        override fun release() {
            isPlaying = false
        }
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
    fun `destination selection shows question وين نروح and three choices`() {
        val repo = InMemoryPlayerPreferencesRepository()
        val viewModel = createViewModel(repo)
        navigateToDestinationSelection(viewModel)

        composeTestRule.onNodeWithTag("destination_question_text").assertIsDisplayed()
        composeTestRule.onNodeWithText("وين نروح؟").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dest_choice_university").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("dest_choice_club").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("dest_choice_lighthouse").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `university route breaks down shows exact line and offers club and lighthouse choices`() {
        val repo = InMemoryPlayerPreferencesRepository()
        val viewModel = createViewModel(repo)
        navigateToDestinationSelection(viewModel)

        composeTestRule.onNodeWithTag("dest_choice_university").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(DestinationRouteStep.UNIVERSITY_BUS_TRAVELLING, viewModel.uiState.value.destinationRouteStep)
        composeTestRule.onNodeWithTag("university_bus_travelling_text").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("university_bus_continue_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(DestinationRouteStep.UNIVERSITY_BUS_BROKEN, viewModel.uiState.value.destinationRouteStep)
        composeTestRule.onNodeWithText("هل هذه إشارة؟").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("uni_choice_club").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("uni_choice_lighthouse").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("uni_choice_club").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(DestinationRouteStep.CLUB_INTERIOR_DISCOVERY, viewModel.uiState.value.destinationRouteStep)
    }

    @Test
    fun `club route requires pin 2006 unlocks wael and ghaith messages saves phone and reaches lighthouse`() {
        val repo = InMemoryPlayerPreferencesRepository()
        val viewModel = createViewModel(repo)
        navigateToDestinationSelection(viewModel)

        composeTestRule.onNodeWithTag("dest_choice_club").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(DestinationRouteStep.CLUB_INTERIOR_DISCOVERY, viewModel.uiState.value.destinationRouteStep)

        composeTestRule.onNodeWithTag("club_inspect_phone_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(DestinationRouteStep.CLUB_PHONE_PASSWORD, viewModel.uiState.value.destinationRouteStep)

        // Wrong PIN (1234) shows error and stays locked
        listOf('1', '2', '3', '4').forEach { digit ->
            composeTestRule.onNodeWithTag("pin_key_$digit").performScrollTo().performClick()
        }
        composeTestRule.waitForIdle()
        assertTrue(viewModel.uiState.value.clubPhonePinError)
        assertEquals(DestinationRouteStep.CLUB_PHONE_PASSWORD, viewModel.uiState.value.destinationRouteStep)
        composeTestRule.onNodeWithText("كلمة المرور غير صحيحة").performScrollTo().assertIsDisplayed()

        // Correct PIN (2006) unlocks messages
        listOf('2', '0', '0', '6').forEach { digit ->
            composeTestRule.onNodeWithTag("pin_key_$digit").performScrollTo().performClick()
        }
        composeTestRule.waitForIdle()
        assertEquals(DestinationRouteStep.CLUB_PHONE_MESSAGES, viewModel.uiState.value.destinationRouteStep)
        composeTestRule.onNodeWithText("أنا بانتظارك عند شاطئ CNS لنذهب معاً إلى المنارة.").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("أنا قادم.").performScrollTo().assertIsDisplayed()

        // Take Ghaith's phone
        composeTestRule.onNodeWithTag("take_ghaith_phone_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertTrue(CollectedItem.GHAITH_PHONE in viewModel.uiState.value.collectedItems)
        val persisted = runBlocking { repo.collectedItemsFlow.first() }
        assertTrue(CollectedItem.GHAITH_PHONE.id in persisted)
        composeTestRule.onNodeWithTag("ghaith_phone_taken_badge").performScrollTo().assertIsDisplayed()

        // Proceed to lighthouse entrance
        composeTestRule.onNodeWithTag("club_proceed_to_lighthouse_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(DestinationRouteStep.LIGHTHOUSE_ENTRANCE, viewModel.uiState.value.destinationRouteStep)
    }

    @Test
    fun `direct lighthouse route reveals boat collects all three items notes no wael and converges`() {
        val repo = InMemoryPlayerPreferencesRepository()
        val viewModel = createViewModel(repo)
        navigateToDestinationSelection(viewModel, collectCluesFirst = true)

        // 1. Direct route leads to cinematic beach arrival
        composeTestRule.onNodeWithTag("dest_choice_lighthouse").performScrollTo().performClick()
        composeTestRule.mainClock.advanceTimeBy(4600L)
        composeTestRule.waitForIdle()
        assertEquals(DestinationRouteStep.LIGHTHOUSE_BEACH_BOAT, viewModel.uiState.value.destinationRouteStep)
        composeTestRule.onNodeWithTag("beach_arrival_view").assertIsDisplayed()
        composeTestRule.onNodeWithTag("beach_arrival_line_1").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("beach_arrival_line_2").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("beach_arrival_line_3").performScrollTo().assertIsDisplayed()

        // 2. Approach Ghaith's abandoned boat
        composeTestRule.onNodeWithTag("beach_approach_boat_button").performScrollTo().performClick()
        composeTestRule.mainClock.advanceTimeBy(2500L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("abandoned_boat_view").assertIsDisplayed()
        composeTestRule.onNodeWithTag("abandoned_boat_focus_frame").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("تجد بشرى قارب غيث المتروك على الشاطئ.").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("لا يوجد أي أثر لوائل.").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("beach_to_lighthouse_entrance_button").performScrollTo().assertIsNotEnabled()

        // 3. Inspect and collect Flashlight via boat hotspot close-up
        composeTestRule.onNodeWithTag("boat_hotspot_flashlight").performScrollTo().performClick()
        composeTestRule.mainClock.advanceTimeBy(1200L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("boat_item_closeup_view").assertIsDisplayed()
        composeTestRule.onNodeWithTag("closeup_item_title").assertIsDisplayed()
        composeTestRule.onNodeWithText("مصباح يدوي").assertIsDisplayed()
        composeTestRule.onNodeWithTag("closeup_collect_button").performScrollTo().performClick()
        composeTestRule.mainClock.advanceTimeBy(800L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("closeup_collected_confirm").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("closeup_back_to_boat_button").performScrollTo().performClick()
        composeTestRule.mainClock.advanceTimeBy(2500L)
        composeTestRule.waitForIdle()

        // 4. Inspect and collect Coat via list card close-up
        composeTestRule.onNodeWithTag("collect_item_coat").performScrollTo().performClick()
        composeTestRule.mainClock.advanceTimeBy(1200L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("boat_item_closeup_view").assertIsDisplayed()
        composeTestRule.onNodeWithText("معطف").assertIsDisplayed()
        composeTestRule.onNodeWithTag("closeup_collect_button").performScrollTo().performClick()
        composeTestRule.mainClock.advanceTimeBy(800L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("closeup_collected_confirm").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("closeup_back_to_boat_button").performScrollTo().performClick()
        composeTestRule.mainClock.advanceTimeBy(2500L)
        composeTestRule.waitForIdle()

        // 5. Inspect and collect Ring via boat hotspot close-up (recognizing it as Bouchra's gift to Ghaith)
        composeTestRule.onNodeWithTag("boat_hotspot_ring").performScrollTo().performClick()
        composeTestRule.mainClock.advanceTimeBy(1200L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("boat_item_closeup_view").assertIsDisplayed()
        composeTestRule.onNodeWithText("خاتم").assertIsDisplayed()
        composeTestRule.onNodeWithText("الخاتم الذي أهدته بشرى لغيث سابقاً… لماذا تركه هنا داخل القارب؟")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("closeup_collect_button").performScrollTo().performClick()
        composeTestRule.mainClock.advanceTimeBy(800L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("closeup_collected_confirm").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("closeup_back_to_boat_button").performScrollTo().performClick()
        composeTestRule.mainClock.advanceTimeBy(2500L)
        composeTestRule.waitForIdle()

        assertTrue(CollectedItem.FLASHLIGHT in viewModel.uiState.value.collectedItems)
        assertTrue(CollectedItem.COAT in viewModel.uiState.value.collectedItems)
        assertTrue(CollectedItem.RING in viewModel.uiState.value.collectedItems)
        val persistedItems = runBlocking { repo.collectedItemsFlow.first() }
        assertTrue(CollectedItem.FLASHLIGHT.id in persistedItems)
        assertTrue(CollectedItem.COAT.id in persistedItems)
        assertTrue(CollectedItem.RING.id in persistedItems)

        // 6. Continuity note appears and player proceeds to Lighthouse Entrance
        composeTestRule.onNodeWithTag("boat_continuity_note").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("beach_to_lighthouse_entrance_button")
            .performScrollTo()
            .assertIsEnabled()
            .performClick()
        composeTestRule.waitForIdle()
        assertEquals(DestinationRouteStep.LIGHTHOUSE_ENTRANCE, viewModel.uiState.value.destinationRouteStep)

        // Return shows "لا مجال للتراجع." then returns to entrance allowing entry
        composeTestRule.onNodeWithTag("lighthouse_return_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(DestinationRouteStep.LIGHTHOUSE_NO_RETURN, viewModel.uiState.value.destinationRouteStep)
        composeTestRule.onNodeWithText("لا مجال للتراجع.").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("lighthouse_no_return_continue_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(DestinationRouteStep.LIGHTHOUSE_ENTRANCE, viewModel.uiState.value.destinationRouteStep)

        // Enter lighthouse and verify clues + items are preserved
        composeTestRule.onNodeWithTag("lighthouse_enter_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(DestinationRouteStep.LIGHTHOUSE_INSIDE, viewModel.uiState.value.destinationRouteStep)

        assertTrue(CollectedClue.NUMBER_TWO in viewModel.uiState.value.collectedClues)
        assertTrue(CollectedClue.VITAMIN_C in viewModel.uiState.value.collectedClues)
        composeTestRule.onNodeWithTag("lighthouse_inside_inventory_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("الرقم 2").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("فيتامين C").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("مصباح يدوي").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("معطف").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("خاتم").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `university broken bus choice to lighthouse also enters beach arrival`() {
        val repo = InMemoryPlayerPreferencesRepository()
        val viewModel = createViewModel(repo)
        navigateToDestinationSelection(viewModel)

        composeTestRule.onNodeWithTag("dest_choice_university").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("university_bus_continue_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("uni_choice_lighthouse").performScrollTo().performClick()
        composeTestRule.mainClock.advanceTimeBy(4600L)
        composeTestRule.waitForIdle()

        assertEquals(DestinationRouteStep.LIGHTHOUSE_BEACH_BOAT, viewModel.uiState.value.destinationRouteStep)
        composeTestRule.onNodeWithTag("beach_arrival_view").assertIsDisplayed()
    }

    private fun createViewModel(repo: InMemoryPlayerPreferencesRepository): WakeUpViewModel {
        return WakeUpViewModel(
            preferencesRepository = repo,
            audioCoordinator = GameAudioCoordinator(
                backgroundMusicPlayer = FakeMusicPlayer(),
                callSoundController = FakeCallSound(),
                callerVoicePlayer = FakeVoicePlayer()
            )
        )
    }

    private fun navigateToDestinationSelection(
        viewModel: WakeUpViewModel,
        collectCluesFirst: Boolean = false
    ) {
        composeTestRule.setContent {
            WakeUpApp(viewModel = viewModel)
        }
        composeTestRule.runOnIdle {
            viewModel.onStartGameClicked()
            viewModel.onBlackScreenSequenceFinished()
            viewModel.onAnswerCallClicked()
            viewModel.onEndCallClicked()
            viewModel.onContinueToContactSelection()
            if (collectCluesFirst) {
                viewModel.onSelectContact(StoryContact.ILYAS)
                viewModel.onReturnToContactSelection()
                viewModel.onSelectContact(StoryContact.NIHAD)
                viewModel.onReturnToContactSelection()
            }
            viewModel.onContinueToDestinationSelection()
        }
        composeTestRule.waitForIdle()
        assertEquals(GameStage.DESTINATION_SELECTION, viewModel.uiState.value.stage)
    }
}
