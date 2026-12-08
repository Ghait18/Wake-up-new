package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.WoodFootstepsPlayer
import com.example.story.CollectedClue
import com.example.story.CollectedItem
import com.example.story.OldManEncounterStep
import com.example.ui.theme.AmberLantern
import com.example.ui.theme.CallDeclineCrimson
import com.example.ui.theme.ColdTeal
import com.example.ui.theme.MidnightObsidian
import com.example.ui.theme.MistGray
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.NoirSlate
import com.example.ui.theme.NoirSurfaceVariant
import com.example.ui.theme.PureBlack
import com.example.ui.theme.SubtleBorder
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LighthouseOldManEncounterView(
    playerName: String,
    oldManStep: OldManEncounterStep,
    collectedClues: Set<CollectedClue>,
    collectedItems: Set<CollectedItem>,
    onAskGhaith: () -> Unit,
    onAskWael: () -> Unit,
    onAskHowKnowName: () -> Unit,
    onReturnToQuestion: () -> Unit,
    onConfirmGhaithYes: () -> Unit,
    onConfirmGhaithNo: () -> Unit,
    onContinueToFollow: () -> Unit,
    onFollowIntoDarkness: () -> Unit
) {
    val startleShake = remember { Animatable(0f) }
    val shotZoom = remember { Animatable(1.0f) }

    LaunchedEffect(oldManStep == OldManEncounterStep.INITIAL_QUESTION) {
        if (oldManStep == OldManEncounterStep.INITIAL_QUESTION) {
            // Sudden startle jolt as the old man emerges from the lighthouse shadows
            launch {
                startleShake.animateTo(12f, tween(70))
                startleShake.animateTo(-10f, tween(80))
                startleShake.animateTo(6f, tween(80))
                startleShake.animateTo(0f, tween(110))
            }
        }
        shotZoom.animateTo(1.08f, tween(7000, easing = LinearEasing))
    }

    val lanternFlicker = rememberInfiniteTransition(label = "old_man_lantern")
    val flickerAlpha by lanternFlicker.animateFloat(
        initialValue = 0.20f,
        targetValue = 0.42f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "lantern_flicker"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .testTag("lighthouse_inside_view"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Dramatic illustrated frame of the lighthouse interior & mysterious old man silhouette
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(166.dp)
                .graphicsLayer { translationX = startleShake.value },
            shape = RoundedCornerShape(20.dp),
            color = PureBlack,
            border = BorderStroke(1.dp, AmberLantern.copy(alpha = 0.40f))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_gameover_bg_1796752189310),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = 0.56f
                            scaleX = shotZoom.value
                            scaleY = shotZoom.value
                        }
                )

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    // Sinister warm lantern glow behind the old man
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                AmberLantern.copy(alpha = flickerAlpha),
                                CallDeclineCrimson.copy(alpha = flickerAlpha * 0.35f),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.50f, h * 0.48f),
                            radius = h * 0.72f
                        ),
                        radius = h * 0.72f,
                        center = Offset(w * 0.50f, h * 0.48f)
                    )
                    // Old man silhouette in long coat
                    val headRadius = h * 0.11f
                    drawCircle(
                        color = Color(0xFF04070E),
                        radius = headRadius,
                        center = Offset(w * 0.50f, h * 0.34f)
                    )
                    val cloakPath = Path().apply {
                        moveTo(w * 0.50f, h * 0.44f)
                        lineTo(w * 0.37f, h * 0.56f)
                        lineTo(w * 0.33f, h)
                        lineTo(w * 0.67f, h)
                        lineTo(w * 0.63f, h * 0.56f)
                        close()
                    }
                    drawPath(path = cloakPath, color = Color(0xFF04070E))
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    PureBlack.copy(alpha = 0.25f),
                                    Color.Transparent,
                                    PureBlack.copy(alpha = 0.84f)
                                )
                            )
                        )
                        .padding(14.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Text(
                        text = stringResource(R.string.lighthouse_inside_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MoonlightSilver,
                        modifier = Modifier.testTag("lighthouse_inside_title")
                    )
                }
            }
        }

        when (oldManStep) {
            OldManEncounterStep.INITIAL_QUESTION -> {
                InitialOldManQuestionBlock(
                    onAskGhaith = onAskGhaith,
                    onAskWael = onAskWael,
                    onAskHowKnowName = onAskHowKnowName
                )
            }

            OldManEncounterStep.WAEL_RESPONSE -> {
                SingleResponseContinueBlock(
                    speaker = stringResource(R.string.old_man_speaker),
                    lineText = stringResource(R.string.old_man_wael_reply),
                    lineTag = "old_man_wael_reply_text",
                    buttonTag = "old_man_back_to_question_button",
                    onContinue = onReturnToQuestion
                )
            }

            OldManEncounterStep.WHO_ARE_YOU_RESPONSE -> {
                SingleResponseContinueBlock(
                    speaker = stringResource(R.string.old_man_speaker),
                    lineText = stringResource(R.string.old_man_who_reply),
                    lineTag = "old_man_who_reply_text",
                    buttonTag = "old_man_back_to_question_button",
                    onContinue = onReturnToQuestion
                )
            }

            OldManEncounterStep.GHAITH_LAUGH_AND_ASK -> {
                GhaithLaughAndConfirmBlock(
                    playerName = playerName,
                    onConfirmYes = onConfirmGhaithYes,
                    onConfirmNo = onConfirmGhaithNo
                )
            }

            OldManEncounterStep.GHAITH_NO_CONSEQUENCE -> {
                TwoBeatExchangeBlock(
                    firstSpeaker = stringResource(R.string.old_man_speaker),
                    firstText = stringResource(R.string.old_man_your_loss),
                    firstTag = "old_man_your_loss_text",
                    secondSpeaker = playerName,
                    secondText = stringResource(R.string.bushra_fine_take_me),
                    secondTag = "bushra_fine_take_me_text",
                    buttonTag = "old_man_converge_button",
                    onContinue = onContinueToFollow
                )
            }

            OldManEncounterStep.GHAITH_YES_WARNING -> {
                TwoBeatExchangeBlock(
                    firstSpeaker = stringResource(R.string.old_man_speaker),
                    firstText = stringResource(R.string.old_man_wont_bear_it),
                    firstTag = "old_man_wont_bear_text",
                    secondSpeaker = playerName,
                    secondText = stringResource(R.string.bushra_will_bear_it),
                    secondTag = "bushra_will_bear_text",
                    buttonTag = "old_man_converge_button",
                    onContinue = onContinueToFollow
                )
            }

            OldManEncounterStep.GHAITH_FOLLOW_ME,
            OldManEncounterStep.FINAL_WALK_AND_BLACKOUT -> {
                SingleResponseContinueBlock(
                    speaker = stringResource(R.string.old_man_speaker),
                    lineText = stringResource(R.string.old_man_follow_me),
                    lineTag = "old_man_follow_me_text",
                    buttonTag = "old_man_follow_darkness_button",
                    onContinue = onFollowIntoDarkness
                )
            }
        }

        PreservedCluesAndItemsCard(
            collectedClues = collectedClues,
            collectedItems = collectedItems
        )
    }
}

