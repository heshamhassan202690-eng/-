package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FocusLog
import com.example.data.TimerMode
import com.example.ui.components.PanelCard
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.TagPill
import com.example.ui.theme.BorderLine
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.FieldBorder
import com.example.ui.theme.SecondaryButtonSurface
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TimerTrack
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun TimerScreen(
    focusLogs: List<FocusLog>,
    onSessionCompleted: (mode: TimerMode, durationMinutes: Int, objective: String) -> Unit
) {
    var mode by remember { mutableStateOf(TimerMode.FOCUS) }
    var remainingSeconds by remember { mutableIntStateOf(mode.defaultMinutes * 60) }
    var running by remember { mutableStateOf(false) }
    var objective by remember { mutableStateOf("") }

    val totalSeconds = mode.defaultMinutes * 60
    val progress = ((totalSeconds - remainingSeconds).toFloat() / totalSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)

    LaunchedEffect(running, mode) {
        if (!running) return@LaunchedEffect
        while (remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
        }
        running = false
        onSessionCompleted(mode, mode.defaultMinutes, objective)
        remainingSeconds = mode.defaultMinutes * 60
    }

    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val clockText = String.format(Locale.US, "%02d:%02d", mins, secs)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                eyebrow = "Productivity",
                title = "Focus timer",
                subtitle = "Protect your attention with structured Pomodoro sessions."
            )
        }

        item {
            PanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TimerMode.entries.forEach { m ->
                            val selected = mode == m
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    running = false
                                    mode = m
                                    remainingSeconds = m.defaultMinutes * 60
                                },
                                label = {
                                    Text(
                                        text = m.key,
                                        maxLines = 1,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SkyPrimary.copy(alpha = 0.18f),
                                    selectedLabelColor = SkyLight,
                                    containerColor = SecondaryButtonSurface,
                                    labelColor = TextMuted
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = BorderLine,
                                    selectedBorderColor = SkyPrimary.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Circular progress ring
                    Box(
                        modifier = Modifier.size(230.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokePx = 12.dp.toPx()
                            val inset = strokePx / 2f
                            val arcSize = Size(size.width - strokePx, size.height - strokePx)
                            drawArc(
                                color = TimerTrack,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = SkyPrimary,
                                startAngle = -90f,
                                sweepAngle = progress * 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = clockText,
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontSize = 48.sp,
                                    lineHeight = 52.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = TextPrimary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${mode.key} session",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        }
                    }

                    OutlinedTextField(
                        value = objective,
                        onValueChange = { objective = it },
                        placeholder = { Text("Learning objective (optional)…", color = TextMuted) },
                        singleLine = true,
                        colors = medicoreFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("timer_objective_input")
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PrimaryActionButton(
                            text = if (running) "Pause" else "Start focus",
                            icon = if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            onClick = { running = !running },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("timer_start_pause_button")
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SecondaryButtonSurface,
                            border = BorderStroke(1.dp, FieldBorder)
                        ) {
                            IconButton(
                                onClick = {
                                    running = false
                                    remainingSeconds = mode.defaultMinutes * 60
                                },
                                modifier = Modifier.testTag("timer_reset_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Reset timer",
                                    tint = TextPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "Tip: choose one specific learning objective before starting.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        }

        if (focusLogs.isNotEmpty()) {
            item {
                Text(
                    text = "Recent completed sessions",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }
            items(focusLogs.take(6), key = { it.id }) { log ->
                PanelCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldSuccess,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = log.objective.ifBlank { "${log.mode} session" },
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = log.mode,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        TagPill(text = "${log.durationMinutes} min", color = SkyLight)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
