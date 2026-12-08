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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import com.example.story.CollectedClue
import com.example.story.CollectedItem
import com.example.story.DestinationChoice
import com.example.ui.theme.AmberLantern
import com.example.ui.theme.CallAnswerGreen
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

@Composable
fun PreservedInventoryBanner(
    collectedClues: Set<CollectedClue>,
    collectedItems: Set<CollectedItem>,
    modifier: Modifier = Modifier
) {
    if (collectedClues.isEmpty() && collectedItems.isEmpty()) return

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .testTag("preserved_inventory_banner"),
        shape = RoundedCornerShape(16.dp),
        color = NoirSlate.copy(alpha = 0.84f),
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (collectedClues.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BookmarkAdded,
                        contentDescription = null,
                        tint = AmberLantern,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "${stringResource(R.string.clues_collected_title)}: ${
                            collectedClues.joinToString(" • ") { it.arabicLabel }
                        }",
                        style = MaterialTheme.typography.labelMedium,
                        color = AmberLantern
                    )
                }
            }
            if (collectedItems.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = ColdTeal,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "${stringResource(R.string.collected_items_title)}: ${
                            collectedItems.joinToString(" • ") { it.arabicName }
                        }",
                        style = MaterialTheme.typography.labelMedium,
                        color = ColdTeal
                    )
                }
            }
        }
    }
}

