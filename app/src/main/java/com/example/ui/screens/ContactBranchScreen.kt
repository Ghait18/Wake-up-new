package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.story.ContactInteractionType
import com.example.story.DialogueSessionState
import com.example.story.StoryChoice
import com.example.story.StoryContact
import com.example.ui.components.CinematicDialogueHost
import com.example.ui.theme.AmberLantern
import com.example.ui.theme.CallAnswerGreen
import com.example.ui.theme.CallDeclineCrimson
import com.example.ui.theme.ColdTeal
import com.example.ui.theme.MidnightObsidian
import com.example.ui.theme.MistGray
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.NoirSlate
import com.example.ui.theme.SubtleBorder

@Composable
fun ContactBranchScreen(
    contact: StoryContact,
    playerName: String,
    hasVoiceRecording: Boolean,
    dialogueSession: DialogueSessionState,
    onAdvanceDialogue: () -> Unit,
    onDialogueLineRevealCompleted: () -> Unit,
    onSelectDialogueChoice: (StoryChoice) -> Unit,
    onReturnToContacts: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onReturnToContacts)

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
                            MidnightObsidian.copy(alpha = 0.90f),
                            MidnightObsidian.copy(alpha = 0.72f),
                            MidnightObsidian.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Contact Identity & Call State Badge
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val borderColor = when (contact.interactionType) {
                    ContactInteractionType.UNANSWERED -> CallDeclineCrimson.copy(alpha = 0.65f)
                    ContactInteractionType.SERVICE_MESSAGE_WITH_BEEP -> AmberLantern.copy(alpha = 0.65f)
                    ContactInteractionType.VOICE_DIALOGUE -> CallAnswerGreen.copy(alpha = 0.65f)
                }

                Surface(
                    modifier = Modifier.size(72.dp),
                    shape = CircleShape,
                    color = NoirSlate.copy(alpha = 0.90f),
                    border = BorderStroke(1.5.dp, borderColor)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = MoonlightSilver,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Text(
                    text = contact.arabicName,
                    style = MaterialTheme.typography.displayMedium,
                    color = MoonlightSilver,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("selected_contact_title")
                )

                val statusText = when (contact.interactionType) {
                    ContactInteractionType.UNANSWERED -> stringResource(R.string.contact_unanswered_status)
                    ContactInteractionType.SERVICE_MESSAGE_WITH_BEEP -> stringResource(R.string.contact_out_of_service_status)
                    ContactInteractionType.VOICE_DIALOGUE -> stringResource(R.string.active_call_connected)
                }

                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelMedium,
                    color = when (contact.interactionType) {
                        ContactInteractionType.UNANSWERED -> CallDeclineCrimson
                        ContactInteractionType.SERVICE_MESSAGE_WITH_BEEP -> AmberLantern
                        ContactInteractionType.VOICE_DIALOGUE -> ColdTeal
                    },
                    modifier = Modifier.testTag("contact_call_status")
                )
            }

            // Middle: Dialogue Card, Voice Slot Placeholder, & Saved Clue Indicator
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (contact.voicePlaceholderLabel != null) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voice_recording_placeholder"),
                        shape = RoundedCornerShape(14.dp),
                        color = NoirSlate.copy(alpha = 0.84f),
                        border = BorderStroke(1.dp, ColdTeal.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = ColdTeal,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (hasVoiceRecording) {
                                    stringResource(R.string.contact_voice_playing)
                                } else {
                                    contact.voicePlaceholderLabel
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MistGray
                            )
                        }
                    }
                }

                CinematicDialogueHost(
                    session = dialogueSession,
                    playerName = playerName,
                    onRevealCompleted = onDialogueLineRevealCompleted,
                    onAdvance = onAdvanceDialogue,
                    onSelectChoice = onSelectDialogueChoice
                )

                val clue = contact.grantedClue
                if (clue != null) {
                    Surface(
                        modifier = Modifier.testTag("saved_clue_badge"),
                        shape = RoundedCornerShape(50),
                        color = NoirSlate.copy(alpha = 0.90f),
                        border = BorderStroke(1.dp, AmberLantern.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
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
                                text = stringResource(R.string.clue_saved_toast, clue.arabicLabel),
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberLantern
                            )
                        }
                    }
                }
            }

            // Bottom Action Button
            val isDialogueContinue = contact.interactionType == ContactInteractionType.VOICE_DIALOGUE
            val buttonLabel = if (isDialogueContinue) {
                stringResource(R.string.continue_story_button)
            } else {
                stringResource(R.string.return_to_contacts_button)
            }
            val buttonTag = if (isDialogueContinue) {
                "branch_continue_button"
            } else {
                "return_to_contacts_button"
            }

            Button(
                onClick = onReturnToContacts,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberLantern,
                    contentColor = MidnightObsidian
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .height(52.dp)
                    .testTag(buttonTag)
            ) {
                Text(
                    text = buttonLabel,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
