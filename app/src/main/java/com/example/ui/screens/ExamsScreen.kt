package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Question
import com.example.ui.components.PanelCard
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.TagPill
import com.example.ui.theme.BorderLine
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.RoseError
import com.example.ui.theme.RoseSurface
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TimerTrack
import kotlinx.coroutines.delay
import java.util.Locale

private const val EXAM_DURATION_SECONDS = 30 * 60

@Composable
fun ExamsScreen(
    questions: List<Question>,
    onExamCompleted: (score: Int, totalQuestions: Int, durationSeconds: Int) -> Unit,
    onLoadStarterDeck: () -> Unit
) {
    val examQuestions = remember(questions) { questions.take(30) }
    var active by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var secondsLeft by remember { mutableIntStateOf(EXAM_DURATION_SECONDS) }
    val selectedAnswers = remember { mutableStateMapOf<String, Int>() }

    fun finishExam() {
        if (finished) return
        finished = true
        val score = examQuestions.count { q -> selectedAnswers[q.id]?.toLong() == q.answerIndex }
        val elapsed = (EXAM_DURATION_SECONDS - secondsLeft).coerceAtLeast(1)
        onExamCompleted(score, examQuestions.size, elapsed)
    }

    LaunchedEffect(active, finished) {
        if (!active || finished) return@LaunchedEffect
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
        finishExam()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                eyebrow = "Assessment Center",
                title = "Exams & practice",
                subtitle = "Build exam confidence through deliberate, timed practice."
            )
        }

        when {
            !active -> {
                item {
                    PanelCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(SkyPrimary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AssignmentTurnedIn,
                                    contentDescription = null,
                                    tint = SkyLight,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Text(
                                text = "Quick mock exam",
                                style = MaterialTheme.typography.headlineSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "A timed 30-minute assessment pulling questions directly from your bank.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.04f),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = "${examQuestions.size}",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "Available questions",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextMuted
                                        )
                                    }
                                }
                                Surface(
                                    color = Color.White.copy(alpha = 0.04f),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = "30 min",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "Time limit",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextMuted
                                        )
                                    }
                                }
                            }
                            if (examQuestions.isEmpty()) {
                                PrimaryActionButton(
                                    text = stringResource(R.string.load_starter_deck),
                                    onClick = onLoadStarterDeck,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                PrimaryActionButton(
                                    text = "Start mock exam",
                                    onClick = {
                                        selectedAnswers.clear()
                                        currentIndex = 0
                                        secondsLeft = EXAM_DURATION_SECONDS
                                        finished = false
                                        active = true
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("start_mock_exam_button")
                                )
                            }
                        }
                    }
                }
            }

            finished -> {
                val score = examQuestions.count { q -> selectedAnswers[q.id]?.toLong() == q.answerIndex }
                val percent = if (examQuestions.isNotEmpty()) ((score * 100.0) / examQuestions.size).toInt() else 0
                item {
                    PanelCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AssignmentTurnedIn,
                                contentDescription = null,
                                tint = SkyLight,
                                modifier = Modifier.size(36.dp)
                            )
                            Text("Exam completed", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                            Text(
                                text = "$score / ${examQuestions.size}",
                                style = MaterialTheme.typography.displaySmall.copy(fontSize = 44.sp),
                                color = if (percent >= 70) EmeraldSuccess else SkyLight
                            )
                            Text(
                                text = "Score: $percent% — saved to your performance analytics.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                            Spacer(Modifier.height(8.dp))
                            PrimaryActionButton(
                                text = "Back to exams",
                                onClick = {
                                    active = false
                                    finished = false
                                },
                                modifier = Modifier.fillMaxWidth().testTag("back_to_exams_button")
                            )
                        }
                    }
                }

                // Review answers
                item {
                    Text("Answer review", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                }
                items(examQuestions.size) { idx ->
                    val q = examQuestions[idx]
                    val picked = selectedAnswers[q.id]
                    val isRight = picked?.toLong() == q.answerIndex
                    PanelCard(
                        borderColor = if (isRight) EmeraldSuccess.copy(alpha = 0.35f) else RoseError.copy(alpha = 0.35f)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isRight) Icons.Rounded.CheckCircle else Icons.Rounded.Close,
                                    contentDescription = null,
                                    tint = if (isRight) EmeraldSuccess else RoseError,
                                    modifier = Modifier.size(18.dp)
                                )
                                TagPill(text = q.subject.uppercase(), color = if (isRight) EmeraldSuccess else RoseError)
                            }
                            Text(
                                text = "${idx + 1}. ${q.stem}",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            val correctText = q.options.getOrNull(q.answerIndex.toInt()).orEmpty()
                            Text(
                                text = "Correct: $correctText",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldSuccess
                            )
                            if (!isRight && picked != null) {
                                Text(
                                    text = "Your answer: ${q.options.getOrNull(picked).orEmpty()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RoseError
                                )
                            }
                            if (q.explanation.isNotBlank()) {
                                Text(
                                    text = q.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }

            else -> {
                val q = examQuestions.getOrNull(currentIndex)
                if (q != null) {
                    val mins = secondsLeft / 60
                    val secs = secondsLeft % 60
                    val timeLabel = String.format(Locale.US, "%02d:%02d", mins, secs)
                    val progress = (currentIndex + 1).toFloat() / examQuestions.size.coerceAtLeast(1)

                    item {
                        PanelCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Question ${currentIndex + 1} of ${examQuestions.size}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Timer,
                                            contentDescription = null,
                                            tint = if (secondsLeft < 300) RoseError else SkyLight,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = timeLabel,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = if (secondsLeft < 300) RoseError else SkyLight
                                        )
                                    }
                                }

                                LinearProgressIndicator(
                                    progress = { progress },
                                    color = SkyPrimary,
                                    trackColor = TimerTrack,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )

                                TagPill(text = q.subject.uppercase(), color = SkyLight)

                                Text(
                                    text = q.stem,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    q.options.forEachIndexed { idx, opt ->
                                        val isSelected = selectedAnswers[q.id] == idx
                                        Surface(
                                            color = if (isSelected) SkyPrimary.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.025f),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(
                                                1.dp,
                                                if (isSelected) SkyPrimary else BorderLine
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("exam_option_$idx")
                                                .clickable { selectedAnswers[q.id] = idx }
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${'A' + idx}. $opt",
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    color = if (isSelected) TextPrimary else TextMuted
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    SecondaryActionButton(
                                        text = "Previous",
                                        enabled = currentIndex > 0,
                                        onClick = { currentIndex -= 1 },
                                        modifier = Modifier.weight(1f)
                                    )
                                    PrimaryActionButton(
                                        text = if (currentIndex == examQuestions.lastIndex) "Submit" else "Next",
                                        onClick = {
                                            if (currentIndex == examQuestions.lastIndex) finishExam()
                                            else currentIndex += 1
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("exam_next_submit_button")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
