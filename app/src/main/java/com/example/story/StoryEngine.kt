package com.example.story

/**
 * Clues discovered while exploring contacts and story events.
 */
enum class CollectedClue(
    val id: String,
    val arabicLabel: String
) {
    NUMBER_TWO(
        id = "clue_number_2",
        arabicLabel = "الرقم 2"
    ),
    VITAMIN_C(
        id = "clue_vitamin_c",
        arabicLabel = "فيتامين C"
    );

    companion object {
        fun fromId(id: String): CollectedClue? = entries.firstOrNull { it.id == id }
    }
}

enum class ContactInteractionType {
    UNANSWERED,
    SERVICE_MESSAGE_WITH_BEEP,
    VOICE_DIALOGUE
}

/**
 * Contact definitions for the post-call phone choice sequence.
 * Each contact maps to its own isolated StoryNode branch with exact behavior and voice slot.
 */
enum class StoryContact(
    val id: String,
    val arabicName: String,
    val branchNodeId: String,
    val selectedFlag: String,
    val interactionType: ContactInteractionType,
    val voiceCueId: String? = null,
    val voicePlaceholderLabel: String? = null,
    val grantedClue: CollectedClue? = null
) {
    GHAITH(
        id = "ghaith",
        arabicName = "غيث",
        branchNodeId = "branch_contact_ghaith",
        selectedFlag = "contact_selected_ghaith",
        interactionType = ContactInteractionType.UNANSWERED
    ),
    ILYAS(
        id = "ilyas",
        arabicName = "إلياس",
        branchNodeId = "branch_contact_ilyas",
        selectedFlag = "contact_selected_ilyas",
        interactionType = ContactInteractionType.SERVICE_MESSAGE_WITH_BEEP,
        grantedClue = CollectedClue.NUMBER_TWO
    ),
    HANI(
        id = "hani",
        arabicName = "هاني",
        branchNodeId = "branch_contact_hani",
        selectedFlag = "contact_selected_hani",
        interactionType = ContactInteractionType.VOICE_DIALOGUE,
        voiceCueId = "voice_hani",
        voicePlaceholderLabel = "تسجيل صوتي: هاني (hani.wav)"
    ),
    NIHAD(
        id = "nihad",
        arabicName = "نهاد",
        branchNodeId = "branch_contact_nihad",
        selectedFlag = "contact_selected_nihad",
        interactionType = ContactInteractionType.VOICE_DIALOGUE,
        voiceCueId = "voice_nihad",
        voicePlaceholderLabel = "تسجيل صوتي: نهاد (nihad.wav)",
        grantedClue = CollectedClue.VITAMIN_C
    ),
    ASMAA(
        id = "asmaa",
        arabicName = "أسماء",
        branchNodeId = "branch_contact_asmaa",
        selectedFlag = "contact_selected_asmaa",
        interactionType = ContactInteractionType.VOICE_DIALOGUE,
        voiceCueId = "voice_asmaa_nadia",
        voicePlaceholderLabel = "تسجيل صوتي: نهاد عبر هاتف أسماء (asma.wav)",
        grantedClue = CollectedClue.NUMBER_TWO
    )
}

/**
 * Coordinates dialogue progression, choice branching, and player name interpolation.
 */
data class DialogueSessionState(
    val currentNode: StoryNode? = null,
    val lineIndex: Int = 0,
    val isLineFullyRevealed: Boolean = false,
    val recordedFlags: Set<String> = emptySet()
) {
    val currentLine: DialogueLine?
        get() = currentNode?.lines?.getOrNull(lineIndex)

    val hasNextLine: Boolean
        get() = currentNode != null && lineIndex < currentNode.lines.lastIndex

    val visibleChoices: List<StoryChoice>
        get() = if (currentNode != null && !hasNextLine && (currentLine == null || isLineFullyRevealed)) {
            currentNode.choices
        } else {
            emptyList()
        }

    val isAwaitingFutureContent: Boolean
        get() = currentNode != null && currentNode.lines.isEmpty() && currentNode.choices.isEmpty()
}

interface StoryScriptRegistry {
    fun getNode(nodeId: String): StoryNode?
}

object MilestoneOneStoryRegistry : StoryScriptRegistry {
    const val NODE_ACTIVE_CALL_ENTRY = "milestone_1_active_call_entry"
    const val NODE_POST_CALL_THOUGHT = "post_call_thought"
    const val NODE_CONTACT_SELECTION = "contact_selection"
    const val NODE_DESTINATION_SELECTION = "destination_selection"

    val contactChoices: List<StoryChoice> = StoryContact.entries.map { contact ->
        StoryChoice(
            id = contact.id,
            labelTemplate = contact.arabicName,
            nextNodeId = contact.branchNodeId,
            recordedFlag = contact.selectedFlag
        )
    }

