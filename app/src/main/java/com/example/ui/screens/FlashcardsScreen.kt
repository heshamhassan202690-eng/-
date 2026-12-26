package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Flashcard
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.PanelCard
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.TagPill
import com.example.ui.theme.BorderLine
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IndigoSecondary
import com.example.ui.theme.PanelSurface
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardsScreen(
    flashcards: List<Flashcard>,
    isBusy: Boolean,
    onAddFlashcard: (front: String, back: String, subject: String, onSuccess: () -> Unit) -> Unit,
    onToggleMastered: (Flashcard) -> Unit,
    onDeleteFlashcard: (String) -> Unit,
    onLoadStarterDeck: () -> Unit
) {
    var index by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }
    var showAddSheet by remember { mutableStateOf(false) }

    val safeIndex = if (flashcards.isNotEmpty()) index.coerceIn(0, flashcards.lastIndex) else 0
    val currentCard = flashcards.getOrNull(safeIndex)
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = spring(stiffness = 260f, dampingRatio = 0.8f),
        label = "flashcard_flip"
    )
    val masteredCount = flashcards.count { it.mastered }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                eyebrow = "Active Recall",
                title = "Flashcards",
                subtitle = "Retrieve information before revealing the answer.",
                trailing = {
                    PrimaryActionButton(
                        text = "Add",
                        icon = Icons.Rounded.Add,
                        onClick = { showAddSheet = true },
                        modifier = Modifier.testTag("add_flashcard_button")
                    )
                }
            )
        }

        if (currentCard == null) {
            item {
                EmptyStatePanel(
                    icon = Icons.Outlined.Psychology,
                    title = stringResource(R.string.empty_flashcards_title),
                    description = stringResource(R.string.empty_flashcards_desc),
                    actionLabel = stringResource(R.string.load_starter_deck),
                    onAction = onLoadStarterDeck
                )
            }
        } else {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CARD ${safeIndex + 1} OF ${flashcards.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted
                    )
                    TagPill(
                        text = "$masteredCount/${flashcards.size} MASTERED",
                        color = EmeraldSuccess
                    )
                }
            }

            item {
                val showBack = rotation > 90f
                PanelCard(
                    borderColor = when {
                        currentCard.mastered -> EmeraldSuccess.copy(alpha = 0.45f)
                        showBack -> IndigoSecondary.copy(alpha = 0.45f)
                        else -> SkyPrimary.copy(alpha = 0.35f)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(310.dp)
                        .graphicsLayer {
                            rotationY = rotation
                            cameraDistance = 12f * density
                        }
                        .testTag("flashcard_flip_surface")
                        .clickable { flipped = !flipped }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                            .graphicsLayer {
                                if (showBack) rotationY = 180f
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TagPill(
                                text = currentCard.subject.uppercase(),
                                color = if (showBack) IndigoSecondary else SkyLight
                            )
                            IconButton(
                                onClick = {
                                    onDeleteFlashcard(currentCard.id)
                                    flipped = false
                                },
                                modifier = Modifier.testTag("delete_flashcard_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Delete flashcard",
                                    tint = TextMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (showBack) "ANSWER" else "QUESTION",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (showBack) IndigoSecondary else SkyLight
                            )
                            Text(
                                text = if (showBack) currentCard.back else currentCard.front,
                                style = MaterialTheme.typography.headlineSmall,
                                color = TextPrimary,
                                textAlign = TextAlign.Center
                            )
                        }

                        Row(
                            modifier = Modifier.align(Alignment.BottomCenter),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Tap card to flip",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            item {
                Surface(
                    color = if (currentCard.mastered) EmeraldSuccess.copy(alpha = 0.14f) else PanelSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (currentCard.mastered) EmeraldSuccess.copy(alpha = 0.4f) else BorderLine
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("toggle_mastered_button")
                        .clickable { onToggleMastered(currentCard) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = if (currentCard.mastered) EmeraldSuccess else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.size(8.dp))
                        Text(
                            text = if (currentCard.mastered) "Mastered (tap to reset)" else "Mark as mastered",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (currentCard.mastered) EmeraldSuccess else TextPrimary
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SecondaryActionButton(
                        text = "Previous",
                        onClick = {
                            index = (safeIndex + flashcards.size - 1) % flashcards.size
                            flipped = false
                        },
                        modifier = Modifier.weight(1f).testTag("flashcard_prev_button")
                    )
                    PrimaryActionButton(
                        text = "Next card",
                        onClick = {
                            index = (safeIndex + 1) % flashcards.size
                            flipped = false
                        },
                        modifier = Modifier.weight(1f).testTag("flashcard_next_button")
                    )
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = PanelSurface,
            contentColor = TextPrimary
        ) {
            var front by remember { mutableStateOf("") }
            var back by remember { mutableStateOf("") }
            var subject by remember { mutableStateOf("Anatomy") }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("New flashcard", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                OutlinedTextField(
                    value = front,
                    onValueChange = { front = it },
                    label = { Text("Front (question)") },
                    minLines = 2,
                    colors = medicoreFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("flashcard_front_input")
                )
                OutlinedTextField(
                    value = back,
                    onValueChange = { back = it },
                    label = { Text("Back (answer)") },
                    minLines = 2,
                    colors = medicoreFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("flashcard_back_input")
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject") },
                    singleLine = true,
                    colors = medicoreFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    SecondaryActionButton(
                        text = stringResource(R.string.cancel),
                        onClick = { showAddSheet = false },
                        modifier = Modifier.weight(1f)
                    )
                    PrimaryActionButton(
                        text = if (isBusy) "Saving…" else stringResource(R.string.save),
                        enabled = front.isNotBlank() && back.isNotBlank() && !isBusy,
                        onClick = {
                            onAddFlashcard(front, back, subject) { showAddSheet = false }
                        },
                        modifier = Modifier.weight(1f).testTag("save_flashcard_button")
                    )
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}
