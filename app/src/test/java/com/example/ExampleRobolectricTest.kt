package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.audio.NoOpCallSoundController
import com.example.data.InMemoryPlayerPreferencesRepository
import com.example.story.DialogueLine
import com.example.story.SceneBackdrop
import com.example.story.Speaker
import com.example.story.StoryChoice
import com.example.story.StoryEngine
import com.example.story.StoryNode
import com.example.story.StoryScriptRegistry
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
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `app_name string matches Wake Up`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Wake Up", appName)
    }

    @Test
    fun `start screen shows Wake Up default name Bushra and starts sequence`() {
        val repo = InMemoryPlayerPreferencesRepository()
        val viewModel = WakeUpViewModel(repo, NoOpCallSoundController())

        composeTestRule.setContent {
            WakeUpApp(viewModel = viewModel)
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("game_title_text").assertIsDisplayed()
        composeTestRule.onNodeWithTag("player_name_input").assertTextContains("بشرى")
        composeTestRule.onNodeWithTag("start_game_button").assertIsDisplayed()

        // Customize name and verify persistence + transition to black screen
        composeTestRule.onNodeWithTag("player_name_input").performTextReplacement("سارة")
        composeTestRule.onNodeWithTag("start_game_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals(GameStage.BLACK_SCREEN_INTRO, viewModel.uiState.value.stage)
        val savedName = runBlocking { repo.playerNameFlow.first() }
        assertEquals("سارة", savedName)
        composeTestRule.onNodeWithTag("cinematic_intro_card").assertIsDisplayed()

        // Advance through the 3 cinematic intro beats to reach the audio volume prompt
        repeat(3) {
            composeTestRule.onNodeWithTag("black_screen_tap_area").performClick()
            composeTestRule.waitForIdle()
        }
        composeTestRule.onNodeWithTag("black_screen_message").assertIsDisplayed()
    }

    @Test
    fun `incoming call screen answers into active call with prepared dialogue system`() {
        val repo = InMemoryPlayerPreferencesRepository()
        val viewModel = WakeUpViewModel(repo, NoOpCallSoundController())

        composeTestRule.setContent {
            WakeUpApp(viewModel = viewModel)
        }

        composeTestRule.runOnIdle {
            viewModel.onStartGameClicked()
            viewModel.onBlackScreenSequenceFinished()
        }
        composeTestRule.waitForIdle()

        assertEquals(GameStage.INCOMING_CALL, viewModel.uiState.value.stage)
        composeTestRule.onNodeWithTag("caller_name_text").assertTextContains("رقم مجهول")
        composeTestRule.onNodeWithTag("answer_call_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("decline_call_button").assertIsDisplayed()

        // Press رد (Answer)
        composeTestRule.onNodeWithTag("answer_call_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals(GameStage.ACTIVE_CALL, viewModel.uiState.value.stage)
        composeTestRule.onNodeWithTag("active_caller_name").assertTextContains("رقم مجهول")
        composeTestRule.onNodeWithTag("dialogue_system_ready_card").assertIsDisplayed()
    }

    @Test
    fun `incoming call screen declines into game over and allows retry`() {
        val repo = InMemoryPlayerPreferencesRepository()
        val viewModel = WakeUpViewModel(repo, NoOpCallSoundController())

        composeTestRule.setContent {
            WakeUpApp(viewModel = viewModel)
        }

        composeTestRule.runOnIdle {
            viewModel.onStartGameClicked()
            viewModel.onBlackScreenSequenceFinished()
        }
        composeTestRule.waitForIdle()

        // Press رفض (Decline)
        composeTestRule.onNodeWithTag("decline_call_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals(GameStage.GAME_OVER, viewModel.uiState.value.stage)
        composeTestRule.onNodeWithTag("game_over_title").assertIsDisplayed()
        composeTestRule.onNodeWithText("تم رفض المكالمة من رقم مجهول").assertIsDisplayed()

        // Retry returns to incoming call
        composeTestRule.onNodeWithTag("retry_call_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(GameStage.INCOMING_CALL, viewModel.uiState.value.stage)
    }

    @Test
    fun `story engine interpolates player name and supports choice branching`() {
        val registry = object : StoryScriptRegistry {
            override fun getNode(nodeId: String): StoryNode? = when (nodeId) {
                "n1" -> StoryNode(
                    id = "n1",
                    backdrop = SceneBackdrop.DARK_PHONE_GLOW,
                    lines = listOf(
                        DialogueLine(
                            id = "l1",
                            speaker = Speaker.UnknownCaller,
                            textTemplate = "هل تسمعينني يا {playerName}؟"
                        )
                    ),
                    choices = listOf(
                        StoryChoice(
                            id = "c1",
                            labelTemplate = "نعم، من يتحدث؟",
                            nextNodeId = "n2",
                            recordedFlag = "answered_calmly"
                        )
                    )
                )
                "n2" -> StoryNode(
                    id = "n2",
                    backdrop = SceneBackdrop.DARK_PHONE_GLOW
                )
                else -> null
            }
        }

        val engine = StoryEngine(registry)
        var session = engine.startNode("n1")
        assertEquals("هل تسمعينني يا بشرى؟", session.currentLine?.resolveText("بشرى"))

        // Advance reveals line first, exposing choice
        session = engine.advanceOrReveal(session)
        assertTrue(session.isLineFullyRevealed)
        assertEquals(1, session.visibleChoices.size)

        // Selecting choice records flag and transitions to n2
        session = engine.selectChoice(session, session.visibleChoices.first())
        assertEquals("n2", session.currentNode?.id)
        assertTrue("answered_calmly" in session.recordedFlags)
    }
}