    private val nodes: Map<String, StoryNode> = buildMap {
        put(
            NODE_ACTIVE_CALL_ENTRY,
            StoryNode(
                id = NODE_ACTIVE_CALL_ENTRY,
                backdrop = SceneBackdrop.DARK_PHONE_GLOW,
                presentationMode = ScenePresentationMode.SIMULATED_PHONE_CALL,
                lines = emptyList(),
                choices = emptyList()
            )
        )
        put(
            NODE_POST_CALL_THOUGHT,
            StoryNode(
                id = NODE_POST_CALL_THOUGHT,
                backdrop = SceneBackdrop.BEDROOM_WINDOW,
                presentationMode = ScenePresentationMode.VISUAL_NOVEL_OVERLAY,
                lines = emptyList(),
                choices = emptyList(),
                nextNodeId = NODE_CONTACT_SELECTION
            )
        )
        put(
            NODE_CONTACT_SELECTION,
            StoryNode(
                id = NODE_CONTACT_SELECTION,
                backdrop = SceneBackdrop.DARK_PHONE_GLOW,
                presentationMode = ScenePresentationMode.VISUAL_NOVEL_OVERLAY,
                lines = emptyList(),
                choices = contactChoices
            )
        )
        put(
            StoryContact.GHAITH.branchNodeId,
            StoryNode(
                id = StoryContact.GHAITH.branchNodeId,
                backdrop = SceneBackdrop.DARK_PHONE_GLOW,
                presentationMode = ScenePresentationMode.SIMULATED_PHONE_CALL,
                lines = listOf(
                    DialogueLine(
                        id = "ghaith_unanswered",
                        speaker = Speaker.Narrator,
                        textTemplate = "المكالمة لم يُرد عليها."
                    )
                ),
                choices = emptyList()
            )
        )
        put(
            StoryContact.ILYAS.branchNodeId,
            StoryNode(
                id = StoryContact.ILYAS.branchNodeId,
                backdrop = SceneBackdrop.DARK_PHONE_GLOW,
                presentationMode = ScenePresentationMode.SIMULATED_PHONE_CALL,
                lines = listOf(
                    DialogueLine(
                        id = "ilyas_out_of_service",
                        speaker = Speaker.Character("إلياس"),
                        textTemplate = "هذا الرقم خارج الخدمة، اضغط على الرقم 2 واترك رسالة صوتية بعد سماع الصافرة."
                    )
                ),
                choices = emptyList()
            )
        )
        put(
            StoryContact.HANI.branchNodeId,
            StoryNode(
                id = StoryContact.HANI.branchNodeId,
                backdrop = SceneBackdrop.DARK_PHONE_GLOW,
                presentationMode = ScenePresentationMode.SIMULATED_PHONE_CALL,
                lines = listOf(
                    DialogueLine(
                        id = "hani_dialogue_1",
                        speaker = Speaker.Character("هاني"),
                        textTemplate = "وي بشرى، إذا باغيا تسقسيني على غيث خليته في المنارة... تبالي مكانش مليح، تهلي في روحك.",
                        voiceCueId = "voice_hani"
                    )
                ),
                choices = emptyList()
            )
        )
        put(
            StoryContact.NIHAD.branchNodeId,
            StoryNode(
                id = StoryContact.NIHAD.branchNodeId,
                backdrop = SceneBackdrop.DARK_PHONE_GLOW,
                presentationMode = ScenePresentationMode.SIMULATED_PHONE_CALL,
                lines = listOf(
                    DialogueLine(
                        id = "nihad_dialogue_1",
                        speaker = Speaker.Character("نهاد"),
                        textTemplate = "أهلا بشرى، سمحيلي راني مريضة شويا لاقريب وكملي فيتامين C، وماغاديش نروح تقرى اليوم، تهلي في روحك.",
                        voiceCueId = "voice_nihad"
                    )
                ),
                choices = emptyList()
            )
        )
        put(
            StoryContact.ASMAA.branchNodeId,
            StoryNode(
                id = StoryContact.ASMAA.branchNodeId,
                backdrop = SceneBackdrop.DARK_PHONE_GLOW,
                presentationMode = ScenePresentationMode.SIMULATED_PHONE_CALL,
                lines = listOf(
                    DialogueLine(
                        id = "asmaa_nadia_dialogue_1",
                        speaker = Speaker.Character("نهاد"),
                        textTemplate = "ويي بشرى، أنا نهاد، توجور نسات تليفونها عندي كيما مداري... غادي تطلع في الكوس تع 2 خاطرش تقرى قاع مع الحشية.",
                        voiceCueId = "voice_asmaa_nadia"
                    )
                ),
                choices = emptyList()
            )
        )
        put(
            NODE_DESTINATION_SELECTION,
            StoryNode(
                id = NODE_DESTINATION_SELECTION,
                backdrop = SceneBackdrop.BEDROOM_WINDOW,
                presentationMode = ScenePresentationMode.VISUAL_NOVEL_OVERLAY,
                lines = emptyList(),
                choices = emptyList()
            )
        )
    }

    override fun getNode(nodeId: String): StoryNode? = nodes[nodeId]
}

class StoryEngine(
    private val registry: StoryScriptRegistry = MilestoneOneStoryRegistry
) {
    fun startNode(
        nodeId: String,
        existingFlags: Set<String> = emptySet()
    ): DialogueSessionState {
        val node = registry.getNode(nodeId)
        return DialogueSessionState(
            currentNode = node,
            lineIndex = 0,
            isLineFullyRevealed = node?.lines?.isEmpty() ?: true,
            recordedFlags = existingFlags
        )
    }

    fun markCurrentLineRevealed(state: DialogueSessionState): DialogueSessionState {
        return state.copy(isLineFullyRevealed = true)
    }

    fun advanceOrReveal(state: DialogueSessionState): DialogueSessionState {
        val node = state.currentNode ?: return state
        if (node.lines.isEmpty()) return state

        if (!state.isLineFullyRevealed) {
            return state.copy(isLineFullyRevealed = true)
        }

        return if (state.hasNextLine) {
            state.copy(
                lineIndex = state.lineIndex + 1,
                isLineFullyRevealed = false
            )
        } else if (node.choices.isEmpty() && node.nextNodeId != null) {
            startNode(node.nextNodeId, state.recordedFlags)
        } else {
            state
        }
    }

    fun selectChoice(
        state: DialogueSessionState,
        choice: StoryChoice
    ): DialogueSessionState {
        val updatedFlags = if (choice.recordedFlag != null) {
            state.recordedFlags + choice.recordedFlag
        } else {
            state.recordedFlags
        }
        return startNode(choice.nextNodeId, updatedFlags)
    }
}