@Composable
private fun InitialOldManQuestionBlock(
    onAskGhaith: () -> Unit,
    onAskWael: () -> Unit,
    onAskHowKnowName: () -> Unit
) {
    val questionText = stringResource(R.string.old_man_initial_question)
    val textAlpha = remember { Animatable(0f) }
    val choicesAlpha = remember { Animatable(0f) }

    LaunchedEffect(questionText) {
        delay(350L)
        textAlpha.animateTo(1f, tween(550, easing = FastOutSlowInEasing))
        delay(320L)
        choicesAlpha.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
    }

    DialogueLineCard(
        speaker = stringResource(R.string.old_man_speaker),
        speakerColor = CallDeclineCrimson,
        text = questionText,
        testTag = "old_man_question_text",
        modifier = Modifier.graphicsLayer { alpha = textAlpha.value }
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = choicesAlpha.value
                translationY = (1f - choicesAlpha.value) * 14f
            },
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        EncounterChoiceButton(
            label = stringResource(R.string.old_man_choice_ghaith),
            testTag = "old_man_choice_ghaith",
            onClick = onAskGhaith
        )
        EncounterChoiceButton(
            label = stringResource(R.string.old_man_choice_wael),
            testTag = "old_man_choice_wael",
            onClick = onAskWael
        )
        EncounterChoiceButton(
            label = stringResource(R.string.old_man_choice_who),
            testTag = "old_man_choice_who",
            onClick = onAskHowKnowName
        )
    }
}

