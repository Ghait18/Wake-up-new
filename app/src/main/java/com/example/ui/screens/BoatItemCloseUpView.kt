package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.story.CollectedItem
import com.example.ui.theme.AmberLantern
import com.example.ui.theme.CallAnswerGreen
import com.example.ui.theme.MidnightObsidian
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.NoirSlate
import com.example.ui.theme.PureBlack
import com.example.ui.theme.SubtleBorder

@Composable
internal fun BoatItemCloseUpView(
    item: CollectedItem,
    playerName: String,
    isCollected: Boolean,
    onCollect: () -> Unit,
    onBackToBoat: () -> Unit
) {
    val zoomAnim = remember(item) { Animatable(0.92f) }
    val collectSpring = remember(item) { Animatable(1.0f) }

    val pulseClock = rememberInfiniteTransition(label = "closeup_item_pulse")
    val glowPulse by pulseClock.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "closeup_glow"
    )

    LaunchedEffect(item) {
        zoomAnim.animateTo(1.04f, tween(900, easing = FastOutSlowInEasing))
    }

    LaunchedEffect(isCollected) {
        if (isCollected) {
            collectSpring.animateTo(
                targetValue = 1.14f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
            )
            collectSpring.animateTo(
                targetValue = 1.0f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy)
            )
        }
    }

    val titleText = when (item) {
        CollectedItem.FLASHLIGHT -> stringResource(R.string.closeup_title_flashlight)
        CollectedItem.COAT -> stringResource(R.string.closeup_title_coat)
        CollectedItem.RING -> stringResource(R.string.closeup_title_ring)
        CollectedItem.GHAITH_PHONE -> item.arabicName
    }

    val descText = when (item) {
        CollectedItem.FLASHLIGHT -> stringResource(R.string.closeup_desc_flashlight)
        CollectedItem.COAT -> stringResource(R.string.closeup_desc_coat)
        CollectedItem.RING -> stringResource(R.string.closeup_desc_ring, playerName)
        CollectedItem.GHAITH_PHONE -> item.descriptionArabic
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .testTag("boat_item_closeup_view"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(228.dp)
                .testTag("closeup_artwork_frame"),
            shape = RoundedCornerShape(24.dp),
            color = PureBlack,
            border = BorderStroke(
                1.5.dp,
                if (isCollected) CallAnswerGreen.copy(alpha = 0.65f) else AmberLantern.copy(alpha = 0.55f)
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                NoirSlate.copy(alpha = 0.92f),
                                MidnightObsidian,
                                PureBlack
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .graphicsLayer {
                            val totalScale = zoomAnim.value * collectSpring.value
                            scaleX = totalScale
                            scaleY = totalScale
                        }
                ) {
                    BoatObjectCanvasArtwork(
                        item = item,
                        glowPulse = glowPulse,
                        isCloseUp = true
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = NoirSlate.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, SubtleBorder)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.headlineMedium,
                    color = AmberLantern,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("closeup_item_title")
                )
                HorizontalDivider(color = SubtleBorder)
                Text(
                    text = descText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MoonlightSilver,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("closeup_item_description")
                )

                if (isCollected) {
                    Surface(
                        modifier = Modifier.testTag("closeup_collected_confirm"),
                        shape = RoundedCornerShape(50),
                        color = MidnightObsidian.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, CallAnswerGreen.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = CallAnswerGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.closeup_collected_confirm),
                                style = MaterialTheme.typography.labelLarge,
                                color = CallAnswerGreen
                            )
                        }
                    }
                } else {
                    Button(
                        onClick = onCollect,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberLantern,
                            contentColor = MidnightObsidian
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("closeup_collect_button")
                    ) {
                        Text(
                            text = stringResource(R.string.closeup_collect_button),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onBackToBoat,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, SubtleBorder),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MoonlightSilver),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("closeup_back_to_boat_button")
        ) {
            Text(
                text = stringResource(R.string.closeup_back_to_boat),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
