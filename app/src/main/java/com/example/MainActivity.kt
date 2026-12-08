package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.AndroidBackgroundMusicPlayer
import com.example.audio.AndroidCallSoundController
import com.example.audio.AndroidCallerVoicePlayer
import com.example.audio.GameAudioCoordinator
import com.example.data.DataStorePlayerPreferencesRepository
import com.example.story.StoryContact
import com.example.ui.screens.ActiveCallScreen
import com.example.ui.screens.BlackScreenIntro
import com.example.ui.screens.ContactBranchScreen
import com.example.ui.screens.ContactSelectionScreen
import com.example.ui.screens.DestinationSelectionScreen
import com.example.ui.screens.GameOverScreen
import com.example.ui.screens.IncomingCallScreen
import com.example.ui.screens.PostCallThoughtScreen
import com.example.ui.screens.StartScreen
import com.example.ui.state.GameStage
import com.example.ui.state.WakeUpViewModel
import com.example.ui.theme.PureBlack
import com.example.ui.theme.WakeUpTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )

        val appContext = applicationContext
        val preferencesRepository = DataStorePlayerPreferencesRepository(appContext)
        val audioCoordinator = GameAudioCoordinator(
            backgroundMusicPlayer = AndroidBackgroundMusicPlayer(appContext),
            callSoundController = AndroidCallSoundController(appContext),
            callerVoicePlayer = AndroidCallerVoicePlayer(appContext)
        )

        setContent {
            val wakeUpViewModel: WakeUpViewModel = viewModel(
                factory = WakeUpViewModel.Factory(
                    preferencesRepository = preferencesRepository,
                    audioCoordinator = audioCoordinator
                )
            )
            WakeUpApp(viewModel = wakeUpViewModel)
        }
    }
}