@Composable
private fun GhaithLaughAndConfirmBlock(
    playerName: String,
    onConfirmYes: () -> Unit,
    onConfirmNo: () -> Unit
) {
    val line1 = stringResource(R.string.old_man_ghaith_laugh)
    val line2 = stringResource(R.string.bushra_take_me_to_him)
    val line3 = stringResource(R.string.old_man_are_you_sure)

    val line1Alpha = remember { Animatable(0f) }
    val line2Alpha = remember { Animatable(0f) }
    val line3Alpha = remember { Animatable(0f) }
    val choicesAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        line1Alpha.animateTo(1f, tween(550, easing = FastOutSlowInEasing))
        delay(650L)
        line2Alpha.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
        delay(550L)
        line3Alpha.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
        delay(320L)
        choicesAlpha.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
    }

    DialogueLineCard(
        speaker = stringResource(R.string.old_man_speaker),
        speakerColor = CallDeclineCrimson,
        text = line1,
        testTag = "old_man_ghaith_laugh_text",
        modifier = Modifier.graphicsLayer { alpha = line1Alpha.value }
    )
    DialogueLineCard(
        speaker = playerName,
        speakerColor = AmberLantern,
        text = line2,
        testTag = "bushra_take_me_text",
        modifier = Modifier.graphicsLayer { alpha = line2Alpha.value }
    )
    DialogueLineCard(
        speaker = stringResource(R.string.old_man_speaker),
        speakerColor = CallDeclineCrimson,
        text = line3,
        testTag = "old_man_are_you_sure_text",
        modifier = Modifier.graphicsLayer { alpha = line3Alpha.value }
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = choicesAlpha.value
                translationY = (1f - choicesAlpha.value) * 12f
            },
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(modifier = Modifier.weight(1f)) {
            EncounterChoiceButton(
                label = stringResource(R.string.choice_yes),
                testTag = "old_man_confirm_yes_button",
                onClick = onConfirmYes
            )
        }
        Box(modifier = Modifier.weight(1f)) {
            EncounterChoiceButton(
                label = stringResource(R.string.choice_no),
                testTag = "old_man_confirm_no_button",
                onClick = onConfirmNo
            )
        }
    }
}

@Composable
private fun TwoBeatExchangeBlock(
    firstSpeaker: String,
    firstText: String,
    firstTag: String,
    secondSpeaker: String,
    secondText: String,
    secondTag: String,
    buttonTag: String,
    onContinue: () -> Unit
) {
    val firstAlpha = remember(firstText) { Animatable(0f) }
    val secondAlpha = remember(secondText) { Animatable(0f) }
    val btnAlpha = remember(firstText, secondText) { Animatable(0f) }

    LaunchedEffect(firstText, secondText) {
        firstAlpha.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
        delay(600L)
        secondAlpha.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
        delay(350L)
        btnAlpha.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
    }

    DialogueLineCard(
        speaker = firstSpeaker,
        speakerColor = CallDeclineCrimson,
        text = firstText,
        testTag = firstTag,
        modifier = Modifier.graphicsLayer { alpha = firstAlpha.value }
    )
    DialogueLineCard(
        speaker = secondSpeaker,
        speakerColor = AmberLantern,
        text = secondText,
        testTag = secondTag,
        modifier = Modifier.graphicsLayer { alpha = secondAlpha.value }
    )
    Button(
        onClick = onContinue,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AmberLantern,
            contentColor = MidnightObsidian
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .graphicsLayer { alpha = btnAlpha.value }
            .testTag(buttonTag)
    ) {
        Text(
            text = stringResource(R.string.continue_story_button),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun SingleResponseContinueBlock(
    speaker: String,
    lineText: String,
    lineTag: String,
    buttonTag: String,
    onContinue: () -> Unit
) {
    val lineAlpha = remember(lineText) { Animatable(0f) }
    val btnAlpha = remember(lineText) { Animatable(0f) }

    LaunchedEffect(lineText) {
        lineAlpha.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        delay(450L)
        btnAlpha.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
    }

    DialogueLineCard(
        speaker = speaker,
        speakerColor = CallDeclineCrimson,
        text = lineText,
        testTag = lineTag,
        modifier = Modifier.graphicsLayer { alpha = lineAlpha.value }
    )
    Button(
        onClick = onContinue,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AmberLantern,
            contentColor = MidnightObsidian
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .graphicsLayer { alpha = btnAlpha.value }
            .testTag(buttonTag)
    ) {
        Text(
            text = stringResource(R.string.continue_story_button),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun DialogueLineCard(
    speaker: String,
    speakerColor: Color,
    text: String,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = NoirSlate.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = speaker,
                style = MaterialTheme.typography.labelLarge,
                color = speakerColor
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = MoonlightSilver,
                modifier = Modifier.testTag(testTag)
            )
        }
    }
}

@Composable
private fun EncounterChoiceButton(
    label: String,
    testTag: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = AmberLantern.copy(alpha = 0.30f)),
                role = Role.Button,
                onClick = onClick
            )
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = NoirSurfaceVariant.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, AmberLantern.copy(alpha = 0.45f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = MoonlightSilver,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        )
    }
}

