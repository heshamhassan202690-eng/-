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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ExamAttempt
import com.example.data.Flashcard
import com.example.data.FocusLog
import com.example.data.Question
import com.example.data.StudySession
import com.example.data.UserProfile
import com.example.ui.MedicoreDestination
import com.example.ui.components.AreaLineChart
import com.example.ui.components.GradientHeadline
import com.example.ui.components.KpiCard
import com.example.ui.components.PanelCard
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.TagPill
import com.example.ui.theme.AmberPremium
import com.example.ui.theme.BorderLine
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IndigoSecondary
import com.example.ui.theme.NavyBackground
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import java.util.Locale

@Composable
fun OverviewScreen(
    displayName: String,
    profile: UserProfile?,
    questions: List<Question>,
    sessions: List<StudySession>,
    flashcards: List<Flashcard>,
    attempts: List<ExamAttempt>,
    focusLogs: List<FocusLog>,
    onNavigate: (MedicoreDestination) -> Unit,
    onLoadStarterDeck: () -> Unit,
    isBusy: Boolean
) {
    val firstName = displayName.trim().substringBefore(" ").ifEmpty { "Doctor" }
    val totalFocusMin = (profile?.totalFocusMinutes ?: 0L).coerceAtLeast(
        focusLogs.filter { it.mode == "Focus" }.sumOf { it.durationMinutes }
    )
    val focusHoursText = String.format(Locale.US, "%.1fh", totalFocusMin / 60.0)
    val overallAccuracy = if (attempts.isNotEmpty()) {
        val totalCorrect = attempts.sumOf { it.score }
        val totalQ = attempts.sumOf { it.totalQuestions }.coerceAtLeast(1L)
        "${((totalCorrect * 100.0) / totalQ).toInt()}%"
    } else {
        "—"
    }
    val completedSessions = sessions.count { it.completed }
    val masteredCards = flashcards.count { it.mastered }

    val heroPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_medicore_hero_1798324004446)
    } else null

    val chartLabels = if (attempts.size >= 2) {
        attempts.takeLast(7).mapIndexed { i, _ -> "E${i + 1}" }
    } else {
        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    }
    val chartValues = if (attempts.size >= 2) {
        attempts.takeLast(7).map { it.accuracyPercent.toFloat() }
    } else {
        // Empty flat baseline until learner logs real exam attempts
        listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
            ) {
                AsyncImage(
                    model = R.drawable.img_medicore_hero_1798324004446,
                    contentDescription = "MEDICORE workspace banner",
                    placeholder = heroPainter,
                    error = heroPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(2.1f)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    NavyBackground.copy(alpha = 0.92f),
                                    NavyBackground.copy(alpha = 0.55f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "YOUR NEXT STEP STARTS HERE",
                        style = MaterialTheme.typography.labelSmall,
                        color = SkyLight
                    )
                    GradientHeadline(
                        prefix = "Welcome, ",
                        highlight = firstName
                    )
                    Text(
                        text = "A focused plan today builds a stronger clinician tomorrow.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PrimaryActionButton(
                            text = "Plan study",
                            icon = Icons.Rounded.PlayArrow,
                            onClick = { onNavigate(MedicoreDestination.PLANNER) },
                            modifier = Modifier.testTag("overview_plan_study_button")
                        )
                        if (questions.isEmpty()) {
                            SecondaryActionButton(
                                text = if (isBusy) "Loading…" else "Starter pack",
                                enabled = !isBusy,
                                onClick = onLoadStarterDeck,
                                modifier = Modifier.testTag("overview_load_starter_button")
                            )
                        }
                    }
                }
            }
        }

        // KPI Grid 2x2
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiCard(
                        label = "Questions",
                        value = "${questions.size}",
                        sublabel = "${questions.count { !it.premium }} free • ${questions.count { it.premium }} pro",
                        icon = Icons.Outlined.Book,
                        accentColor = SkyLight,
                        subColor = TextMuted,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        label = "Focus time",
                        value = focusHoursText,
                        sublabel = "${focusLogs.count { it.mode == "Focus" }} sessions logged",
                        icon = Icons.Outlined.AccessTime,
                        accentColor = IndigoSecondary,
                        subColor = EmeraldSuccess,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiCard(
                        label = "Exam accuracy",
                        value = overallAccuracy,
                        sublabel = "${attempts.size} mock attempt${if (attempts.size == 1) "" else "s"}",
                        icon = Icons.Outlined.TrackChanges,
                        accentColor = EmeraldSuccess,
                        subColor = if (attempts.isEmpty()) TextMuted else EmeraldSuccess,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        label = "Study streak",
                        value = "${profile?.studyStreakDays ?: 1}d",
                        sublabel = "$completedSessions/${sessions.size} tasks • $masteredCards cards",
                        icon = Icons.Outlined.LocalFireDepartment,
                        accentColor = AmberPremium,
                        subColor = AmberPremium,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Activity Trend Chart
        item {
            PanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Learning activity",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = if (attempts.size >= 2) {
                                    "Live accuracy across your recent exams"
                                } else {
                                    "Complete 2 mock exams to plot your trend"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        TagPill(
                            text = if (attempts.size >= 2) "Live" else "Ready",
                            color = SkyLight
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    AreaLineChart(
                        labels = chartLabels,
                        values = chartValues,
                        maxValue = 100f
                    )
                }
            }
        }

        // Quick Launch Grid
        item {
            PanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Quick launch",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = SkyLight,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    QuickLaunchRow(
                        icon = Icons.Outlined.Book,
                        title = "Question bank",
                        subtitle = "Create & review MCQs by subject",
                        tag = "questions",
                        onClick = { onNavigate(MedicoreDestination.QUESTIONS) }
                    )
                    QuickLaunchRow(
                        icon = Icons.Outlined.EmojiEvents,
                        title = "Mock examination",
                        subtitle = "Timed 30-minute readiness test",
                        tag = "exams",
                        onClick = { onNavigate(MedicoreDestination.EXAMS) }
                    )
                    QuickLaunchRow(
                        icon = Icons.Outlined.AccessTime,
                        title = "Focus timer",
                        subtitle = "Pomodoro deep-work sessions",
                        tag = "timer",
                        onClick = { onNavigate(MedicoreDestination.TIMER) }
                    )
                    QuickLaunchRow(
                        icon = Icons.Outlined.Psychology,
                        title = "Flashcards",
                        subtitle = "Active recall & mastery tracking",
                        tag = "flashcards",
                        onClick = { onNavigate(MedicoreDestination.FLASHCARDS) }
                    )
                }
            }
        }

        // Smart Recommendation Banner
        item {
            PanelCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = SkyPrimary.copy(alpha = 0.28f)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Insights,
                            contentDescription = null,
                            tint = SkyLight,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "PERFORMANCE INSIGHTS",
                            style = MaterialTheme.typography.labelMedium,
                            color = SkyLight
                        )
                    }
                    Text(
                        text = if (attempts.isEmpty()) {
                            "Start a mock exam to measure your baseline accuracy."
                        } else {
                            "Review subjects with lower mastery and retry weak topics."
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Your analytics update automatically whenever you finish an exam or log focus time.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                    Spacer(Modifier.height(4.dp))
                    SecondaryActionButton(
                        text = "View analytics",
                        onClick = { onNavigate(MedicoreDestination.ANALYTICS) },
                        modifier = Modifier.testTag("overview_view_analytics_button")
                    )
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun QuickLaunchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        color = Color.White.copy(alpha = 0.03f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BorderLine),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quick_launch_$tag")
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SkyPrimary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = SkyLight,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Open $title",
                tint = TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
