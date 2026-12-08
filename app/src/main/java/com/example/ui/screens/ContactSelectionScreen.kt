package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Person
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.story.CollectedClue
import com.example.story.StoryContact
import com.example.ui.theme.AmberLantern
import com.example.ui.theme.CallAnswerGreen
import com.example.ui.theme.ColdTeal
import com.example.ui.theme.MidnightObsidian
import com.example.ui.theme.MistGray
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.NoirSlate
import com.example.ui.theme.NoirSurfaceVariant
import com.example.ui.theme.SubtleBorder

@Composable
fun ContactSelectionScreen(
    contacts: List<StoryContact>,
    visitedContacts: Set<StoryContact>,
    collectedClues: Set<CollectedClue>,
    onSelectContact: (StoryContact) -> Unit,
    onContinueToDestination: () -> Unit,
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
                            MidnightObsidian.copy(alpha = 0.72f),
                            MidnightObsidian.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(700)),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.contact_selection_prompt),
                    style = MaterialTheme.typography.displayMedium,
                    color = MoonlightSilver,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("contact_selection_prompt")
                )

                Spacer(modifier = Modifier.height(8.dp))

                HorizontalDivider(
                    modifier = Modifier.width(88.dp),
                    thickness = 1.dp,
                    color = AmberLantern.copy(alpha = 0.55f)
                )

                if (collectedClues.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier.testTag("contact_list_clues_summary"),
                        shape = RoundedCornerShape(50),
                        color = NoirSlate.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, AmberLantern.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "${stringResource(R.string.clues_collected_title)}: ${
                                collectedClues.joinToString(" • ") { it.arabicLabel }
                            }",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmberLantern,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp)
                        .weight(1f),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(contacts, key = { it.id }) { contact ->
                        ContactChoiceCard(
                            contact = contact,
                            isVisited = contact in visitedContacts,
                            onClick = { onSelectContact(contact) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onContinueToDestination,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberLantern,
                        contentColor = MidnightObsidian
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp)
                        .height(52.dp)
                        .testTag("contacts_continue_button")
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

@Composable
private fun ContactChoiceCard(
    contact: StoryContact,
    isVisited: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = AmberLantern.copy(alpha = 0.30f)),
                role = Role.Button,
                onClick = onClick
            )
            .testTag("contact_choice_${contact.id}"),
        shape = RoundedCornerShape(18.dp),
        color = NoirSlate.copy(alpha = 0.88f),
        border = BorderStroke(
            1.dp,
            if (isVisited) CallAnswerGreen.copy(alpha = 0.45f) else SubtleBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    color = NoirSurfaceVariant,
                    border = BorderStroke(
                        1.dp,
                        if (isVisited) CallAnswerGreen.copy(alpha = 0.6f) else AmberLantern.copy(alpha = 0.45f)
                    )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = if (isVisited) CallAnswerGreen else AmberLantern,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = contact.arabicName,
                        style = MaterialTheme.typography.titleLarge,
                        color = MoonlightSilver
                    )
                    if (isVisited) {
                        Text(
                            text = stringResource(R.string.contact_visited_badge),
                            style = MaterialTheme.typography.labelMedium,
                            color = MistGray
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.size(36.dp),
                shape = CircleShape,
                color = if (isVisited) CallAnswerGreen.copy(alpha = 0.16f) else ColdTeal.copy(alpha = 0.16f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isVisited) Icons.Rounded.CheckCircle else Icons.Rounded.Call,
                        contentDescription = null,
                        tint = if (isVisited) CallAnswerGreen else ColdTeal,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
