package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.story.DialogueSessionState
import com.example.story.StoryChoice
import com.example.ui.components.CinematicDialogueHost
import com.example.ui.theme.AmberLantern
import com.example.ui.theme.CallAnswerGreen
import com.example.ui.theme.CallDeclineCrimson
import com.example.ui.theme.ColdTeal
import com.example.ui.theme.MidnightObsidian
import com.example.ui.theme.MistGray
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.NoirSlate
import com.example.ui.theme.NoirSurfaceVariant
import com.example.ui.theme.SubtleBorder
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun ActiveCallScreen(
    playerName: String,
    isConnecting: Boolean,
    callDurationSeconds: Long,
    isMuted: Boolean,
    isSpeakerOn: Boolean,
    dialogueSession: DialogueSessionState,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onEndCall: () -> Unit,
    onAdvanceDialogue: () -> Unit,
    onDialogueLineRevealCompleted: () -> Unit,
    onSelectDialogueChoice: (StoryChoice) -> Unit,
    onReturnToStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onReturnToStart)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightObsidian)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_call_bg_1796752187491),
            contentDescription = stringResource(R.string.cd_call_background),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MidnightObsidian.copy(alpha = 0.90f),
                            MidnightObsidian.copy(alpha = 0.72f),
                            MidnightObsidian.copy(alpha = 0.94f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Active Call Identity & Timer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.size(72.dp),
                    shape = CircleShape,
                    color = NoirSlate.copy(alpha = 0.90f),
                    border = BorderStroke(1.5.dp, CallAnswerGreen.copy(alpha = 0.65f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = stringResource(R.string.cd_caller_avatar),
                            tint = MistGray,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.caller_unknown),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MoonlightSilver,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("active_caller_name")
                )

                if (isConnecting) {
                    Text(
                        text = stringResource(R.string.active_call_connecting),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ColdTeal,
                        modifier = Modifier.testTag("active_call_status")
                    )
                } else {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = formatCallDuration(callDurationSeconds),
                            style = MaterialTheme.typography.titleMedium,
                            color = CallAnswerGreen,
                            modifier = Modifier.testTag("active_call_timer")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                AmbientVoiceWaveform(
                    isActive = !isConnecting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 260.dp)
                        .height(34.dp)
                )
            }

            // Middle: Prepared Reusable Dialogue & Voice Player Host for Milestone 2+
            CinematicDialogueHost(
                session = dialogueSession,
                playerName = playerName,
                onRevealCompleted = onDialogueLineRevealCompleted,
                onAdvance = onAdvanceDialogue,
                onSelectChoice = onSelectDialogueChoice,
                modifier = Modifier.padding(vertical = 10.dp)
            )

            // Bottom: Functional Call Controls, End Call, & Return to Start
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .padding(bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CallUtilityToggle(
                        label = stringResource(R.string.active_call_mute),
                        contentDescription = stringResource(R.string.cd_mute_call),
                        icon = if (isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        isSelected = isMuted,
                        onClick = onToggleMute,
                        testTag = "mute_call_button"
                    )

                    EndCallRoundButton(
                        label = stringResource(R.string.active_call_end),
                        contentDescription = stringResource(R.string.cd_end_call),
                        onClick = onEndCall
                    )

                    CallUtilityToggle(
                        label = stringResource(R.string.active_call_speaker),
                        contentDescription = stringResource(R.string.cd_speaker_call),
                        icon = if (isSpeakerOn) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeDown,
                        isSelected = isSpeakerOn,
                        onClick = onToggleSpeaker,
                        testTag = "speaker_call_button"
                    )
                }

                OutlinedButton(
                    onClick = onReturnToStart,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SubtleBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MistGray
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("active_call_return_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = stringResource(R.string.active_call_return_start),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun EndCallRoundButton(
    label: String,
    contentDescription: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            modifier = Modifier
                .size(66.dp)
                .clip(CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(bounded = true, color = MoonlightSilver),
                    role = Role.Button,
                    onClick = onClick
                )
                .testTag("end_call_button"),
            shape = CircleShape,
            color = CallDeclineCrimson,
            shadowElevation = 8.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.CallEnd,
                    contentDescription = contentDescription,
                    tint = MoonlightSilver,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MoonlightSilver
        )
    }
}

@Composable
private fun AmbientVoiceWaveform(
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "voice_wave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    Canvas(modifier = modifier) {
        val barCount = 19
        val barWidth = 3.5.dp.toPx()
        val totalBarArea = barCount * barWidth
        val spacing = ((size.width - totalBarArea) / (barCount - 1)).coerceAtLeast(2.dp.toPx())
        val centerY = size.height / 2f

        for (i in 0 until barCount) {
            val normalizedDistance = kotlin.math.abs(i - barCount / 2) / (barCount / 2f)
            val envelope = 1f - normalizedDistance * 0.65f
            val amplitude = if (isActive) {
                (0.25f + 0.55f * kotlin.math.abs(sin(phase + i * 0.55f))) * envelope
            } else {
                0.18f * envelope
            }
            val barHeight = (size.height * amplitude).coerceAtLeast(4.dp.toPx())
            val x = i * (barWidth + spacing)
            drawRoundRect(
                color = ColdTeal.copy(alpha = if (isActive) 0.78f else 0.35f),
                topLeft = Offset(x, centerY - barHeight / 2f),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
private fun CallUtilityToggle(
    label: String,
    contentDescription: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(bounded = true, color = AmberLantern),
                    role = Role.Switch,
                    onClick = onClick
                )
                .testTag(testTag),
            shape = CircleShape,
            color = if (isSelected) AmberLantern.copy(alpha = 0.22f) else NoirSurfaceVariant.copy(alpha = 0.85f),
            border = BorderStroke(
                1.dp,
                if (isSelected) AmberLantern else SubtleBorder
            )
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = if (isSelected) AmberLantern else MoonlightSilver,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) AmberLantern else MistGray
        )
    }
}

private fun formatCallDuration(seconds: Long): String {
    val mins = seconds / 60L
    val secs = seconds % 60L
    return "%02d:%02d".format(mins, secs)
}
