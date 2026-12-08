package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CallAnswerGreen
import com.example.ui.theme.CallDeclineCrimson
import com.example.ui.theme.ColdTeal
import com.example.ui.theme.MidnightObsidian
import com.example.ui.theme.MistGray
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.NoirSlate
import com.example.ui.theme.SubtleBorder

@Composable
fun IncomingCallScreen(
    onAnswerCall: () -> Unit,
    onDeclineCall: () -> Unit,
    onCancelToStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onCancelToStart)

    val ringPulse = rememberInfiniteTransition(label = "incoming_call_pulse")
    val outerRingScale by ringPulse.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.48f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "outer_ring_scale"
    )
    val outerRingAlpha by ringPulse.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "outer_ring_alpha"
    )
    val answerPulseScale by ringPulse.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "answer_pulse"
    )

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
                            MidnightObsidian.copy(alpha = 0.88f),
                            MidnightObsidian.copy(alpha = 0.62f),
                            MidnightObsidian.copy(alpha = 0.90f),
                            MidnightObsidian.copy(alpha = 0.97f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Incoming Call Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = NoirSlate.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, ColdTeal.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = stringResource(R.string.incoming_call_status),
                        style = MaterialTheme.typography.labelMedium,
                        color = ColdTeal,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = stringResource(R.string.caller_unknown),
                    style = MaterialTheme.typography.displayMedium,
                    color = MoonlightSilver,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("caller_name_text")
                )
            }

            // Center Caller Avatar with Pulsing Ringtone Ripples
            Box(
                modifier = Modifier.size(180.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(124.dp)
                        .graphicsLayer {
                            scaleX = outerRingScale
                            scaleY = outerRingScale
                            alpha = outerRingAlpha
                        }
                        .background(
                            color = ColdTeal.copy(alpha = 0.25f),
                            shape = CircleShape
                        )
                )
                Surface(
                    modifier = Modifier.size(116.dp),
                    shape = CircleShape,
                    color = NoirSlate.copy(alpha = 0.88f),
                    border = BorderStroke(1.5.dp, SubtleBorder)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = stringResource(R.string.cd_caller_avatar),
                            tint = MistGray,
                            modifier = Modifier.size(54.dp)
                        )
                    }
                }
            }

            // Bottom Realistic Call Action Buttons (Answer / Decline)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 360.dp)
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CallRoundActionButton(
                    label = stringResource(R.string.call_action_answer),
                    contentDescription = stringResource(R.string.cd_answer_call),
                    containerColor = CallAnswerGreen,
                    icon = Icons.Rounded.Call,
                    pulseScale = answerPulseScale,
                    onClick = onAnswerCall,
                    testTag = "answer_call_button"
                )

                CallRoundActionButton(
                    label = stringResource(R.string.call_action_decline),
                    contentDescription = stringResource(R.string.cd_decline_call),
                    containerColor = CallDeclineCrimson,
                    icon = Icons.Rounded.CallEnd,
                    pulseScale = 1f,
                    onClick = onDeclineCall,
                    testTag = "decline_call_button"
                )
            }
        }
    }
}

@Composable
private fun CallRoundActionButton(
    label: String,
    contentDescription: String,
    containerColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    pulseScale: Float,
    onClick: () -> Unit,
    testTag: String
) {
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier.size(84.dp),
            contentAlignment = Alignment.Center
        ) {
            if (pulseScale > 1f) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .graphicsLayer {
                            scaleX = pulseScale * 1.12f
                            scaleY = pulseScale * 1.12f
                        }
                        .background(containerColor.copy(alpha = 0.22f), CircleShape)
                )
            }
            Surface(
                modifier = Modifier
                    .size(74.dp)
                    .graphicsLayer {
                        scaleX = pulseScale
                        scaleY = pulseScale
                    }
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = ripple(bounded = true, color = MoonlightSilver),
                        role = Role.Button,
                        onClick = onClick
                    )
                    .testTag(testTag),
                shape = CircleShape,
                color = containerColor,
                shadowElevation = 10.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = contentDescription,
                        tint = MoonlightSilver,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = MoonlightSilver
        )
    }
}
