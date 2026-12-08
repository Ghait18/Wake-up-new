package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.BeachAmbiencePlayer
import com.example.story.CollectedItem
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
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class BeachBoatSubStage {
    BEACH_ARRIVAL,
    ABANDONED_BOAT,
    ITEM_CLOSEUP
}

@Composable
fun LighthouseBeachBoatView(
    playerName: String,
    collectedItems: Set<CollectedItem>,
    onCollectItem: (CollectedItem) -> Unit,
    onProceedToEntrance: () -> Unit
) {
    var subStage by remember { mutableStateOf(BeachBoatSubStage.BEACH_ARRIVAL) }
    var inspectedItem by remember { mutableStateOf<CollectedItem?>(null) }

    val beachAmbience = remember { BeachAmbiencePlayer() }
    DisposableEffect(Unit) {
        beachAmbience.start()
        onDispose {
            beachAmbience.stopAndRelease()
        }
    }

    BackHandler(enabled = subStage != BeachBoatSubStage.BEACH_ARRIVAL) {
        when (subStage) {
            BeachBoatSubStage.ITEM_CLOSEUP -> {
                inspectedItem = null
                subStage = BeachBoatSubStage.ABANDONED_BOAT
            }
            BeachBoatSubStage.ABANDONED_BOAT -> {
                subStage = BeachBoatSubStage.BEACH_ARRIVAL
            }
            BeachBoatSubStage.BEACH_ARRIVAL -> Unit
        }
    }

    AnimatedContent(
        targetState = subStage,
        transitionSpec = {
            fadeIn(animationSpec = tween(650)) togetherWith
                fadeOut(animationSpec = tween(450))
        },
        label = "beach_boat_substage_transition"
    ) { stage ->
        when (stage) {
            BeachBoatSubStage.BEACH_ARRIVAL -> {
                BeachArrivalStageView(
                    playerName = playerName,
                    onApproachBoat = { subStage = BeachBoatSubStage.ABANDONED_BOAT }
                )
            }

            BeachBoatSubStage.ABANDONED_BOAT -> {
                AbandonedBoatStageView(
                    playerName = playerName,
                    collectedItems = collectedItems,
                    onInspectObject = { item ->
                        inspectedItem = item
                        subStage = BeachBoatSubStage.ITEM_CLOSEUP
                    },
                    onProceedToEntrance = onProceedToEntrance
                )
            }

            BeachBoatSubStage.ITEM_CLOSEUP -> {
                val activeItem = inspectedItem ?: CollectedItem.FLASHLIGHT
                BoatItemCloseUpView(
                    item = activeItem,
                    playerName = playerName,
                    isCollected = activeItem in collectedItems,
                    onCollect = { onCollectItem(activeItem) },
                    onBackToBoat = {
                        inspectedItem = null
                        subStage = BeachBoatSubStage.ABANDONED_BOAT
                    }
                )
            }
        }
    }
}