@Composable
fun WakeUpApp(
    viewModel: WakeUpViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> viewModel.onHostPaused()
                Lifecycle.Event.ON_RESUME -> viewModel.onHostResumed()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    WakeUpTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(PureBlack)
            ) {
                AnimatedContent(
                    targetState = uiState.stage,
                    transitionSpec = {
                        val enterDuration = when (targetState) {
                            GameStage.BLACK_SCREEN_INTRO -> 950
                            GameStage.INCOMING_CALL -> 650
                            else -> 700
                        }
                        val exitDuration = when (targetState) {
                            GameStage.BLACK_SCREEN_INTRO -> 900
                            else -> 600
                        }
                        fadeIn(animationSpec = tween(durationMillis = enterDuration)) togetherWith
                            fadeOut(animationSpec = tween(durationMillis = exitDuration))
                    },
                    label = "wake_up_scene_transition"
                ) { stage ->
                    when (stage) {
                        GameStage.START -> {
                            StartScreen(
                                playerName = uiState.playerNameInput,
                                isNameEmptyError = uiState.isNameEmptyError,
                                onPlayerNameChanged = viewModel::onPlayerNameChanged,
                                onStartGameClicked = viewModel::onStartGameClicked
                            )
                        }

                        GameStage.BLACK_SCREEN_INTRO -> {
                            BlackScreenIntro(
                                playerName = uiState.savedPlayerName,
                                onSequenceFinished = viewModel::onBlackScreenSequenceFinished,
                                onCancelToStart = viewModel::onReturnToStart
                            )
                        }

                        GameStage.INCOMING_CALL -> {
                            IncomingCallScreen(
                                onAnswerCall = viewModel::onAnswerCallClicked,
                                onDeclineCall = viewModel::onDeclineCallClicked,
                                onCancelToStart = viewModel::onReturnToStart
                            )
                        }

                        GameStage.ACTIVE_CALL -> {
                            ActiveCallScreen(
                                playerName = uiState.savedPlayerName,
                                isConnecting = uiState.isCallConnecting,
                                callDurationSeconds = uiState.callDurationSeconds,
                                isMuted = uiState.isMuted,
                                isSpeakerOn = uiState.isSpeakerOn,
                                dialogueSession = uiState.dialogueSession,
                                onToggleMute = viewModel::onToggleMute,
                                onToggleSpeaker = viewModel::onToggleSpeaker,
                                onEndCall = viewModel::onEndCallClicked,
                                onAdvanceDialogue = viewModel::onAdvanceDialogue,
                                onDialogueLineRevealCompleted = viewModel::onDialogueLineRevealCompleted,
                                onSelectDialogueChoice = viewModel::onSelectDialogueChoice,
                                onReturnToStart = viewModel::onReturnToStart
                            )
                        }

                        GameStage.POST_CALL_THOUGHT -> {
                            PostCallThoughtScreen(
                                playerName = uiState.savedPlayerName,
                                dialogueSession = uiState.dialogueSession,
                                onContinueToContacts = viewModel::onContinueToContactSelection,
                                onAdvanceDialogue = viewModel::onAdvanceDialogue,
                                onDialogueLineRevealCompleted = viewModel::onDialogueLineRevealCompleted,
                                onSelectDialogueChoice = viewModel::onSelectDialogueChoice,
                                onReturnToStart = viewModel::onReturnToStart
                            )
                        }

                        GameStage.CONTACT_SELECTION -> {
                            ContactSelectionScreen(
                                contacts = StoryContact.entries,
                                visitedContacts = uiState.visitedContacts,
                                collectedClues = uiState.collectedClues,
                                onSelectContact = viewModel::onSelectContact,
                                onContinueToDestination = viewModel::onContinueToDestinationSelection,
                                onReturnToStart = viewModel::onReturnToStart
                            )
                        }

                        GameStage.CONTACT_BRANCH -> {
                            val selectedContact = uiState.selectedContact ?: StoryContact.GHAITH
                            ContactBranchScreen(
                                contact = selectedContact,
                                playerName = uiState.savedPlayerName,
                                hasVoiceRecording = uiState.hasSelectedContactVoiceRecording,
                                dialogueSession = uiState.dialogueSession,
                                onAdvanceDialogue = viewModel::onAdvanceDialogue,
                                onDialogueLineRevealCompleted = viewModel::onDialogueLineRevealCompleted,
                                onSelectDialogueChoice = viewModel::onSelectDialogueChoice,
                                onReturnToContacts = viewModel::onReturnToContactSelection
                            )
                        }

                        GameStage.DESTINATION_SELECTION -> {
                            DestinationSelectionScreen(
                                playerName = uiState.savedPlayerName,
                                routeStep = uiState.destinationRouteStep,
                                oldManStep = uiState.oldManStep,
                                collectedClues = uiState.collectedClues,
                                collectedItems = uiState.collectedItems,
                                clubPhonePinInput = uiState.clubPhonePinInput,
                                clubPhonePinError = uiState.clubPhonePinError,
                                onChooseDestination = viewModel::onChooseDestination,
                                onUniversityBusBreakDown = viewModel::onUniversityBusBreakDown,
                                onInspectClubPhone = viewModel::onInspectClubPhone,
                                onClubPinDigitPressed = viewModel::onClubPinDigitPressed,
                                onClubPinBackspace = viewModel::onClubPinBackspace,
                                onClubPinClear = viewModel::onClubPinClear,
                                onCollectItem = viewModel::onCollectItem,
                                onProceedToLighthouseEntrance = viewModel::onProceedToLighthouseEntrance,
                                onLighthouseEnterClicked = viewModel::onLighthouseEnterClicked,
                                onLighthouseReturnClicked = viewModel::onLighthouseReturnClicked,
                                onDismissNoReturnToEntrance = viewModel::onDismissNoReturnToEntrance,
                                onOldManAskGhaith = viewModel::onOldManAskGhaith,
                                onOldManAskWael = viewModel::onOldManAskWael,
                                onOldManAskHowKnowName = viewModel::onOldManAskHowKnowName,
                                onOldManReturnToQuestion = viewModel::onOldManReturnToQuestion,
                                onOldManConfirmGhaithYes = viewModel::onOldManConfirmGhaithYes,
                                onOldManConfirmGhaithNo = viewModel::onOldManConfirmGhaithNo,
                                onOldManContinueToFollow = viewModel::onOldManContinueToFollow,
                                onOldManFollowIntoDarkness = viewModel::onOldManFollowIntoDarkness,
                                onBackPressed = viewModel::onDestinationBackClicked,
                                onBackToContacts = viewModel::onReturnToContactSelection,
                                onReturnToStart = viewModel::onReturnToStart
                            )
                        }

                        GameStage.GAME_OVER -> {
                            GameOverScreen(
                                onRetryCall = viewModel::onRetryIncomingCall,
                                onReturnToStart = viewModel::onReturnToStart
                            )
                        }
                    }
                }
            }
        }
    }
}
