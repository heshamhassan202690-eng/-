package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Question
import com.example.data.QuestionDifficulty
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.PanelCard
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.TagPill
import com.example.ui.theme.AmberPremium
import com.example.ui.theme.BorderLine
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.FieldBorder
import com.example.ui.theme.FieldSurface
import com.example.ui.theme.PanelSurface
import com.example.ui.theme.RoseError
import com.example.ui.theme.SecondaryButtonSurface
import com.example.ui.theme.SkyButton
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionsScreen(
    questions: List<Question>,
    isBusy: Boolean,
    onAddQuestion: (
        stem: String,
        options: List<String>,
        answerIndex: Int,
        explanation: String,
        subject: String,
        topic: String,
        difficulty: QuestionDifficulty,
        premium: Boolean,
        onSuccess: () -> Unit
    ) -> Unit,
    onDeleteQuestion: (String) -> Unit,
    onLoadStarterDeck: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf("All") }
    var showAddSheet by remember { mutableStateOf(false) }
    var questionToDelete by remember { mutableStateOf<Question?>(null) }

    val subjects = remember(questions) {
        listOf("All") + questions.map { it.subject.ifBlank { "General" } }.distinct().sorted()
    }

    val filtered = remember(questions, searchQuery, selectedSubject) {
        questions.filter { q ->
            val matchesSubject = selectedSubject == "All" || q.subject == selectedSubject
            val matchesQuery = searchQuery.isBlank() ||
                "${q.stem} ${q.subject} ${q.topic}".contains(searchQuery, ignoreCase = true)
            matchesSubject && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                eyebrow = "Learning Content",
                title = "Question bank",
                subtitle = "Create, search, and master your medical MCQ library.",
                trailing = {
                    PrimaryActionButton(
                        text = "Add",
                        icon = Icons.Rounded.Add,
                        onClick = { showAddSheet = true },
                        modifier = Modifier.testTag("add_question_button")
                    )
                }
            )
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search questions, subjects, or topics…", color = TextMuted) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextMuted) },
                trailingIcon = {
                    Text(
                        text = "${filtered.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = SkyLight,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = medicoreFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("questions_search_input")
            )
        }

        // Subject filter chips
        if (subjects.size > 1) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    subjects.forEach { subject ->
                        val active = selectedSubject == subject
                        FilterChip(
                            selected = active,
                            onClick = { selectedSubject = subject },
                            label = { Text(subject) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SkyPrimary.copy(alpha = 0.18f),
                                selectedLabelColor = SkyLight,
                                containerColor = SecondaryButtonSurface,
                                labelColor = TextMuted
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = active,
                                borderColor = BorderLine,
                                selectedBorderColor = SkyPrimary.copy(alpha = 0.45f)
                            )
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Outlined.Book,
                    title = stringResource(R.string.empty_questions_title),
                    description = stringResource(R.string.empty_questions_desc),
                    actionLabel = if (questions.isEmpty()) {
                        stringResource(R.string.load_starter_deck)
                    } else null,
                    onAction = if (questions.isEmpty()) onLoadStarterDeck else null
                )
            }
        } else {
            itemsIndexed(filtered, key = { _, q -> q.id }) { index, q ->
                QuestionCard(
                    index = index + 1,
                    question = q,
                    onDeleteClick = { questionToDelete = q }
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showAddSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            sheetState = sheetState,
            containerColor = PanelSurface,
            contentColor = TextPrimary
        ) {
            AddQuestionSheetContent(
                isBusy = isBusy,
                onSave = { stem, opts, ans, exp, subj, topic, diff, premium ->
                    onAddQuestion(stem, opts, ans, exp, subj, topic, diff, premium) {
                        showAddSheet = false
                    }
                },
                onCancel = { showAddSheet = false }
            )
        }
    }

    questionToDelete?.let { q ->
        AlertDialog(
            onDismissRequest = { questionToDelete = null },
            containerColor = PanelSurface,
            title = { Text("Delete question?", color = TextPrimary) },
            text = { Text("This MCQ will be permanently removed from your bank.", color = TextMuted) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteQuestion(q.id)
                        questionToDelete = null
                    },
                    modifier = Modifier.testTag("confirm_delete_question")
                ) {
                    Text(stringResource(R.string.delete), color = RoseError)
                }
            },
            dismissButton = {
                TextButton(onClick = { questionToDelete = null }) {
                    Text(stringResource(R.string.cancel), color = TextMuted)
                }
            }
        )
    }
}

