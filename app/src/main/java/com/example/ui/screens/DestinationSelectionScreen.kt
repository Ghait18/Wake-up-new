package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.Explore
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.story.CollectedClue
import com.example.story.CollectedItem
import com.example.story.DestinationChoice
import com.example.story.DestinationRouteStep
import com.example.story.OldManEncounterStep
import com.example.ui.theme.AmberLantern
import com.example.ui.theme.MidnightObsidian
import com.example.ui.theme.MistGray
import com.example.ui.theme.MoonlightSilver
import com.example.ui.theme.NoirSlate
import com.example.ui.theme.SubtleBorder

@Composable
fun DestinationSelectionScreen(
    playerName: String,
    routeStep: DestinationRouteStep,
    oldManStep: OldManEncounterStep,
    collectedClues: Set<CollectedClue>,
    collectedItems: Set<CollectedItem>,
    clubPhonePinInput: String,
    clubPhonePinError: Boolean,
    onChooseDestination: (DestinationChoice) -> Unit,
    onUniversityBusBreakDown: () -> Unit,
    onInspectClubPhone: () -> Unit,
    onClubPinDigitPressed: (Char) -> Unit,
    onClubPinBackspace: () -> Unit,
    onClubPinClear: () -> Unit,
    onCollectItem: (CollectedItem) -> Unit,
    onProceedToLighthouseEntrance: () -> Unit,
    onLighthouseEnterClicked: () -> Unit,
    onLighthouseReturnClicked: () -> Unit,
    onDismissNoReturnToEntrance: () -> Unit,
    onOldManAskGhaith: () -> Unit,
    onOldManAskWael: () -> Unit,
    onOldManAskHowKnowName: () -> Unit,
    onOldManReturnToQuestion: () -> Unit,
    onOldManConfirmGhaithYes: () -> Unit,
    onOldManConfirmGhaithNo: () -> Unit,
    onOldManContinueToFollow: () -> Unit,
    onOldManFollowIntoDarkness: () -> Unit,
    onBackPressed: () -> Unit,
    onBackToContacts: () -> Unit,
    onReturnToStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackPressed)

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val ambientCamera = rememberInfiniteTransition(label = "destination_camera")
    val cameraZoom by ambientCamera.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.055f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "camera_zoom"
    )

    val backdropRes = when (routeStep) {
        DestinationRouteStep.LIGHTHOUSE_BEACH_BOAT,
        DestinationRouteStep.LIGHTHOUSE_ENTRANCE,
        DestinationRouteStep.LIGHTHOUSE_NO_RETURN,
        DestinationRouteStep.LIGHTHOUSE_INSIDE -> R.drawable.img_lighthouse_bg_1796755855100

        DestinationRouteStep.CLUB_INTERIOR_DISCOVERY,
        DestinationRouteStep.CLUB_PHONE_PASSWORD,
        DestinationRouteStep.CLUB_PHONE_MESSAGES -> R.drawable.img_call_bg_1796752187491

        DestinationRouteStep.CHOOSE_DESTINATION,
        DestinationRouteStep.UNIVERSITY_BUS_TRAVELLING,
        DestinationRouteStep.UNIVERSITY_BUS_BROKEN -> R.drawable.img_start_bg_1796752188075
    }

    val backdropContentDesc = when (backdropRes) {
        R.drawable.img_lighthouse_bg_1796755855100 -> stringResource(R.string.cd_lighthouse_background)
        R.drawable.img_call_bg_1796752187491 -> stringResource(R.string.cd_call_background)
        else -> stringResource(R.string.cd_start_background)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightObsidian)
            .testTag("destination_selection_screen")
    ) {
        Crossfade(
            targetState = backdropRes,
            animationSpec = tween(durationMillis = 800),
            label = "destination_backdrop_crossfade"
        ) { resId ->
            Image(
                painter = painterResource(id = resId),
                contentDescription = backdropContentDesc,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = cameraZoom
                        scaleY = cameraZoom
                    }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MidnightObsidian.copy(alpha = 0.86f),
                            MidnightObsidian.copy(alpha = 0.66f),
                            MidnightObsidian.copy(alpha = 0.95f)
                        )
                    )
                )
        )

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(750)),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AnimatedContent(
                    targetState = routeStep,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(600)) togetherWith
                            fadeOut(animationSpec = tween(450))
                    },
                    label = "destination_route_step_transition"
                ) { step ->
                    when (step) {
                        DestinationRouteStep.CHOOSE_DESTINATION -> {
                            ChooseDestinationStepContent(
                                collectedClues = collectedClues,
                                collectedItems = collectedItems,
                                onChooseDestination = onChooseDestination,
                                onBackToContacts = onBackToContacts
                            )
                        }

                        DestinationRouteStep.UNIVERSITY_BUS_TRAVELLING -> {
                            UniversityBusTravellingView(
                                playerName = playerName,
                                onBusBreakDown = onUniversityBusBreakDown
                            )
                        }

                        DestinationRouteStep.UNIVERSITY_BUS_BROKEN -> {
                            UniversityBusBrokenView(
                                playerName = playerName,
                                onChooseDestination = onChooseDestination
                            )
                        }

                        DestinationRouteStep.CLUB_INTERIOR_DISCOVERY -> {
                            ClubDiscoveryView(
                                playerName = playerName,
                                onInspectPhone = onInspectClubPhone
                            )
                        }

                        DestinationRouteStep.CLUB_PHONE_PASSWORD -> {
                            ClubPhoneLockView(
                                pinInput = clubPhonePinInput,
                                isError = clubPhonePinError,
                                onDigitPressed = onClubPinDigitPressed,
                                onBackspace = onClubPinBackspace,
                                onClear = onClubPinClear
                            )
                        }

                        DestinationRouteStep.CLUB_PHONE_MESSAGES -> {
                            ClubPhoneMessagesView(
                                hasTakenPhone = CollectedItem.GHAITH_PHONE in collectedItems,
                                onTakePhone = { onCollectItem(CollectedItem.GHAITH_PHONE) },
                                onProceedToLighthouse = onProceedToLighthouseEntrance
                            )
                        }

                        DestinationRouteStep.LIGHTHOUSE_BEACH_BOAT -> {
                            LighthouseBeachBoatView(
                                playerName = playerName,
                                collectedItems = collectedItems,
                                onCollectItem = onCollectItem,
                                onProceedToEntrance = onProceedToLighthouseEntrance
                            )
                        }

                        DestinationRouteStep.LIGHTHOUSE_ENTRANCE -> {
                            LighthouseEntranceView(
                                collectedClues = collectedClues,
                                collectedItems = collectedItems,
                                onEnterClicked = onLighthouseEnterClicked,
                                onReturnClicked = onLighthouseReturnClicked
                            )
                        }

                        DestinationRouteStep.LIGHTHOUSE_NO_RETURN -> {
                            LighthouseNoReturnView(
                                onContinueToEntrance = onDismissNoReturnToEntrance
                            )
                        }

                        DestinationRouteStep.LIGHTHOUSE_INSIDE -> {
                            LighthouseOldManEncounterView(
                                playerName = playerName,
                                oldManStep = oldManStep,
                                collectedClues = collectedClues,
                                collectedItems = collectedItems,
                                onAskGhaith = onOldManAskGhaith,
                                onAskWael = onOldManAskWael,
                                onAskHowKnowName = onOldManAskHowKnowName,
                                onReturnToQuestion = onOldManReturnToQuestion,
                                onConfirmGhaithYes = onOldManConfirmGhaithYes,
                                onConfirmGhaithNo = onOldManConfirmGhaithNo,
                                onContinueToFollow = onOldManContinueToFollow,
                                onFollowIntoDarkness = onOldManFollowIntoDarkness
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = routeStep == DestinationRouteStep.LIGHTHOUSE_INSIDE &&
                oldManStep == OldManEncounterStep.FINAL_WALK_AND_BLACKOUT,
            enter = fadeIn(animationSpec = tween(550)),
            exit = fadeOut(animationSpec = tween(350))
        ) {
            LighthouseFinalWalkBlackoutOverlay(onReturnToStart = onReturnToStart)
        }
    }
}

@Composable
private fun ChooseDestinationStepContent(
    collectedClues: Set<CollectedClue>,
    collectedItems: Set<CollectedItem>,
    onChooseDestination: (DestinationChoice) -> Unit,
    onBackToContacts: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Explore,
            contentDescription = null,
            tint = AmberLantern,
            modifier = Modifier.size(32.dp)
        )
        Text(
            text = stringResource(R.string.destination_question),
            style = MaterialTheme.typography.displayMedium,
            color = MoonlightSilver,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("destination_question_text")
        )
        HorizontalDivider(
            modifier = Modifier.width(84.dp),
            thickness = 1.dp,
            color = AmberLantern.copy(alpha = 0.55f)
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("collected_clues_section"),
            shape = RoundedCornerShape(16.dp),
            color = NoirSlate.copy(alpha = 0.88f),
            border = BorderStroke(1.dp, SubtleBorder)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(R.string.clues_collected_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = AmberLantern
                )
                if (collectedClues.isEmpty()) {
                    Text(
                        text = stringResource(R.string.destination_no_clues_yet),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MistGray
                    )
                } else {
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
            }
        }

        if (collectedItems.isNotEmpty()) {
            PreservedInventoryBanner(
                collectedClues = emptySet(),
                collectedItems = collectedItems
            )
        }

        DestinationOptionCard(
            label = stringResource(R.string.destination_university),
            onClick = { onChooseDestination(DestinationChoice.UNIVERSITY) },
            testTag = "dest_choice_university"
        )
        DestinationOptionCard(
            label = stringResource(R.string.destination_club),
            onClick = { onChooseDestination(DestinationChoice.EL_MANARAH_CLUB) },
            testTag = "dest_choice_club"
        )
        DestinationOptionCard(
            label = stringResource(R.string.destination_lighthouse),
            onClick = { onChooseDestination(DestinationChoice.ARZEW_LIGHTHOUSE) },
            testTag = "dest_choice_lighthouse"
        )

        OutlinedButton(
            onClick = onBackToContacts,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, SubtleBorder),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MistGray),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("destination_back_to_contacts_button")
        ) {
            Text(
                text = stringResource(R.string.return_to_contacts_button),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
