package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.story.DialogueSessionState
import com.example.story.StoryChoice
import com.example.ui.components.CinematicDialogueHost
import com.example.ui.theme.AmberLantern
import com.example.ui.theme.MidnightObsidian
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.NoirSlate
import com.example.ui.theme.SubtleBorder

@Composable
fun PostCallThoughtScreen(
    playerName: String,
    dialogueSession: DialogueSessionState,
    onContinueToContacts: () -> Unit,
    onAdvanceDialogue: () -> Unit,
    onDialogueLineRevealCompleted: () -> Unit,
    onSelectDialogueChoice: (StoryChoice) -> Unit,
    onReturnToStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onReturnToStart)

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightObsidian)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_start_bg_1796752188075),
            contentDescription = stringResource(R.string.cd_start_background),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MidnightObsidian.copy(alpha = 0.86f),
                            MidnightObsidian.copy(alpha = 0.62f),
                            MidnightObsidian.copy(alpha = 0.94f)
                        )
                    )
                )
        )

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(900)),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 500.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = NoirSlate.copy(alpha = 0.86f),
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.post_call_thinking_template, playerName),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MoonlightSilver,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("post_call_thought_text")
                        )
                        HorizontalDivider(
                            modifier = Modifier.width(72.dp),
                            thickness = 1.dp,
                            color = AmberLantern.copy(alpha = 0.55f)
                        )
                        if (!dialogueSession.isAwaitingFutureContent) {
                            CinematicDialogueHost(
                                session = dialogueSession,
                                playerName = playerName,
                                onRevealCompleted = onDialogueLineRevealCompleted,
                                onAdvance = onAdvanceDialogue,
                                onSelectChoice = onSelectDialogueChoice
                            )
                        }
                    }
                }

                Button(
                    onClick = onContinueToContacts,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberLantern,
                        contentColor = MidnightObsidian
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp)
                        .height(54.dp)
                        .testTag("continue_to_contacts_button")
                ) {
                    Text(
                        text = stringResource(R.string.continue_story_button),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null
                    )
                }
            }
        }
    }
}
