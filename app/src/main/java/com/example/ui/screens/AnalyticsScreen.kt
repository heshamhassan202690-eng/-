package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ExamAttempt
import com.example.data.Flashcard
import com.example.data.Question
import com.example.ui.components.AreaLineChart
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.KpiCard
import com.example.ui.components.PanelCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IndigoSecondary
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TimerTrack

@Composable
fun AnalyticsScreen(
    questions: List<Question>,
    flashcards: List<Flashcard>,
    attempts: List<ExamAttempt>
) {
    val totalCorrect = attempts.sumOf { it.score }
    val totalAnswered = attempts.sumOf { it.totalQuestions }
    val accuracy = if (totalAnswered > 0L) "${((totalCorrect * 100.0) / totalAnswered).toInt()}%" else "—"
    val masteredCards = flashcards.count { it.mastered }

    val subjectBreakdown = questions
        .groupBy { it.subject.ifBlank { "General" } }
        .entries
        .sortedByDescending { it.value.size }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                eyebrow = "Performance Intelligence",
                title = "Your performance",
                subtitle = "A live view of accuracy, exam history, and study coverage."
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiCard(
                    label = "Accuracy",
                    value = accuracy,
                    sublabel = "$totalCorrect/$totalAnswered right",
                    icon = Icons.Outlined.TrackChanges,
                    accentColor = EmeraldSuccess,
                    subColor = TextMuted,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    label = "Attempts",
                    value = "${attempts.size}",
                    sublabel = "Mock exams",
                    icon = Icons.Outlined.AssignmentTurnedIn,
                    accentColor = SkyLight,
                    subColor = TextMuted,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    label = "Mastered",
                    value = "$masteredCards",
                    sublabel = "Of ${flashcards.size} cards",
                    icon = Icons.Outlined.Psychology,
                    accentColor = IndigoSecondary,
                    subColor = TextMuted,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            if (attempts.isEmpty()) {
                EmptyStatePanel(
                    icon = Icons.Outlined.Analytics,
                    title = stringResource(R.string.empty_analytics_title),
                    description = stringResource(R.string.empty_analytics_desc)
                )
            } else {
                PanelCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("Accuracy trend", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Text(
                            text = "Computed directly from your saved mock exams.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                        Spacer(Modifier.height(10.dp))
                        val recent = attempts.takeLast(8)
                        AreaLineChart(
                            labels = recent.mapIndexed { i, _ -> "E${i + 1}" },
                            values = recent.map { it.accuracyPercent.toFloat() },
                            maxValue = 100f
                        )
                    }
                }
            }
        }

        if (subjectBreakdown.isNotEmpty()) {
            item {
                PanelCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Question bank coverage", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        val maxCount = subjectBreakdown.maxOf { it.value.size }.coerceAtLeast(1)
                        subjectBreakdown.forEach { (subject, items) ->
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(subject, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text(
                                        "${items.size} Qs",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SkyLight
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { items.size.toFloat() / maxCount },
                                    color = SkyPrimary,
                                    trackColor = TimerTrack,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            PanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Learning gap analysis", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text(
                        text = if (attempts.isEmpty()) {
                            "Once exam attempts are saved, MEDICORE surfaces your real accuracy trend and revision priorities here."
                        } else {
                            "Keep building balanced question coverage across subjects and retry missed MCQs after reviewing explanations."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