@Composable
fun UniversityBusTravellingView(
    playerName: String,
    onBusBreakDown: () -> Unit
) {
    val lineText = stringResource(R.string.university_bus_travelling, playerName)
    val textAlpha = remember { Animatable(0f) }
    val btnAlpha = remember { Animatable(0f) }

    LaunchedEffect(lineText) {
        textAlpha.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        delay(300L)
        btnAlpha.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp),
        shape = RoundedCornerShape(22.dp),
        color = NoirSlate.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.DirectionsBus,
                contentDescription = null,
                tint = AmberLantern,
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = lineText,
                style = MaterialTheme.typography.headlineMedium,
                color = MoonlightSilver,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .graphicsLayer { alpha = textAlpha.value }
                    .testTag("university_bus_travelling_text")
            )
            Button(
                onClick = onBusBreakDown,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberLantern,
                    contentColor = MidnightObsidian
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .graphicsLayer { alpha = btnAlpha.value }
                    .testTag("university_bus_continue_button")
            ) {
                Text(
                    text = stringResource(R.string.continue_story_button),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun UniversityBusBrokenView(
    playerName: String,
    onChooseDestination: (DestinationChoice) -> Unit
) {
    val questionLine = stringResource(R.string.university_bus_question)

    val shotZoom = remember { Animatable(1.0f) }
    val shotPan = remember { Animatable(-8f) }
    val dialogueAlpha = remember { Animatable(0f) }
    val whereNowAlpha = remember { Animatable(0f) }
    val choicesAlpha = remember { Animatable(0f) }

    val pulseTransition = rememberInfiniteTransition(label = "bus_hazard_lights")
    val hazardPulse by pulseTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hazard_alpha"
    )

    LaunchedEffect(questionLine) {
        launch {
            shotZoom.animateTo(
                targetValue = 1.10f,
                animationSpec = tween(durationMillis = 7500, easing = LinearEasing)
            )
        }
        launch {
            shotPan.animateTo(
                targetValue = 10f,
                animationSpec = tween(durationMillis = 7500, easing = LinearEasing)
            )
        }

        // Short dramatic pause while viewing the stopped bus on the road
        delay(700L)
        dialogueAlpha.animateTo(1f, tween(600, easing = FastOutSlowInEasing))

        // Pause before "وين نروح الآن؟" and gradual choices reveal
        delay(650L)
        whereNowAlpha.animateTo(1f, tween(550, easing = FastOutSlowInEasing))
        delay(350L)
        choicesAlpha.animateTo(1f, tween(600, easing = FastOutSlowInEasing))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Cinematic shot of the stopped student bus on the dark night road
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .testTag("university_bus_cinematic_shot"),
            shape = RoundedCornerShape(20.dp),
            color = PureBlack,
            border = BorderStroke(1.dp, CallDeclineCrimson.copy(alpha = 0.45f))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_gameover_bg_1796752189310),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = 0.48f
                            scaleX = shotZoom.value
                            scaleY = shotZoom.value
                            translationX = shotPan.value
                        }
                )

                // Dark atmospheric highway + stopped bus silhouette with blinking hazard lights
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = shotZoom.value
                            scaleY = shotZoom.value
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    // Misty night road perspective
                    val roadPath = Path().apply {
                        moveTo(w * 0.0f, h)
                        lineTo(w * 0.34f, h * 0.60f)
                        lineTo(w * 0.66f, h * 0.60f)
                        lineTo(w, h)
                        close()
                    }
                    drawPath(
                        path = roadPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF0A101A), Color(0xFF151D2B))
                        )
                    )
                    // Subtle road center dashes
                    drawLine(
                        color = MistGray.copy(alpha = 0.28f),
                        start = Offset(w * 0.50f, h * 0.63f),
                        end = Offset(w * 0.50f, h * 0.72f),
                        strokeWidth = 3f
                    )
                    drawLine(
                        color = MistGray.copy(alpha = 0.22f),
                        start = Offset(w * 0.50f, h * 0.78f),
                        end = Offset(w * 0.50f, h * 0.90f),
                        strokeWidth = 4f
                    )

                    // Bus silhouette pulled over on the road
                    val busW = w * 0.36f
                    val busH = h * 0.30f
                    val busLeft = w * 0.32f
                    val busTop = h * 0.38f
                    drawRoundRect(
                        color = Color(0xFF060B14),
                        topLeft = Offset(busLeft, busTop),
                        size = Size(busW, busH),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    // Dim cabin windows
                    for (idx in 0..3) {
                        drawRoundRect(
                            color = ColdTeal.copy(alpha = 0.16f),
                            topLeft = Offset(busLeft + 14f + idx * (busW * 0.22f), busTop + 12f),
                            size = Size(busW * 0.16f, busH * 0.36f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }
                    // Pulsing hazard warning lights on the stopped bus
                    val amberGlow = AmberLantern.copy(alpha = 0.75f * hazardPulse)
                    drawCircle(
                        color = amberGlow,
                        radius = 18f,
                        center = Offset(busLeft + 14f, busTop + busH - 10f)
                    )
                    drawCircle(
                        color = amberGlow,
                        radius = 18f,
                        center = Offset(busLeft + busW - 14f, busTop + busH - 10f)
                    )
                    drawCircle(
                        color = CallDeclineCrimson.copy(alpha = 0.85f * hazardPulse),
                        radius = 7f,
                        center = Offset(busLeft + 14f, busTop + busH - 10f)
                    )
                    drawCircle(
                        color = CallDeclineCrimson.copy(alpha = 0.85f * hazardPulse),
                        radius = 7f,
                        center = Offset(busLeft + busW - 14f, busTop + busH - 10f)
                    )
                }

                // Cinematic vignette & status caption
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    PureBlack.copy(alpha = 0.38f),
                                    Color.Transparent,
                                    PureBlack.copy(alpha = 0.82f)
                                )
                            )
                        )
                        .padding(14.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Text(
                        text = stringResource(R.string.university_bus_broken_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MoonlightSilver,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("university_bus_broken_text")
                    )
                }
            }
        }

        // Bouchra's progressive dialogue card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { alpha = dialogueAlpha.value },
            shape = RoundedCornerShape(18.dp),
            color = NoirSlate.copy(alpha = 0.90f),
            border = BorderStroke(1.dp, SubtleBorder)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = playerName,
                    style = MaterialTheme.typography.labelLarge,
                    color = AmberLantern
                )
                Text(
                    text = questionLine,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MoonlightSilver,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("university_bushra_line")
                )
            }
        }

        Text(
            text = stringResource(R.string.destination_where_now),
            style = MaterialTheme.typography.titleLarge,
            color = AmberLantern,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(top = 2.dp)
                .graphicsLayer { alpha = whereNowAlpha.value }
                .testTag("university_where_now_text")
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = choicesAlpha.value
                    translationY = (1f - choicesAlpha.value) * 16f
                },
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DestinationOptionCard(
                label = stringResource(R.string.destination_club),
                onClick = { onChooseDestination(DestinationChoice.EL_MANARAH_CLUB) },
                testTag = "uni_choice_club"
            )
            DestinationOptionCard(
                label = stringResource(R.string.destination_lighthouse),
                onClick = { onChooseDestination(DestinationChoice.ARZEW_LIGHTHOUSE) },
                testTag = "uni_choice_lighthouse"
            )
        }
    }
}

@Composable
fun DestinationOptionCard(
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = AmberLantern.copy(alpha = 0.30f)),
                role = Role.Button,
                onClick = onClick
            )
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = NoirSlate.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, AmberLantern.copy(alpha = 0.45f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleLarge,
            color = MoonlightSilver,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
        )
    }
}
