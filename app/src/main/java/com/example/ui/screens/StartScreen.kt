package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AmberLantern
import com.example.ui.theme.CallDeclineCrimson
import com.example.ui.theme.MidnightObsidian
import com.example.ui.theme.MistGray
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.NoirSlate
import com.example.ui.theme.SubtleBorder

@Composable
fun StartScreen(
    playerName: String,
    isNameEmptyError: Boolean,
    onPlayerNameChanged: (String) -> Unit,
    onStartGameClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    var contentVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { contentVisible = true }

    val bgMotion = rememberInfiniteTransition(label = "start_bg_drift")
    val bgScale by bgMotion.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bg_scale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightObsidian)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_start_bg_1796752188075),
            contentDescription = stringResource(R.string.cd_start_background),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = bgScale
                    scaleY = bgScale
                }
        )

        // Cinematic dark gradient scrim for dramatic framing and crisp text legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MidnightObsidian.copy(alpha = 0.72f),
                            MidnightObsidian.copy(alpha = 0.30f),
                            MidnightObsidian.copy(alpha = 0.76f),
                            MidnightObsidian.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        AnimatedVisibility(
            visible = contentVisible,
            enter = fadeIn(animationSpec = tween(900)),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Cinematic Film Title Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.start_subtitle),
                        style = MaterialTheme.typography.labelMedium,
                        color = AmberLantern.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = stringResource(R.string.game_title),
                            style = MaterialTheme.typography.displayLarge,
                            color = MoonlightSilver,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("game_title_text")
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(
                        modifier = Modifier.width(96.dp),
                        thickness = 1.dp,
                        color = AmberLantern.copy(alpha = 0.55f)
                    )
                }

                Spacer(modifier = Modifier.height(48.dp))

                // Bottom Atmospheric Input & Start Card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = NoirSlate.copy(alpha = 0.86f),
                    border = BorderStroke(1.dp, SubtleBorder.copy(alpha = 0.9f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedTextField(
                            value = playerName,
                            onValueChange = onPlayerNameChanged,
                            singleLine = true,
                            isError = isNameEmptyError,
                            label = {
                                Text(
                                    text = stringResource(R.string.player_name_label),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = if (isNameEmptyError) CallDeclineCrimson else AmberLantern
                                )
                            },
                            supportingText = if (isNameEmptyError) {
                                {
                                    Text(
                                        text = stringResource(R.string.player_name_error_empty),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CallDeclineCrimson
                                    )
                                }
                            } else {
                                null
                            },
                            textStyle = MaterialTheme.typography.titleMedium.copy(
                                color = MoonlightSilver
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AmberLantern,
                                unfocusedBorderColor = SubtleBorder,
                                focusedLabelColor = AmberLantern,
                                unfocusedLabelColor = MistGray,
                                cursorColor = AmberLantern,
                                focusedContainerColor = MidnightObsidian.copy(alpha = 0.55f),
                                unfocusedContainerColor = MidnightObsidian.copy(alpha = 0.40f)
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = { onStartGameClicked() }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("player_name_input")
                        )

                        Button(
                            onClick = onStartGameClicked,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberLantern,
                                contentColor = MidnightObsidian
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("start_game_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null
                                )
                                Text(
                                    text = stringResource(R.string.start_game_button),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
