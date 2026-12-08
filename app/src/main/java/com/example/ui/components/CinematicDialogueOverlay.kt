package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.story.DialogueLine
import com.example.story.DialogueSessionState
import com.example.story.Speaker
import com.example.story.StoryChoice
import com.example.ui.theme.AmberLantern
import com.example.ui.theme.ColdTeal
import com.example.ui.theme.MistGray
import com.example.ui.theme.NoirSlate
import com.example.ui.theme.NoirSurfaceVariant
import com.example.ui.theme.SubtleBorder
import kotlinx.coroutines.delay

/**
 * Reusable visual novel dialogue & choice overlay prepared for Milestone 2+ scenes.
 */
@Composable
fun CinematicDialogueHost(
    session: DialogueSessionState,
    playerName: String,
    onRevealCompleted: () -> Unit,
    onAdvance: () -> Unit,
    onSelectChoice: (StoryChoice) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val currentLine = session.currentLine
        if (currentLine != null) {
            TypewriterDialogueCard(
                line = currentLine,
                playerName = playerName,
                isLineFullyRevealed = session.isLineFullyRevealed,
                onRevealCompleted = onRevealCompleted,
                onAdvance = onAdvance
            )
        } else if (session.isAwaitingFutureContent) {
            AwaitingMilestoneCard()
        }

        AnimatedVisibility(
            visible = session.visibleChoices.isNotEmpty(),
            enter = fadeIn() + slideInVertically { it / 3 },
            exit = fadeOut()
        ) {
            DialogueChoicesList(
                choices = session.visibleChoices,
                playerName = playerName,
                onSelectChoice = onSelectChoice
            )
        }
    }
}

@Composable
private fun AwaitingMilestoneCard() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dialogue_system_ready_card"),
        shape = RoundedCornerShape(20.dp),
        color = NoirSlate.copy(alpha = 0.82f),
        border = BorderStroke(1.dp, SubtleBorder.copy(alpha = 0.85f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(R.string.active_call_awaiting_voice),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.active_call_milestone_note),
                style = MaterialTheme.typography.bodyMedium,
                color = MistGray,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun TypewriterDialogueCard(
    line: DialogueLine,
    playerName: String,
    isLineFullyRevealed: Boolean,
    onRevealCompleted: () -> Unit,
    onAdvance: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fullText = remember(line.id, playerName) { line.resolveText(playerName) }
    var visibleChars by remember(line.id) {
        mutableIntStateOf(if (isLineFullyRevealed) fullText.length else 0)
    }

    LaunchedEffect(line.id, isLineFullyRevealed, fullText) {
        if (isLineFullyRevealed) {
            visibleChars = fullText.length
            return@LaunchedEffect
        }
        visibleChars = 0
        for (i in 1..fullText.length) {
            delay(line.typingSpeedMsPerChar)
            visibleChars = i
        }
        onRevealCompleted()
    }

    val unknownLabel = stringResource(R.string.caller_unknown)
    val speakerName = remember(line.speaker, playerName, unknownLabel) {
        line.speaker.resolveName(playerName, unknownLabel)
    }
    val speakerAccent = when (line.speaker) {
        Speaker.UnknownCaller -> ColdTeal
        Speaker.Player -> AmberLantern
        else -> MistGray
    }

    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = speakerAccent.copy(alpha = 0.25f)),
                onClick = onAdvance
            )
            .testTag("dialogue_box"),
        shape = RoundedCornerShape(20.dp),
        color = NoirSlate.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (speakerName.isNotEmpty()) {
                Text(
                    text = speakerName,
                    style = MaterialTheme.typography.labelLarge,
                    color = speakerAccent,
                    modifier = Modifier.testTag("dialogue_speaker_name")
                )
            }
            Text(
                text = fullText.take(visibleChars),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("dialogue_text")
            )
            if (isLineFullyRevealed) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        tint = speakerAccent.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
fun DialogueChoicesList(
    choices: List<StoryChoice>,
    playerName: String,
    onSelectChoice: (StoryChoice) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        choices.forEach { choice ->
            val label = remember(choice.id, playerName) { choice.resolveLabel(playerName) }
            val interactionSource = remember { MutableInteractionSource() }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = ripple(color = AmberLantern.copy(alpha = 0.3f)),
                        onClick = { onSelectChoice(choice) }
                    )
                    .testTag("choice_${choice.id}"),
                shape = RoundedCornerShape(14.dp),
                color = NoirSurfaceVariant.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, AmberLantern.copy(alpha = 0.45f))
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                )
            }
        }
    }
}
