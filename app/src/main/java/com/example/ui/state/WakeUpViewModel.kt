package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.BackgroundMusicPlayer
import com.example.audio.CallSoundController
import com.example.audio.CallerVoicePlayer
import com.example.audio.GameAudioCoordinator
import com.example.audio.NoOpBackgroundMusicPlayer
import com.example.audio.NoOpCallerVoicePlayer
import com.example.data.PlayerPreferencesRepository
import com.example.story.CollectedClue
import com.example.story.CollectedItem
import com.example.story.DestinationChoice
import com.example.story.DestinationRouteStep
import com.example.story.DialogueSessionState
import com.example.story.OldManEncounterStep
import com.example.story.MilestoneOneStoryRegistry
import com.example.story.StoryChoice
import com.example.story.StoryContact
import com.example.story.StoryEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class GameStage {
    START,
    BLACK_SCREEN_INTRO,
    INCOMING_CALL,
    ACTIVE_CALL,
    POST_CALL_THOUGHT,
    CONTACT_SELECTION,
    CONTACT_BRANCH,
    DESTINATION_SELECTION,
    GAME_OVER
}

data class WakeUpUiState(
    val stage: GameStage = GameStage.START,
    val playerNameInput: String = PlayerPreferencesRepository.DEFAULT_PLAYER_NAME,
    val savedPlayerName: String = PlayerPreferencesRepository.DEFAULT_PLAYER_NAME,
    val isNameEmptyError: Boolean = false,
    val isCallConnecting: Boolean = true,
    val callDurationSeconds: Long = 0L,
    val isMuted: Boolean = false,
    val isSpeakerOn: Boolean = false,
    val selectedContact: StoryContact? = null,
    val visitedContacts: Set<StoryContact> = emptySet(),
    val collectedClues: Set<CollectedClue> = emptySet(),
    val collectedItems: Set<CollectedItem> = emptySet(),
    val destinationRouteStep: DestinationRouteStep = DestinationRouteStep.CHOOSE_DESTINATION,
    val oldManStep: OldManEncounterStep = OldManEncounterStep.INITIAL_QUESTION,
    val clubPhonePinInput: String = "",
    val clubPhonePinError: Boolean = false,
    val hasUploadedBackgroundMusic: Boolean = false,
    val hasSelectedContactVoiceRecording: Boolean = false,
    val dialogueSession: DialogueSessionState = DialogueSessionState()
)