@Composable
fun PreservedCluesAndItemsCard(
    collectedClues: Set<CollectedClue>,
    collectedItems: Set<CollectedItem>
) {
    if (collectedClues.isEmpty() && collectedItems.isEmpty()) return

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lighthouse_inside_inventory_card"),
        shape = RoundedCornerShape(18.dp),
        color = NoirSlate.copy(alpha = 0.84f),
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (collectedClues.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.clues_collected_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = AmberLantern
                )
                collectedClues.forEach { clue ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkAdded,
                            contentDescription = null,
                            tint = AmberLantern,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = clue.arabicLabel,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MoonlightSilver
                        )
                    }
                }
            }

            if (collectedClues.isNotEmpty() && collectedItems.isNotEmpty()) {
                HorizontalDivider(color = SubtleBorder)
            }

            if (collectedItems.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.collected_items_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = ColdTeal
                )
                collectedItems.forEach { item ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = ColdTeal,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = item.arabicName,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MoonlightSilver
                        )
                    }
                }
            }
        }
    }
}

/**
 * Full-screen final cinematic sequence:
 * The old man turns and walks away across wooden floorboards while footsteps sound
 * and the screen gradually darkens until completely black.
 */
@Composable
fun LighthouseFinalWalkBlackoutOverlay(
    onReturnToStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val walkDistance = remember { Animatable(1.0f) }
    val blackoutAlpha = remember { Animatable(0f) }
    val subtleReturnAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            WoodFootstepsPlayer.playWoodenFootsteps(stepCount = 6)
        }
        launch {
            walkDistance.animateTo(
                targetValue = 0.56f,
                animationSpec = tween(durationMillis = 2800, easing = LinearEasing)
            )
        }
        blackoutAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 3300, easing = FastOutSlowInEasing)
        )
        delay(650L)
        subtleReturnAlpha.animateTo(0.68f, tween(900))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightObsidian)
            .testTag("lighthouse_final_black_screen")
    ) {
        // Receding old man silhouette turning and walking into the dark lighthouse corridor
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = walkDistance.value
                    scaleY = walkDistance.value
                }
        ) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AmberLantern.copy(alpha = 0.28f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.50f, h * 0.48f),
                    radius = w * 0.34f
                ),
                radius = w * 0.34f,
                center = Offset(w * 0.50f, h * 0.48f)
            )
            drawCircle(
                color = Color(0xFF04070E),
                radius = w * 0.06f,
                center = Offset(w * 0.50f, h * 0.39f)
            )
            val cloakPath = Path().apply {
                moveTo(w * 0.50f, h * 0.45f)
                lineTo(w * 0.41f, h * 0.52f)
                lineTo(w * 0.39f, h * 0.72f)
                lineTo(w * 0.61f, h * 0.72f)
                lineTo(w * 0.59f, h * 0.52f)
                close()
            }
            drawPath(path = cloakPath, color = Color(0xFF04070E))
        }

        // Complete gradual fade to pure darkness
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PureBlack.copy(alpha = blackoutAlpha.value))
        )

        // Minimal, unobtrusive replay button revealed only after total blackout
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 32.dp, vertical = 28.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            OutlinedButton(
                onClick = onReturnToStart,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, SubtleBorder.copy(alpha = subtleReturnAlpha.value)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MistGray.copy(alpha = subtleReturnAlpha.value)
                ),
                modifier = Modifier
                    .widthIn(max = 300.dp)
                    .fillMaxWidth()
                    .height(48.dp)
                    .graphicsLayer { alpha = subtleReturnAlpha.value }
                    .testTag("lighthouse_inside_return_start_button")
            ) {
                Text(
                    text = stringResource(R.string.active_call_return_start),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