@Composable
private fun AbandonedBoatStageView(
    playerName: String,
    collectedItems: Set<CollectedItem>,
    onInspectObject: (CollectedItem) -> Unit,
    onProceedToEntrance: () -> Unit
) {
    val foundText = stringResource(R.string.lighthouse_boat_found, playerName)
    val collectedBoatCount = remember(collectedItems) {
        CollectedItem.boatItems.count { it in collectedItems }
    }
    val allBoatItemsCollected = collectedBoatCount == CollectedItem.boatItems.size

    val boatReveal = remember { Animatable(0f) }
    val narrativeAlpha = remember { Animatable(0f) }
    val itemsAlpha = remember { Animatable(0f) }

    val pulseClock = rememberInfiniteTransition(label = "boat_object_glint")
    val glowPulse by pulseClock.animateFloat(
        initialValue = 0.50f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hotspot_glow"
    )
    val waveDrift by pulseClock.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "boat_surf_drift"
    )
    val slowCameraScale by pulseClock.animateFloat(
        initialValue = 1.11f,
        targetValue = 1.16f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "boat_camera_zoom"
    )

    LaunchedEffect(foundText) {
        boatReveal.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        delay(220L)
        narrativeAlpha.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        delay(220L)
        itemsAlpha.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .testTag("abandoned_boat_view"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(256.dp)
                .graphicsLayer { alpha = boatReveal.value }
                .testTag("abandoned_boat_focus_frame"),
            shape = RoundedCornerShape(22.dp),
            color = PureBlack,
            border = BorderStroke(1.dp, AmberLantern.copy(alpha = 0.45f))
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val boxWidthPx = constraints.maxWidth.toFloat()
                val boxHeightPx = constraints.maxHeight.toFloat()

                Image(
                    painter = painterResource(id = R.drawable.img_abandoned_boat_1796759805867),
                    contentDescription = stringResource(R.string.cd_abandoned_boat),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = slowCameraScale
                            scaleY = slowCameraScale
                        }
                )

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val surfPath = Path()
                    val yBase = h * 0.48f
                    surfPath.moveTo(w * 0.62f, yBase)
                    for (i in 0..10) {
                        val px = w * (0.62f + i * 0.038f)
                        val py = yBase + sin(waveDrift + i * 0.7f) * 3.5f
                        surfPath.lineTo(px, py)
                    }
                    drawPath(
                        path = surfPath,
                        color = MoonlightSilver.copy(alpha = 0.24f),
                        style = Stroke(width = 2.0f, cap = StrokeCap.Round)
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    PureBlack.copy(alpha = 0.22f),
                                    Color.Transparent,
                                    PureBlack.copy(alpha = 0.68f)
                                )
                            )
                        )
                )

                BoatObjectHotspot(
                    item = CollectedItem.FLASHLIGHT,
                    isCollected = CollectedItem.FLASHLIGHT in collectedItems,
                    glowPulse = glowPulse,
                    centerX = boxWidthPx * 0.31f,
                    centerY = boxHeightPx * 0.61f,
                    tag = "boat_hotspot_flashlight",
                    onClick = { onInspectObject(CollectedItem.FLASHLIGHT) }
                )

                BoatObjectHotspot(
                    item = CollectedItem.COAT,
                    isCollected = CollectedItem.COAT in collectedItems,
                    glowPulse = glowPulse,
                    centerX = boxWidthPx * 0.50f,
                    centerY = boxHeightPx * 0.55f,
                    tag = "boat_hotspot_coat",
                    onClick = { onInspectObject(CollectedItem.COAT) }
                )

                BoatObjectHotspot(
                    item = CollectedItem.RING,
                    isCollected = CollectedItem.RING in collectedItems,
                    glowPulse = glowPulse,
                    centerX = boxWidthPx * 0.67f,
                    centerY = boxHeightPx * 0.59f,
                    tag = "boat_hotspot_ring",
                    onClick = { onInspectObject(CollectedItem.RING) }
                )

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 10.dp),
                    shape = RoundedCornerShape(50),
                    color = MidnightObsidian.copy(alpha = 0.76f),
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Text(
                        text = stringResource(R.string.boat_tap_object_hint),
                        style = MaterialTheme.typography.labelMedium,
                        color = MoonlightSilver,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { alpha = narrativeAlpha.value },
            shape = RoundedCornerShape(20.dp),
            color = NoirSlate.copy(alpha = 0.90f),
            border = BorderStroke(1.dp, SubtleBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = foundText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MoonlightSilver,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("lighthouse_boat_found_text")
                )
                Text(
                    text = stringResource(R.string.boat_ghaith_missing_line),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MistGray,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.lighthouse_no_sign_of_wael),
                    style = MaterialTheme.typography.labelLarge,
                    color = CallDeclineCrimson,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("no_sign_of_wael_text")
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { alpha = itemsAlpha.value },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.lighthouse_boat_items_header),
                    style = MaterialTheme.typography.titleMedium,
                    color = AmberLantern
                )
                Text(
                    text = stringResource(R.string.boat_objects_progress, collectedBoatCount),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (allBoatItemsCollected) CallAnswerGreen else MistGray,
                    modifier = Modifier.testTag("boat_progress_text")
                )
            }

            CollectedItem.boatItems.forEach { item ->
                val isCollected = item in collectedItems
                val tag = when (item) {
                    CollectedItem.FLASHLIGHT -> "collect_item_flashlight"
                    CollectedItem.COAT -> "collect_item_coat"
                    CollectedItem.RING -> "collect_item_ring"
                    CollectedItem.GHAITH_PHONE -> "collect_item_phone"
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 58.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onInspectObject(item) }
                        .testTag(tag),
                    shape = RoundedCornerShape(16.dp),
                    color = NoirSlate.copy(alpha = 0.88f),
                    border = BorderStroke(
                        1.dp,
                        if (isCollected) CallAnswerGreen.copy(alpha = 0.65f) else AmberLantern.copy(alpha = 0.35f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MidnightObsidian.copy(alpha = 0.85f))
                                    .padding(4.dp)
                            ) {
                                BoatObjectCanvasArtwork(
                                    item = item,
                                    glowPulse = glowPulse,
                                    isCloseUp = false
                                )
                            }
                            Column {
                                Text(
                                    text = item.arabicName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MoonlightSilver
                                )
                                Text(
                                    text = item.descriptionArabic,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MistGray
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isCollected) Icons.Rounded.CheckCircle else Icons.Rounded.Search,
                                contentDescription = null,
                                tint = if (isCollected) CallAnswerGreen else AmberLantern,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isCollected) {
                                    stringResource(R.string.item_collected_badge)
                                } else {
                                    stringResource(R.string.item_collect_action)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isCollected) CallAnswerGreen else AmberLantern
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = allBoatItemsCollected,
                enter = fadeIn(tween(550))
            ) {
                Text(
                    text = stringResource(R.string.boat_all_collected_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ColdTeal,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .testTag("boat_continuity_note")
                )
            }

            Button(
                onClick = onProceedToEntrance,
                enabled = allBoatItemsCollected,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberLantern,
                    contentColor = MidnightObsidian,
                    disabledContainerColor = NoirSlate.copy(alpha = 0.65f),
                    disabledContentColor = MistGray.copy(alpha = 0.55f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("beach_to_lighthouse_entrance_button")
            ) {
                Text(
                    text = stringResource(R.string.beach_proceed_entrance_button),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun BoatObjectHotspot(
    item: CollectedItem,
    isCollected: Boolean,
    glowPulse: Float,
    centerX: Float,
    centerY: Float,
    tag: String,
    onClick: () -> Unit
) {
    val boxSize = 58.dp
    val halfPx = with(LocalDensity.current) { (boxSize / 2).toPx() }
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    x = (centerX - halfPx).roundToInt(),
                    y = (centerY - halfPx).roundToInt()
                )
            }
            .size(boxSize)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = AmberLantern.copy(alpha = 0.45f)),
                role = Role.Button,
                onClick = onClick
            )
            .semantics { contentDescription = item.arabicName }
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.size(48.dp),
            shape = CircleShape,
            color = MidnightObsidian.copy(alpha = if (isCollected) 0.46f else 0.72f),
            border = BorderStroke(
                width = if (isCollected) 1.dp else 1.5.dp,
                color = if (isCollected) {
                    CallAnswerGreen.copy(alpha = 0.65f)
                } else {
                    AmberLantern.copy(alpha = 0.45f + 0.45f * glowPulse)
                }
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(7.dp),
                contentAlignment = Alignment.Center
            ) {
                BoatObjectCanvasArtwork(
                    item = item,
                    glowPulse = if (isCollected) 0.35f else glowPulse,
                    isCloseUp = false
                )
            }
        }

        if (isCollected) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = CallAnswerGreen,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(18.dp)
                    .background(MidnightObsidian, CircleShape)
            )
        }
    }
}
