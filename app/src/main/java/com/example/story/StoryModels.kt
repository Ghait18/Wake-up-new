package com.example.story

/**
 * Reusable story models designed for future chapters and branching dialogue in Wake Up.
 * Use "{playerName}" inside textTemplate or labelTemplate to interpolate the player's saved name.
 */
sealed interface Speaker {
    data object Narrator : Speaker
    data object Player : Speaker
    data object UnknownCaller : Speaker
    data class Character(val displayName: String, val roleLabel: String? = null) : Speaker

    fun resolveName(playerName: String, unknownCallerLabel: String): String = when (this) {
        Narrator -> ""
        Player -> playerName
        UnknownCaller -> unknownCallerLabel
        is Character -> displayName
    }
}

data class DialogueLine(
    val id: String,
    val speaker: Speaker,
    val textTemplate: String,
    val voiceCueId: String? = null,
    val typingSpeedMsPerChar: Long = 28L
) {
    fun resolveText(playerName: String): String =
        textTemplate.replace("{playerName}", playerName)
}

data class StoryChoice(
    val id: String,
    val labelTemplate: String,
    val nextNodeId: String,
    val recordedFlag: String? = null
) {
    fun resolveLabel(playerName: String): String =
        labelTemplate.replace("{playerName}", playerName)
}

enum class SceneBackdrop {
    PURE_BLACK,
    BEDROOM_WINDOW,
    DARK_PHONE_GLOW,
    SILENT_CORRIDOR
}

enum class ScenePresentationMode {
    VISUAL_NOVEL_OVERLAY,
    SIMULATED_PHONE_CALL
}

data class StoryNode(
    val id: String,
    val backdrop: SceneBackdrop,
    val presentationMode: ScenePresentationMode = ScenePresentationMode.VISUAL_NOVEL_OVERLAY,
    val lines: List<DialogueLine> = emptyList(),
    val choices: List<StoryChoice> = emptyList(),
    val nextNodeId: String? = null
)
