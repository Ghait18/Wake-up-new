package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DoorFront
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.story.CollectedClue
import com.example.story.CollectedItem
import com.example.ui.theme.AmberLantern
import com.example.ui.theme.CallDeclineCrimson
import com.example.ui.theme.ColdTeal
import com.example.ui.theme.MidnightObsidian
import com.example.ui.theme.MistGray
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.NoirSlate
import com.example.ui.theme.SubtleBorder

@Composable
fun LighthouseEntranceView(
    collectedClues: Set<CollectedClue>,
    collectedItems: Set<CollectedItem>,
    onEnterClicked: () -> Unit,
    onReturnClicked: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .testTag("lighthouse_entrance_view"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = NoirSlate.copy(alpha = 0.90f),
            border = BorderStroke(1.dp, AmberLantern.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DoorFront,
                    contentDescription = null,
                    tint = AmberLantern,
                    modifier = Modifier.size(38.dp)
                )
                Text(
                    text = stringResource(R.string.lighthouse_entrance_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MoonlightSilver,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("lighthouse_entrance_title")
                )
            }
        }

        PreservedInventoryBanner(
            collectedClues = collectedClues,
            collectedItems = collectedItems
        )

        Button(
            onClick = onEnterClicked,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AmberLantern,
                contentColor = MidnightObsidian
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("lighthouse_enter_button")
        ) {
            Text(
                text = stringResource(R.string.lighthouse_enter_choice),
                style = MaterialTheme.typography.titleMedium
            )
        }

        OutlinedButton(
            onClick = onReturnClicked,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, CallDeclineCrimson.copy(alpha = 0.55f)),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MoonlightSilver
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("lighthouse_return_button")
        ) {
            Text(
                text = stringResource(R.string.lighthouse_return_choice),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
fun LighthouseNoReturnView(
    onContinueToEntrance: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 480.dp)
            .testTag("lighthouse_no_return_view"),
        shape = RoundedCornerShape(22.dp),
        color = NoirSlate.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, CallDeclineCrimson.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = null,
                tint = CallDeclineCrimson,
                modifier = Modifier.size(38.dp)
            )
            Text(
                text = stringResource(R.string.lighthouse_no_turning_back),
                style = MaterialTheme.typography.headlineMedium,
                color = MoonlightSilver,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("lighthouse_no_return_text")
            )
            Button(
                onClick = onContinueToEntrance,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberLantern,
                    contentColor = MidnightObsidian
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("lighthouse_no_return_continue_button")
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
fun LighthouseInsideView(
    collectedClues: Set<CollectedClue>,
    collectedItems: Set<CollectedItem>,
    onReturnToStart: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .testTag("lighthouse_inside_view"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = NoirSlate.copy(alpha = 0.90f),
            border = BorderStroke(1.dp, ColdTeal.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Explore,
                    contentDescription = null,
                    tint = AmberLantern,
                    modifier = Modifier.size(38.dp)
                )
                Text(
                    text = stringResource(R.string.lighthouse_inside_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MoonlightSilver,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("lighthouse_inside_title")
                )
                HorizontalDivider(color = SubtleBorder)
                Text(
                    text = stringResource(R.string.lighthouse_inside_ready),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MistGray,
                    textAlign = TextAlign.Center
                )
            }
        }

        if (collectedClues.isNotEmpty() || collectedItems.isNotEmpty()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lighthouse_inside_inventory_card"),
                shape = RoundedCornerShape(18.dp),
                color = NoirSlate.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (collectedClues.isNotEmpty()) {
                        Text(
                            text = stringResource(R.string.clues_collected_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = AmberLantern
                        )
                        collectedClues.forEach { clue ->
                            Row(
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
                                    text = clue.arabicLabel,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MoonlightSilver
                                )
                            }
                        }
                    }

                    if (collectedClues.isNotEmpty() && collectedItems.isNotEmpty()) {
                        HorizontalDivider(color = SubtleBorder)
                    }

                    if (collectedItems.isNotEmpty()) {
                        Text(
                            text = stringResource(R.string.collected_items_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = ColdTeal
                        )
                        collectedItems.forEach { item ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = ColdTeal,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = item.arabicName,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MoonlightSilver
                                )
                            }
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onReturnToStart,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, SubtleBorder),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MistGray),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("lighthouse_inside_return_start_button")
        ) {
            Text(
                text = stringResource(R.string.active_call_return_start),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
