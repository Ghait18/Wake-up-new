package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AmberLantern
import com.example.ui.theme.MidnightObsidian
import com.example.ui.theme.MistGray
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.NoirSlate
import com.example.ui.theme.PureBlack
import com.example.ui.theme.SubtleBorder
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun BlackScreenIntro(
    playerName: String = "بشرى",
    onSequenceFinished: () -> Unit,
    onCancelToStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onCancelToStart)

    val line1 = stringResource(R.string.intro_narrative_line_1)
    val line2 = stringResource(R.string.intro_narrative_line_2, playerName)
    val line3 = stringResource(R.string.intro_narrative_line_3)
    val narrativeBeats = remember(line1, line2, line3) { listOf(line1, line2, line3) }

    var currentBeatIndex by remember { mutableIntStateOf(0) }
    var showAudioPromptPhase by remember { mutableStateOf(false) }

    val cameraScale = remember { Animatable(1.0f) }
    val cameraPanX = remember { Animatable(0f) }
    val backdropAlpha = remember { Animatable(0.42f) }
    val narrativeAlpha = remember { Animatable(1f) }
    val beatRevealProgress = remember { Animatable(0.15f) }
    val audioTextAlpha = remember { Animatable(0f) }
    val audioTextScale = remember { Animatable(0.97f) }

    // Subtle per-beat slow camera glide without blocking test clock for 12s
    LaunchedEffect(currentBeatIndex) {
        if (!showAudioPromptPhase) {
            launch {
                cameraScale.animateTo(
                    targetValue = 1.0f + (currentBeatIndex + 1) * 0.025f,
                    animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
                )
            }
            launch {
                cameraPanX.animateTo(
                    targetValue = (currentBeatIndex - 1) * 8f,
                    animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    LaunchedEffect(currentBeatIndex, showAudioPromptPhase) {
        if (!showAudioPromptPhase) {
            narrativeAlpha.snapTo(1f)
            beatRevealProgress.snapTo(0.15f)
            beatRevealProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing)
            )
            delay(2100L)
            narrativeAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
            )
            if (currentBeatIndex < narrativeBeats.lastIndex) {
                currentBeatIndex += 1
            } else {
                showAudioPromptPhase = true
            }
        } else {
            launch {
                backdropAlpha.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing)
                )
            }
            launch {
                audioTextScale.animateTo(
                    targetValue = 1.0f,
                    animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing)
                )
            }
            audioTextAlpha.snapTo(0.25f)
            audioTextAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
            )
            delay(2100L)
            audioTextAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
            )
            delay(350L)
            onSequenceFinished()
        }
    }

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PureBlack)
            .testTag("black_screen_root"),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_start_bg_1796752188075),
            contentDescription = stringResource(R.string.cd_start_background),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = backdropAlpha.value
                    scaleX = cameraScale.value
                    scaleY = cameraScale.value
                    translationX = cameraPanX.value
                }
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            PureBlack.copy(alpha = 0.72f),
                            MidnightObsidian.copy(alpha = 0.55f),
                            PureBlack.copy(alpha = 0.92f)
                        )
                    )
                )
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            if (!showAudioPromptPhase) {
                val currentLine = narrativeBeats.getOrNull(currentBeatIndex).orEmpty()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                        .graphicsLayer { alpha = narrativeAlpha.value },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cinematic_intro_card"),
                        shape = RoundedCornerShape(22.dp),
                        color = NoirSlate.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, SubtleBorder.copy(alpha = 0.85f))
                    ) {
                        Text(
                            text = currentLine,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MoonlightSilver,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 28.dp)
                                .drawWithContent {
                                    val revealWidth = size.width * beatRevealProgress.value
                                    clipRect(
                                        left = size.width - revealWidth,
                                        top = 0f,
                                        right = size.width,
                                        bottom = size.height
                                    ) {
                                        this@drawWithContent.drawContent()
                                    }
                                }
                                .testTag("cinematic_intro_text")
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.intro_tap_to_continue),
                        style = MaterialTheme.typography.labelMedium,
                        color = MistGray.copy(alpha = 0.65f),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Text(
                    text = stringResource(R.string.black_screen_audio_hint),
                    style = MaterialTheme.typography.headlineMedium,
                    color = AmberLantern.copy(alpha = 0.95f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .graphicsLayer {
                            alpha = audioTextAlpha.value
                            scaleX = audioTextScale.value
                            scaleY = audioTextScale.value
                        }
                        .testTag("black_screen_message")
                )
            }
        }

        if (!showAudioPromptPhase) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) {
                        if (currentBeatIndex < narrativeBeats.lastIndex) {
                            currentBeatIndex += 1
                        } else {
                            showAudioPromptPhase = true
                        }
                    }
                    .testTag("black_screen_tap_area")
            )
        }
    }
}
