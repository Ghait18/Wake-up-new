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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AmberLantern
import com.example.ui.theme.CallDeclineCrimson
import com.example.ui.theme.ColdTeal
import com.example.ui.theme.MidnightObsidian
import com.example.ui.theme.MistGray
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.NoirSlate
import com.example.ui.theme.PureBlack
import com.example.ui.theme.SubtleBorder
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

@Composable
internal fun BeachArrivalStageView(
    playerName: String,
    onApproachBoat: () -> Unit
) {
    val line1 = stringResource(R.string.beach_arrival_line_1, playerName)
    val line2 = stringResource(R.string.beach_arrival_line_2)
    val line3 = stringResource(R.string.beach_arrival_line_3)

    val revealVeil = remember { Animatable(0.92f) }
    val cameraZoom = remember { Animatable(1.04f) }
    val cameraPanX = remember { Animatable(-14f) }
    val line1Alpha = remember { Animatable(0f) }
    val line2Alpha = remember { Animatable(0f) }
    val line3Alpha = remember { Animatable(0f) }
    val btnAlpha = remember { Animatable(0f) }
    var skipRequested by remember { mutableStateOf(false) }

    val waveClock = rememberInfiniteTransition(label = "beach_waves_and_wind")
    val wavePhase by waveClock.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )
    val lanternPulse by waveClock.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "distant_lighthouse_pulse"
    )

    LaunchedEffect(Unit) {
        launch { revealVeil.animateTo(0f, tween(1150, easing = FastOutSlowInEasing)) }
        launch { cameraZoom.animateTo(1.14f, tween(9500, easing = LinearEasing)) }
        launch { cameraPanX.animateTo(14f, tween(9500, easing = LinearEasing)) }

        delay(420L)
        line1Alpha.animateTo(1f, tween(550, easing = FastOutSlowInEasing))
        delay(680L)
        line2Alpha.animateTo(1f, tween(550, easing = FastOutSlowInEasing))
        delay(680L)
        line3Alpha.animateTo(1f, tween(550, easing = FastOutSlowInEasing))
        delay(420L)
        btnAlpha.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
    }

    LaunchedEffect(skipRequested) {
        if (skipRequested) {
            launch { revealVeil.snapTo(0f) }
            launch { line1Alpha.snapTo(1f) }
            launch { line2Alpha.snapTo(1f) }
            launch { line3Alpha.snapTo(1f) }
            launch { btnAlpha.snapTo(1f) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .testTag("beach_arrival_view"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(236.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { skipRequested = true }
                )
                .testTag("beach_arrival_cinematic_shot"),
            shape = RoundedCornerShape(22.dp),
            color = PureBlack,
            border = BorderStroke(1.dp, ColdTeal.copy(alpha = 0.45f))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_lighthouse_bg_1796755855100),
                    contentDescription = stringResource(R.string.cd_lighthouse_background),
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = cameraZoom.value
                            scaleY = cameraZoom.value
                            translationX = cameraPanX.value
                        }
                )

                // Shimmering ocean waves, wind streaks & distant lighthouse lantern pulse
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                AmberLantern.copy(alpha = 0.34f * lanternPulse),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.72f, h * 0.24f),
                            radius = w * 0.24f
                        ),
                        radius = w * 0.24f,
                        center = Offset(w * 0.72f, h * 0.24f)
                    )

                    for (windIdx in 0..2) {
                        val baseY = h * (0.34f + windIdx * 0.12f)
                        val offsetShift = sin(wavePhase + windIdx * 1.4f) * (w * 0.05f)
                        drawLine(
                            color = MistGray.copy(alpha = 0.14f),
                            start = Offset(w * 0.08f + offsetShift, baseY),
                            end = Offset(w * 0.42f + offsetShift, baseY - 6f),
                            strokeWidth = 2.5f,
                            cap = StrokeCap.Round
                        )
                    }

                    val wavePath = Path()
                    val surfY = h * 0.74f
                    wavePath.moveTo(0f, surfY)
                    for (step in 0..20) {
                        val px = (w * step) / 20f
                        val py = surfY + sin(wavePhase + step * 0.55f) * 5.5f
                        wavePath.lineTo(px, py)
                    }
                    drawPath(
                        path = wavePath,
                        color = ColdTeal.copy(alpha = 0.38f),
                        style = Stroke(width = 2.4f, cap = StrokeCap.Round)
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PureBlack.copy(alpha = revealVeil.value))
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    PureBlack.copy(alpha = 0.20f),
                                    Color.Transparent,
                                    PureBlack.copy(alpha = 0.86f)
                                )
                            )
                        )
                        .padding(14.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Waves,
                            contentDescription = null,
                            tint = ColdTeal,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.lighthouse_beach_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = MoonlightSilver,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = NoirSlate.copy(alpha = 0.90f),
            border = BorderStroke(1.dp, SubtleBorder)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = line1,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MoonlightSilver,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .graphicsLayer { alpha = line1Alpha.value }
                        .testTag("beach_arrival_line_1")
                )
                Text(
                    text = line2,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MistGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .graphicsLayer { alpha = line2Alpha.value }
                        .testTag("beach_arrival_line_2")
                )
                HorizontalDivider(color = SubtleBorder.copy(alpha = line3Alpha.value))
                Text(
                    text = line3,
                    style = MaterialTheme.typography.labelLarge,
                    color = CallDeclineCrimson,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .graphicsLayer { alpha = line3Alpha.value }
                        .testTag("beach_arrival_line_3")
                )
            }
        }

        Button(
            onClick = onApproachBoat,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AmberLantern,
                contentColor = MidnightObsidian
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .graphicsLayer {
                    alpha = btnAlpha.value
                    translationY = (1f - btnAlpha.value) * 14f
                }
                .testTag("beach_approach_boat_button")
        ) {
            Text(
                text = stringResource(R.string.beach_approach_boat_button),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