class WakeUpViewModel(
    private val preferencesRepository: PlayerPreferencesRepository,
    private val audioCoordinator: GameAudioCoordinator,
    private val storyEngine: StoryEngine = StoryEngine()
) : ViewModel() {

    constructor(
        preferencesRepository: PlayerPreferencesRepository,
        soundController: CallSoundController,
        backgroundMusicPlayer: BackgroundMusicPlayer = NoOpBackgroundMusicPlayer(),
        callerVoicePlayer: CallerVoicePlayer = NoOpCallerVoicePlayer(),
        storyEngine: StoryEngine = StoryEngine()
    ) : this(
        preferencesRepository = preferencesRepository,
        audioCoordinator = GameAudioCoordinator(
            backgroundMusicPlayer = backgroundMusicPlayer,
            callSoundController = soundController,
            callerVoicePlayer = callerVoicePlayer
        ),
        storyEngine = storyEngine
    )

    private val _uiState = MutableStateFlow(
        WakeUpUiState(hasUploadedBackgroundMusic = audioCoordinator.hasUploadedBackgroundMusic)
    )
    val uiState: StateFlow<WakeUpUiState> = _uiState.asStateFlow()

    private var callTimerJob: Job? = null
    private var hasUserEditedName: Boolean = false

    init {
        audioCoordinator.onEnterStart()
        viewModelScope.launch {
            val storedName = preferencesRepository.playerNameFlow.first()
            val storedClues = preferencesRepository.collectedCluesFlow.first()
                .mapNotNull { CollectedClue.fromId(it) }
                .toSet()
            val storedItems = preferencesRepository.collectedItemsFlow.first()
                .mapNotNull { CollectedItem.fromId(it) }
                .toSet()
            _uiState.update { current ->
                current.copy(
                    savedPlayerName = storedName,
                    playerNameInput = if (hasUserEditedName) current.playerNameInput else storedName,
                    collectedClues = current.collectedClues + storedClues,
                    collectedItems = current.collectedItems + storedItems
                )
            }
        }
    }

    fun onPlayerNameChanged(newName: String) {
        hasUserEditedName = true
        _uiState.update {
            it.copy(
                playerNameInput = newName,
                isNameEmptyError = false
            )
        }
    }

    fun onStartGameClicked() {
        val trimmedName = _uiState.value.playerNameInput.trim()
        if (trimmedName.isEmpty()) {
            _uiState.update { it.copy(isNameEmptyError = true) }
            return
        }

        viewModelScope.launch {
            preferencesRepository.savePlayerName(trimmedName)
        }

        stopCallTimer()
        audioCoordinator.onEnterBlackScreenIntro()

        _uiState.update {
            it.copy(
                savedPlayerName = trimmedName,
                playerNameInput = trimmedName,
                isNameEmptyError = false,
                selectedContact = null,
                stage = GameStage.BLACK_SCREEN_INTRO
            )
        }
    }

    fun onBlackScreenSequenceFinished() {
        if (_uiState.value.stage != GameStage.BLACK_SCREEN_INTRO) return
        _uiState.update {
            it.copy(
                stage = GameStage.INCOMING_CALL,
                isCallConnecting = true,
                callDurationSeconds = 0L
            )
        }
        audioCoordinator.onEnterIncomingCall()
    }

    fun onAnswerCallClicked() {
        if (_uiState.value.stage != GameStage.INCOMING_CALL) return
        audioCoordinator.onAnswerCall()

        val initialDialogue = storyEngine.startNode(MilestoneOneStoryRegistry.NODE_ACTIVE_CALL_ENTRY)
        _uiState.update {
            it.copy(
                stage = GameStage.ACTIVE_CALL,
                isCallConnecting = true,
                callDurationSeconds = 0L,
                dialogueSession = initialDialogue
            )
        }
        startCallTimer()
    }

    fun onDeclineCallClicked() {
        if (_uiState.value.stage != GameStage.INCOMING_CALL) return
        audioCoordinator.onDeclineCall()
        stopCallTimer()
        _uiState.update {
            it.copy(stage = GameStage.GAME_OVER)
        }
    }

    fun onEndCallClicked() {
        if (_uiState.value.stage != GameStage.ACTIVE_CALL) return
        stopCallTimer()
        audioCoordinator.onEndCallAndContinueStory()

        val thoughtSession = storyEngine.startNode(
            MilestoneOneStoryRegistry.NODE_POST_CALL_THOUGHT,
            existingFlags = _uiState.value.dialogueSession.recordedFlags
        )
        _uiState.update {
            it.copy(
                stage = GameStage.POST_CALL_THOUGHT,
                isCallConnecting = false,
                isMuted = false,
                isSpeakerOn = false,
                selectedContact = null,
                dialogueSession = thoughtSession
            )
        }
        audioCoordinator.setMuted(false)
        audioCoordinator.setSpeakerphone(false)
    }

    fun onContinueToContactSelection() {
        if (_uiState.value.stage != GameStage.POST_CALL_THOUGHT) return
        audioCoordinator.onEnterStoryScene(GameStage.CONTACT_SELECTION)

        val selectionSession = storyEngine.startNode(
            MilestoneOneStoryRegistry.NODE_CONTACT_SELECTION,
            existingFlags = _uiState.value.dialogueSession.recordedFlags
        )
        _uiState.update {
            it.copy(
                stage = GameStage.CONTACT_SELECTION,
                selectedContact = null,
                dialogueSession = selectionSession
            )
        }
    }

    fun onSelectContact(contact: StoryContact) {
        if (_uiState.value.stage != GameStage.CONTACT_SELECTION) return
        val matchingChoice = MilestoneOneStoryRegistry.contactChoices.firstOrNull {
            it.id == contact.id
        } ?: StoryChoice(
            id = contact.id,
            labelTemplate = contact.arabicName,
            nextNodeId = contact.branchNodeId,
            recordedFlag = contact.selectedFlag
        )
        val nextSession = storyEngine.selectChoice(_uiState.value.dialogueSession, matchingChoice)
        audioCoordinator.onEnterContactCall(contact)

        val newClue = contact.grantedClue
        if (newClue != null) {
            viewModelScope.launch {
                preferencesRepository.saveCollectedClue(newClue.id)
            }
        }

        val hasVoice = contact.voiceCueId?.let { audioCoordinator.hasVoiceRecording(it) } ?: false

        _uiState.update { current ->
            current.copy(
                stage = GameStage.CONTACT_BRANCH,
                selectedContact = contact,
                visitedContacts = current.visitedContacts + contact,
                collectedClues = if (newClue != null) current.collectedClues + newClue else current.collectedClues,
                hasSelectedContactVoiceRecording = hasVoice,
                dialogueSession = nextSession
            )
        }
    }

    fun onReturnToContactSelection() {
        if (_uiState.value.stage != GameStage.CONTACT_BRANCH &&
            _uiState.value.stage != GameStage.DESTINATION_SELECTION
        ) {
            return
        }
        audioCoordinator.onEnterStoryScene(GameStage.CONTACT_SELECTION)
        val selectionSession = storyEngine.startNode(
            MilestoneOneStoryRegistry.NODE_CONTACT_SELECTION,
            existingFlags = _uiState.value.dialogueSession.recordedFlags
        )
        _uiState.update {
            it.copy(
                stage = GameStage.CONTACT_SELECTION,
                selectedContact = null,
                hasSelectedContactVoiceRecording = false,
                dialogueSession = selectionSession
            )
        }
    }

    fun onContinueToDestinationSelection() {
        if (_uiState.value.stage != GameStage.CONTACT_SELECTION) return
        audioCoordinator.onEnterStoryScene(GameStage.DESTINATION_SELECTION)
        val destinationSession = storyEngine.startNode(
            MilestoneOneStoryRegistry.NODE_DESTINATION_SELECTION,
            existingFlags = _uiState.value.dialogueSession.recordedFlags
        )
        _uiState.update {
            it.copy(
                stage = GameStage.DESTINATION_SELECTION,
                selectedContact = null,
                destinationRouteStep = DestinationRouteStep.CHOOSE_DESTINATION,
                clubPhonePinInput = "",
                clubPhonePinError = false,
                dialogueSession = destinationSession
            )
        }
    }

    fun onChooseDestination(choice: DestinationChoice) {
        if (_uiState.value.stage != GameStage.DESTINATION_SELECTION) return
        val nextStep = when (choice) {
            DestinationChoice.UNIVERSITY -> DestinationRouteStep.UNIVERSITY_BUS_TRAVELLING
            DestinationChoice.EL_MANARAH_CLUB -> DestinationRouteStep.CLUB_INTERIOR_DISCOVERY
            DestinationChoice.ARZEW_LIGHTHOUSE -> DestinationRouteStep.LIGHTHOUSE_BEACH_BOAT
        }
        _uiState.update {
            it.copy(
                destinationRouteStep = nextStep,
                clubPhonePinInput = "",
                clubPhonePinError = false
            )
        }
    }

    fun onUniversityBusBreakDown() {
        if (_uiState.value.destinationRouteStep != DestinationRouteStep.UNIVERSITY_BUS_TRAVELLING) return
        _uiState.update {
            it.copy(destinationRouteStep = DestinationRouteStep.UNIVERSITY_BUS_BROKEN)
        }
    }

    fun onInspectClubPhone() {
        if (_uiState.value.destinationRouteStep != DestinationRouteStep.CLUB_INTERIOR_DISCOVERY) return
        _uiState.update {
            it.copy(
                destinationRouteStep = DestinationRouteStep.CLUB_PHONE_PASSWORD,
                clubPhonePinInput = "",
                clubPhonePinError = false
            )
        }
    }

    fun onClubPinDigitPressed(digit: Char) {
        if (_uiState.value.destinationRouteStep != DestinationRouteStep.CLUB_PHONE_PASSWORD) return
        if (!digit.isDigit()) return
        val current = _uiState.value.clubPhonePinInput
        if (current.length >= 4) return

        val updated = current + digit
        if (updated.length < 4) {
            _uiState.update {
                it.copy(
                    clubPhonePinInput = updated,
                    clubPhonePinError = false
                )
            }
        } else if (updated == "2006") {
            _uiState.update {
                it.copy(
                    clubPhonePinInput = updated,
                    clubPhonePinError = false,
                    destinationRouteStep = DestinationRouteStep.CLUB_PHONE_MESSAGES
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    clubPhonePinInput = "",
                    clubPhonePinError = true
                )
            }
        }
    }

    fun onClubPinBackspace() {
        if (_uiState.value.destinationRouteStep != DestinationRouteStep.CLUB_PHONE_PASSWORD) return
        _uiState.update {
            it.copy(
                clubPhonePinInput = it.clubPhonePinInput.dropLast(1),
                clubPhonePinError = false
            )
        }
    }

    fun onClubPinClear() {
        if (_uiState.value.destinationRouteStep != DestinationRouteStep.CLUB_PHONE_PASSWORD) return
        _uiState.update {
            it.copy(
                clubPhonePinInput = "",
                clubPhonePinError = false
            )
        }
    }

    fun onCollectItem(item: CollectedItem) {
        viewModelScope.launch {
            preferencesRepository.saveCollectedItem(item.id)
        }
        _uiState.update { current ->
            current.copy(collectedItems = current.collectedItems + item)
        }
    }

    fun onProceedToLighthouseEntrance() {
        val step = _uiState.value.destinationRouteStep
        if (step != DestinationRouteStep.CLUB_PHONE_MESSAGES &&
            step != DestinationRouteStep.LIGHTHOUSE_BEACH_BOAT
        ) {
            return
        }
        _uiState.update {
            it.copy(destinationRouteStep = DestinationRouteStep.LIGHTHOUSE_ENTRANCE)
        }
    }

    fun onLighthouseReturnClicked() {
        if (_uiState.value.destinationRouteStep != DestinationRouteStep.LIGHTHOUSE_ENTRANCE) return
        _uiState.update {
            it.copy(destinationRouteStep = DestinationRouteStep.LIGHTHOUSE_NO_RETURN)
        }
    }

    fun onDismissNoReturnToEntrance() {
        if (_uiState.value.destinationRouteStep != DestinationRouteStep.LIGHTHOUSE_NO_RETURN) return
        _uiState.update {
            it.copy(destinationRouteStep = DestinationRouteStep.LIGHTHOUSE_ENTRANCE)
        }
    }

    fun onLighthouseEnterClicked() {
        if (_uiState.value.destinationRouteStep != DestinationRouteStep.LIGHTHOUSE_ENTRANCE &&
            _uiState.value.destinationRouteStep != DestinationRouteStep.LIGHTHOUSE_NO_RETURN
        ) {
            return
        }
        _uiState.update {
            it.copy(
                destinationRouteStep = DestinationRouteStep.LIGHTHOUSE_INSIDE,
                oldManStep = OldManEncounterStep.INITIAL_QUESTION
            )
        }
    }

    fun onOldManAskGhaith() {
        if (_uiState.value.destinationRouteStep != DestinationRouteStep.LIGHTHOUSE_INSIDE) return
        _uiState.update { it.copy(oldManStep = OldManEncounterStep.GHAITH_LAUGH_AND_ASK) }
    }

    fun onOldManAskWael() {
        if (_uiState.value.destinationRouteStep != DestinationRouteStep.LIGHTHOUSE_INSIDE) return
        _uiState.update { it.copy(oldManStep = OldManEncounterStep.WAEL_RESPONSE) }
    }

    fun onOldManAskHowKnowName() {
        if (_uiState.value.destinationRouteStep != DestinationRouteStep.LIGHTHOUSE_INSIDE) return
        _uiState.update { it.copy(oldManStep = OldManEncounterStep.WHO_ARE_YOU_RESPONSE) }
    }

    fun onOldManReturnToQuestion() {
        if (_uiState.value.destinationRouteStep != DestinationRouteStep.LIGHTHOUSE_INSIDE) return
        _uiState.update { it.copy(oldManStep = OldManEncounterStep.INITIAL_QUESTION) }
    }

    fun onOldManConfirmGhaithYes() {
        if (_uiState.value.destinationRouteStep != DestinationRouteStep.LIGHTHOUSE_INSIDE) return
        _uiState.update { it.copy(oldManStep = OldManEncounterStep.GHAITH_YES_WARNING) }
    }

    fun onOldManConfirmGhaithNo() {
        if (_uiState.value.destinationRouteStep != DestinationRouteStep.LIGHTHOUSE_INSIDE) return
        _uiState.update { it.copy(oldManStep = OldManEncounterStep.GHAITH_NO_CONSEQUENCE) }
    }

    fun onOldManContinueToFollow() {
        if (_uiState.value.destinationRouteStep != DestinationRouteStep.LIGHTHOUSE_INSIDE) return
        _uiState.update { it.copy(oldManStep = OldManEncounterStep.GHAITH_FOLLOW_ME) }
    }

    fun onOldManFollowIntoDarkness() {
        if (_uiState.value.destinationRouteStep != DestinationRouteStep.LIGHTHOUSE_INSIDE) return
        _uiState.update { it.copy(oldManStep = OldManEncounterStep.FINAL_WALK_AND_BLACKOUT) }
    }

    fun onDestinationBackClicked() {
        if (_uiState.value.stage != GameStage.DESTINATION_SELECTION) return
        when (_uiState.value.destinationRouteStep) {
            DestinationRouteStep.CHOOSE_DESTINATION -> onReturnToContactSelection()
            DestinationRouteStep.UNIVERSITY_BUS_TRAVELLING,
            DestinationRouteStep.UNIVERSITY_BUS_BROKEN,
            DestinationRouteStep.CLUB_INTERIOR_DISCOVERY,
            DestinationRouteStep.LIGHTHOUSE_BEACH_BOAT,
            DestinationRouteStep.LIGHTHOUSE_ENTRANCE -> {
                _uiState.update {
                    it.copy(
                        destinationRouteStep = DestinationRouteStep.CHOOSE_DESTINATION,
                        clubPhonePinInput = "",
                        clubPhonePinError = false
                    )
                }
            }
            DestinationRouteStep.CLUB_PHONE_PASSWORD,
            DestinationRouteStep.CLUB_PHONE_MESSAGES -> {
                _uiState.update {
                    it.copy(
                        destinationRouteStep = DestinationRouteStep.CLUB_INTERIOR_DISCOVERY,
                        clubPhonePinInput = "",
                        clubPhonePinError = false
                    )
                }
            }
            DestinationRouteStep.LIGHTHOUSE_NO_RETURN -> onDismissNoReturnToEntrance()
            DestinationRouteStep.LIGHTHOUSE_INSIDE -> {
                when (_uiState.value.oldManStep) {
                    OldManEncounterStep.INITIAL_QUESTION -> {
                        _uiState.update {
                            it.copy(destinationRouteStep = DestinationRouteStep.LIGHTHOUSE_ENTRANCE)
                        }
                    }
                    OldManEncounterStep.WAEL_RESPONSE,
                    OldManEncounterStep.WHO_ARE_YOU_RESPONSE,
                    OldManEncounterStep.GHAITH_LAUGH_AND_ASK -> {
                        _uiState.update { it.copy(oldManStep = OldManEncounterStep.INITIAL_QUESTION) }
                    }
                    OldManEncounterStep.GHAITH_NO_CONSEQUENCE,
                    OldManEncounterStep.GHAITH_YES_WARNING,
                    OldManEncounterStep.GHAITH_FOLLOW_ME -> {
                        _uiState.update { it.copy(oldManStep = OldManEncounterStep.GHAITH_LAUGH_AND_ASK) }
                    }
                    OldManEncounterStep.FINAL_WALK_AND_BLACKOUT -> {
                        _uiState.update {
                            it.copy(
                                destinationRouteStep = DestinationRouteStep.LIGHTHOUSE_ENTRANCE,
                                oldManStep = OldManEncounterStep.INITIAL_QUESTION
                            )
                        }
                    }
                }
            }
        }
    }

    fun onPlayCallerVoice(cueId: String, onCompleted: () -> Unit = {}) {
        audioCoordinator.playCallerVoice(cueId, onCompleted)
    }

    fun onToggleMute() {
        val nextMuted = !_uiState.value.isMuted
        audioCoordinator.setMuted(nextMuted)
        _uiState.update { it.copy(isMuted = nextMuted) }
    }

    fun onToggleSpeaker() {
        val nextSpeaker = !_uiState.value.isSpeakerOn
        audioCoordinator.setSpeakerphone(nextSpeaker)
        _uiState.update { it.copy(isSpeakerOn = nextSpeaker) }
    }

    fun onRetryIncomingCall() {
        stopCallTimer()
        _uiState.update {
            it.copy(
                stage = GameStage.INCOMING_CALL,
                isCallConnecting = true,
                callDurationSeconds = 0L,
                isMuted = false,
                isSpeakerOn = false
            )
        }
        audioCoordinator.setMuted(false)
        audioCoordinator.setSpeakerphone(false)
        audioCoordinator.onEnterIncomingCall()
    }

    fun onReturnToStart() {
        stopCallTimer()
        audioCoordinator.setMuted(false)
        audioCoordinator.setSpeakerphone(false)
        audioCoordinator.onEnterStart()
        _uiState.update {
            it.copy(
                stage = GameStage.START,
                isCallConnecting = true,
                callDurationSeconds = 0L,
                isMuted = false,
                isSpeakerOn = false,
                selectedContact = null,
                oldManStep = OldManEncounterStep.INITIAL_QUESTION,
                hasSelectedContactVoiceRecording = false,
                dialogueSession = DialogueSessionState()
            )
        }
    }

    fun onAdvanceDialogue() {
        val currentSession = _uiState.value.dialogueSession
        val nextSession = storyEngine.advanceOrReveal(currentSession)
        _uiState.update { current ->
            current.copy(dialogueSession = nextSession)
        }
        val nextCueId = nextSession.currentLine?.voiceCueId
        if (nextCueId != null && nextSession.currentLine?.id != currentSession.currentLine?.id) {
            audioCoordinator.playCallerVoice(nextCueId)
        }
    }

    fun onDialogueLineRevealCompleted() {
        _uiState.update { current ->
            current.copy(
                dialogueSession = storyEngine.markCurrentLineRevealed(current.dialogueSession)
            )
        }
    }

    fun onSelectDialogueChoice(choice: StoryChoice) {
        val matchedContact = StoryContact.entries.firstOrNull { it.branchNodeId == choice.nextNodeId }
        if (matchedContact != null && _uiState.value.stage == GameStage.CONTACT_SELECTION) {
            onSelectContact(matchedContact)
            return
        }
        _uiState.update { current ->
            current.copy(
                dialogueSession = storyEngine.selectChoice(current.dialogueSession, choice)
            )
        }
    }

    fun onHostPaused() {
        audioCoordinator.onAppPaused()
    }

    fun onHostResumed() {
        audioCoordinator.onAppResumed(_uiState.value.stage)
    }

    private fun startCallTimer() {
        stopCallTimer()
        callTimerJob = viewModelScope.launch {
            delay(850L)
            _uiState.update { it.copy(isCallConnecting = false) }
            while (true) {
                delay(1000L)
                _uiState.update { it.copy(callDurationSeconds = it.callDurationSeconds + 1L) }
            }
        }
    }

    private fun stopCallTimer() {
        callTimerJob?.cancel()
        callTimerJob = null
    }

    override fun onCleared() {
        stopCallTimer()
        audioCoordinator.release()
        super.onCleared()
    }

    class Factory(
        private val preferencesRepository: PlayerPreferencesRepository,
        private val audioCoordinator: GameAudioCoordinator
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WakeUpViewModel(
                preferencesRepository = preferencesRepository,
                audioCoordinator = audioCoordinator
            ) as T
        }
    }
}