@Composable
private fun QuestionCard(
    index: Int,
    question: Question,
    onDeleteClick: () -> Unit
) {
    val diff = QuestionDifficulty.fromKey(question.difficulty)
    val diffColor = when (diff) {
        QuestionDifficulty.EASY -> EmeraldSuccess
        QuestionDifficulty.MEDIUM -> SkyLight
        QuestionDifficulty.HARD -> RoseError
    }
    PanelCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TagPill(text = question.subject.uppercase(), color = SkyLight)
                        TagPill(text = diff.label.uppercase(), color = diffColor)
                        if (question.premium) {
                            TagPill(text = "PRO", color = AmberPremium)
                        }
                    }
                    if (question.topic.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = question.topic,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "$index. ${question.stem}",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.testTag("delete_question_${question.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Delete question",
                        tint = TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                question.options.forEachIndexed { optIdx, optText ->
                    val isCorrect = optIdx.toLong() == question.answerIndex
                    val letter = ('A' + optIdx)
                    Surface(
                        color = if (isCorrect) EmeraldSurface else Color.White.copy(alpha = 0.025f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isCorrect) EmeraldSuccess.copy(alpha = 0.4f) else BorderLine
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "$letter. $optText",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isCorrect) EmeraldSuccess else TextMuted,
                                modifier = Modifier.weight(1f)
                            )
                            if (isCorrect) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Correct answer",
                                    tint = EmeraldSuccess,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (question.explanation.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(BorderLine)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Explanation: ${question.explanation}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun AddQuestionSheetContent(
    isBusy: Boolean,
    onSave: (
        stem: String,
        options: List<String>,
        answerIndex: Int,
        explanation: String,
        subject: String,
        topic: String,
        difficulty: QuestionDifficulty,
        premium: Boolean
    ) -> Unit,
    onCancel: () -> Unit
) {
    var stem by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var answerIndex by remember { mutableIntStateOf(0) }
    var subject by remember { mutableStateOf("Anatomy") }
    var topic by remember { mutableStateOf("") }
    var explanation by remember { mutableStateOf("") }
    var difficulty by remember { mutableStateOf(QuestionDifficulty.MEDIUM) }
    var premium by remember { mutableStateOf(false) }

    val options = listOf(optA, optB, optC, optD)
    val canSave = stem.isNotBlank() && options.all { it.isNotBlank() } && !isBusy

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("New MCQ", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)

        OutlinedTextField(
            value = stem,
            onValueChange = { stem = it },
            label = { Text("Question stem") },
            minLines = 2,
            colors = medicoreFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("new_question_stem_input")
        )

        listOf(
            "Option A" to Triple(optA, 0, { v: String -> optA = v }),
            "Option B" to Triple(optB, 1, { v: String -> optB = v }),
            "Option C" to Triple(optC, 2, { v: String -> optC = v }),
            "Option D" to Triple(optD, 3, { v: String -> optD = v })
        ).forEach { (label, data) ->
            val (valText, idx, setter) = data
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                RadioButton(
                    selected = answerIndex == idx,
                    onClick = { answerIndex = idx },
                    colors = RadioButtonDefaults.colors(selectedColor = EmeraldSuccess, unselectedColor = TextMuted)
                )
                OutlinedTextField(
                    value = valText,
                    onValueChange = setter,
                    label = { Text(if (answerIndex == idx) "$label (Correct)" else label) },
                    singleLine = true,
                    colors = medicoreFieldColors(),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text("Subject") },
                singleLine = true,
                colors = medicoreFieldColors(),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = topic,
                onValueChange = { topic = it },
                label = { Text("Topic / lecture") },
                singleLine = true,
                colors = medicoreFieldColors(),
                modifier = Modifier.weight(1f)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuestionDifficulty.entries.forEach { diff ->
                val selected = difficulty == diff
                FilterChip(
                    selected = selected,
                    onClick = { difficulty = diff },
                    label = { Text(diff.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SkyPrimary.copy(alpha = 0.18f),
                        selectedLabelColor = SkyLight,
                        containerColor = SecondaryButtonSurface,
                        labelColor = TextMuted
                    )
                )
            }
        }

        OutlinedTextField(
            value = explanation,
            onValueChange = { explanation = it },
            label = { Text("Explanation & learning point") },
            minLines = 2,
            colors = medicoreFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Mark as Premium question", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Switch(
                checked = premium,
                onCheckedChange = { premium = it },
                colors = SwitchDefaults.colors(checkedThumbColor = AmberPremium, checkedTrackColor = AmberPremium.copy(alpha = 0.3f))
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            SecondaryActionButton(text = stringResource(R.string.cancel), onClick = onCancel, modifier = Modifier.weight(1f))
            PrimaryActionButton(
                text = if (isBusy) "Saving…" else "Save question",
                enabled = canSave,
                onClick = { onSave(stem, options, answerIndex, explanation, subject, topic, difficulty, premium) },
                modifier = Modifier.weight(1f).testTag("save_question_button")
            )
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun medicoreFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = SkyPrimary,
    unfocusedBorderColor = FieldBorder,
    focusedContainerColor = FieldSurface,
    unfocusedContainerColor = FieldSurface,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = SkyLight,
    unfocusedLabelColor = TextMuted,
    cursorColor = SkyPrimary
)
