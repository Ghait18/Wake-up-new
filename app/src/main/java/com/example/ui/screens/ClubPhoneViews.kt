package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AmberLantern
import com.example.ui.theme.CallAnswerGreen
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
fun ClubDiscoveryView(
    playerName: String,
    onInspectPhone: () -> Unit
) {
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
                imageVector = Icons.Rounded.PhoneAndroid,
                contentDescription = null,
                tint = ColdTeal,
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = stringResource(R.string.club_interior_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MoonlightSilver,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.club_discover_phone, playerName),
                style = MaterialTheme.typography.bodyLarge,
                color = MistGray,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("club_discover_phone_text")
            )
            Button(
                onClick = onInspectPhone,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberLantern,
                    contentColor = MidnightObsidian
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("club_inspect_phone_button")
            ) {
                Text(
                    text = stringResource(R.string.club_inspect_phone_button),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun ClubPhoneLockView(
    pinInput: String,
    isError: Boolean,
    onDigitPressed: (Char) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 380.dp)
            .testTag("club_phone_lock_screen"),
        shape = RoundedCornerShape(26.dp),
        color = NoirSlate.copy(alpha = 0.94f),
        border = BorderStroke(1.5.dp, if (isError) CallDeclineCrimson else ColdTeal.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = if (isError) CallDeclineCrimson else ColdTeal,
                modifier = Modifier.size(30.dp)
            )
            Text(
                text = stringResource(R.string.club_phone_locked_title),
                style = MaterialTheme.typography.titleLarge,
                color = MoonlightSilver
            )
            Text(
                text = if (isError) {
                    stringResource(R.string.club_phone_wrong_password)
                } else {
                    stringResource(R.string.club_phone_password_hint)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = if (isError) CallDeclineCrimson else MistGray,
                modifier = Modifier.testTag("club_pin_status_text")
            )

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 0 until 4) {
                        val filled = i < pinInput.length
                        Surface(
                            modifier = Modifier.size(16.dp),
                            shape = CircleShape,
                            color = if (filled) AmberLantern else NoirSurfaceVariant,
                            border = BorderStroke(1.dp, if (filled) AmberLantern else SubtleBorder)
                        ) {}
                    }
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(
                        listOf('1', '2', '3'),
                        listOf('4', '5', '6'),
                        listOf('7', '8', '9')
                    ).forEach { rowDigits ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            rowDigits.forEach { digit ->
                                PinDigitKey(digit = digit, onClick = { onDigitPressed(digit) })
                            }
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onClear)
                                .testTag("pin_clear_button"),
                            shape = CircleShape,
                            color = NoirSurfaceVariant
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "C",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MistGray
                                )
                            }
                        }
                        PinDigitKey(digit = '0', onClick = { onDigitPressed('0') })
                        Surface(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onBackspace)
                                .testTag("pin_backspace_button"),
                            shape = CircleShape,
                            color = NoirSurfaceVariant
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                    contentDescription = null,
                                    tint = MistGray,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PinDigitKey(
    digit: Char,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        modifier = Modifier
            .size(60.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = AmberLantern),
                role = Role.Button,
                onClick = onClick
            )
            .testTag("pin_key_$digit"),
        shape = CircleShape,
        color = NoirSurfaceVariant,
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = digit.toString(),
                style = MaterialTheme.typography.titleLarge,
                color = MoonlightSilver
            )
        }
    }
}

@Composable
fun ClubPhoneMessagesView(
    hasTakenPhone: Boolean,
    onTakePhone: () -> Unit,
    onProceedToLighthouse: () -> Unit
) {
    // Cinematic phone close-up pacing: zoom in -> Wael msg -> Ghaith reply -> silent shock pulse -> "وين نروح الآن؟" -> choices
    val phoneScale = remember { Animatable(0.95f) }
    val waelAlpha = remember { Animatable(0f) }
    val ghaithAlpha = remember { Animatable(0f) }
    val reactionGlowAlpha = remember { Animatable(0f) }
    val whereNowAlpha = remember { Animatable(0f) }
    val actionsAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            phoneScale.animateTo(1.01f, tween(1400, easing = FastOutSlowInEasing))
        }
        delay(300L)
        waelAlpha.animateTo(1f, tween(550))
        // Allow player time to read Wael's message before Ghaith's reply highlights
        delay(950L)
        ghaithAlpha.animateTo(1f, tween(550))
        // Subtle silent visual reaction from Bouchra (border tension glow pulse, no dialogue)
        delay(550L)
        reactionGlowAlpha.animateTo(0.85f, tween(450))
        reactionGlowAlpha.animateTo(0.28f, tween(650))
        // Short dramatic pause before "وين نروح الآن؟" and choices appear
        delay(450L)
        whereNowAlpha.animateTo(1f, tween(500))
        delay(320L)
        actionsAlpha.animateTo(1f, tween(550, easing = FastOutSlowInEasing))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Cinematic close-up of Ghaith's unlocked smartphone screen
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = phoneScale.value
                    scaleY = phoneScale.value
                }
                .testTag("club_messages_card"),
            shape = RoundedCornerShape(30.dp),
            color = Color(0xFF060A11),
            border = BorderStroke(
                width = 2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        ColdTeal.copy(alpha = 0.55f),
                        CallDeclineCrimson.copy(alpha = 0.25f + reactionGlowAlpha.value * 0.55f),
                        AmberLantern.copy(alpha = 0.35f)
                    )
                )
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                PureBlack.copy(alpha = 0.92f),
                                NoirSlate.copy(alpha = 0.94f),
                                Color(0xFF0A111C)
                            )
                        )
                    )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Phone speaker notch & subtle status bar
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(56.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(SubtleBorder)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LockOpen,
                                    contentDescription = null,
                                    tint = CallAnswerGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.club_phone_messages_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ColdTeal
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.SignalCellularAlt,
                                contentDescription = null,
                                tint = MistGray.copy(alpha = 0.7f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Wael's message
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = NoirSurfaceVariant,
                        border = BorderStroke(1.dp, SubtleBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { alpha = waelAlpha.value }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = stringResource(R.string.club_msg_sender_wael),
                                style = MaterialTheme.typography.labelLarge,
                                color = AmberLantern
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.club_msg_wael_text),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MoonlightSilver
                            )
                        }
                    }

                    // Ghaith's reply
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ColdTeal.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, ColdTeal.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { alpha = ghaithAlpha.value }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = stringResource(R.string.club_msg_sender_ghaith),
                                style = MaterialTheme.typography.labelLarge,
                                color = ColdTeal
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.club_msg_ghaith_text),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MoonlightSilver
                            )
                        }
                    }
                }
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
                .testTag("club_where_now_text")
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = actionsAlpha.value
                    translationY = (1f - actionsAlpha.value) * 14f
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!hasTakenPhone) {
                OutlinedButton(
                    onClick = onTakePhone,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, AmberLantern),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberLantern),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("take_ghaith_phone_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhoneAndroid,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = stringResource(R.string.club_take_phone_button),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            } else {
                Surface(
                    modifier = Modifier.testTag("ghaith_phone_taken_badge"),
                    shape = RoundedCornerShape(50),
                    color = CallAnswerGreen.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, CallAnswerGreen.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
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
                            text = stringResource(R.string.club_phone_taken_badge),
                            style = MaterialTheme.typography.labelMedium,
                            color = CallAnswerGreen
                        )
                    }
                }
            }

            Button(
                onClick = onProceedToLighthouse,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberLantern,
                    contentColor = MidnightObsidian
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("club_proceed_to_lighthouse_button")
            ) {
                Text(
                    text = stringResource(R.string.club_proceed_lighthouse_button),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
