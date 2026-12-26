package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.StudySession
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.PanelCard
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BorderLine
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.FieldBorder
import com.example.ui.theme.FieldSurface
import com.example.ui.theme.OnSkyButton
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import java.util.Calendar
import java.util.Locale

@Composable
fun PlannerScreen(
    sessions: List<StudySession>,
    isBusy: Boolean,
    onAddSession: (title: String, date: String, time: String, onSuccess: () -> Unit) -> Unit,
    onToggleSession: (StudySession) -> Unit,
    onDeleteSession: (String) -> Unit
) {
    val context = LocalContext.current
    val cal = remember { Calendar.getInstance() }
    var title by remember { mutableStateOf("") }
    var date by remember {
        mutableStateOf(
            String.format(
                Locale.US,
                "%04d-%02d-%02d",
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
        )
    }
    var time by remember { mutableStateOf("09:00") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                eyebrow = "Study Organization",
                title = "Study planner",
                subtitle = "Turn your syllabus into realistic, trackable sessions."
            )
        }

        item {
            PanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = SkyLight,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Add a study session",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        placeholder = { Text("e.g. Upper limb anatomy – brachial plexus", color = TextMuted) },
                        singleLine = true,
                        colors = medicoreFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("planner_title_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = FieldSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, FieldBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("planner_date_picker")
                                .clickable {
                                    val c = Calendar.getInstance()
                                    DatePickerDialog(
                                        context,
                                        { _, y, m, d ->
                                            date = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)
                                        },
                                        c.get(Calendar.YEAR),
                                        c.get(Calendar.MONTH),
                                        c.get(Calendar.DAY_OF_MONTH)
                                    ).show()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Outlined.CalendarMonth, null, tint = SkyLight, modifier = Modifier.size(18.dp))
                                Text(date, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            }
                        }

                        Surface(
                            color = FieldSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, FieldBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("planner_time_picker")
                                .clickable {
                                    TimePickerDialog(
                                        context,
                                        { _, h, min ->
                                            time = String.format(Locale.US, "%02d:%02d", h, min)
                                        },
                                        9,
                                        0,
                                        true
                                    ).show()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Outlined.Schedule, null, tint = SkyLight, modifier = Modifier.size(18.dp))
                                Text(time, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            }
                        }
                    }

                    PrimaryActionButton(
                        text = if (isBusy) "Saving…" else "Add session",
                        enabled = title.isNotBlank() && !isBusy,
                        onClick = {
                            onAddSession(title, date, time) { title = "" }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("planner_add_button")
                    )
                }
            }
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Outlined.CalendarMonth, null, tint = SkyLight, modifier = Modifier.size(18.dp))
                Text(
                    text = "Your schedule",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = "(${sessions.size})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            }
        }

        if (sessions.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Outlined.CalendarMonth,
                    title = stringResource(R.string.empty_planner_title),
                    description = stringResource(R.string.empty_planner_desc)
                )
            }
        } else {
            items(sessions, key = { it.id }) { session ->
                Surface(
                    color = Color.White.copy(alpha = 0.03f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (session.completed) EmeraldSuccess.copy(alpha = 0.25f) else BorderLine
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = session.completed,
                            onCheckedChange = { onToggleSession(session) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = EmeraldSuccess,
                                uncheckedColor = TextMuted,
                                checkmarkColor = OnSkyButton
                            )
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = session.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    textDecoration = if (session.completed) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = if (session.completed) TextMuted else TextPrimary
                            )
                            Text(
                                text = "${session.date} · ${session.time}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (session.completed) TextMuted.copy(alpha = 0.7f) else SkyLight
                            )
                        }
                        IconButton(
                            onClick = { onDeleteSession(session.id) },
                            modifier = Modifier.testTag("delete_session_${session.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Delete session",
                                tint = TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
