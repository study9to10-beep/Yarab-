package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DateKeyUtils
import com.example.data.StudyTopic
import com.example.ui.TimerMode
import com.example.ui.TimerUiState
import com.example.ui.components.GamosaRule
import com.example.ui.components.LedgerCard
import com.example.ui.theme.AssameseFontFamily

@Composable
fun TimerScreen(
    topics: List<StudyTopic>,
    timerState: TimerUiState,
    onSelectTopic: (String) -> Unit,
    onSetMode: (TimerMode) -> Unit,
    onSetPreset: (Int) -> Unit,
    onStartOrResume: () -> Unit,
    onPause: () -> Unit,
    onReset: () -> Unit,
    onSaveTimerSession: (note: String) -> Unit,
    onManualLog: (topic: StudyTopic, minutes: Int, note: String) -> Unit,
    onOpenTopics: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTopics = topics.filterNot { it.archived }
    val selectedTopic = activeTopics.firstOrNull { it.id == timerState.selectedTopicId } ?: activeTopics.firstOrNull()
    var showSaveDialog by remember { mutableStateOf(false) }
    var showManualDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Study Desk",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Track live focus sessions or log offline study time",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            GamosaRule()
            Spacer(modifier = Modifier.height(16.dp))

            // Mode Switch
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = timerState.mode == TimerMode.FOCUS,
                    onClick = { onSetMode(TimerMode.FOCUS) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    enabled = !timerState.running,
                    modifier = Modifier.testTag("timer_mode_focus")
                ) {
                    Text("Focus Timer")
                }
                SegmentedButton(
                    selected = timerState.mode == TimerMode.STOPWATCH,
                    onClick = { onSetMode(TimerMode.STOPWATCH) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    enabled = !timerState.running,
                    modifier = Modifier.testTag("timer_mode_stopwatch")
                ) {
                    Text("Stopwatch")
                }
            }

            if (timerState.mode == TimerMode.FOCUS) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    listOf(15, 25, 45, 60, 90).forEach { mins ->
                        FilterChip(
                            selected = timerState.focusPresetMinutes == mins,
                            onClick = { onSetPreset(mins) },
                            enabled = !timerState.running,
                            label = { Text("${mins}m") },
                            modifier = Modifier.testTag("timer_preset_$mins")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Classic Brass & Crimson Timer Dial
            val trackColor = MaterialTheme.colorScheme.surfaceVariant
            val outerRingColor = MaterialTheme.colorScheme.outline
            val arcColor = if (timerState.running) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
            val animatedDialProgress by androidx.compose.animation.core.animateFloatAsState(
                targetValue = timerState.progress,
                animationSpec = androidx.compose.animation.core.spring(
                    dampingRatio = 0.85f,
                    stiffness = androidx.compose.animation.core.Spring.StiffnessLow
                ),
                label = "timer_dial_progress"
            )

            Box(
                modifier = Modifier.size(236.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 11.dp.toPx()
                    val inset = stroke / 2f + 10.dp.toPx()
                    val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)

                    // Outer classic hairline ring
                    drawCircle(
                        color = outerRingColor,
                        radius = size.minDimension / 2f - 2.dp.toPx(),
                        style = Stroke(width = 1.dp.toPx())
                    )
                    // Inner track
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    // Progress arc
                    drawArc(
                        color = arcColor,
                        startAngle = -90f,
                        sweepAngle = animatedDialProgress * 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = DateKeyUtils.formatClock(timerState.displaySeconds),
                        style = MaterialTheme.typography.displayLarge,
                        fontSize = 42.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = when {
                            timerState.running -> "IN PROGRESS"
                            timerState.hasStarted -> "PAUSED"
                            else -> selectedTopic?.name ?: "SELECT TOPIC"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (timerState.running) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Topic selector
            if (activeTopics.isEmpty()) {
                LedgerCard(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Add a study topic to start tracking time.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onOpenTopics) { Text("Add Topic") }
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Topic",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        activeTopics.forEach { topic ->
                            FilterChip(
                                selected = topic.id == selectedTopic?.id,
                                onClick = { onSelectTopic(topic.id) },
                                label = { Text(topic.name) },
                                modifier = Modifier.testTag("timer_topic_chip_${topic.id}")
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Main Timer Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onReset,
                    enabled = timerState.elapsedSeconds > 0 || timerState.running,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("timer_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Replay,
                        contentDescription = stringResource(R.string.cd_reset_timer),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Button(
                    onClick = { if (timerState.running) onPause() else onStartOrResume() },
                    enabled = activeTopics.isNotEmpty(),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (timerState.running) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("timer_start_pause_button")
                ) {
                    Icon(
                        imageVector = if (timerState.running) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            timerState.running -> "Pause"
                            timerState.hasStarted -> "Resume"
                            else -> "Start Study"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Button(
                    onClick = { showSaveDialog = true },
                    enabled = timerState.elapsedSeconds > 0 && selectedTopic != null,
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("timer_save_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = stringResource(R.string.cd_save_session),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = { showManualDialog = true },
                enabled = activeTopics.isNotEmpty(),
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("manual_log_button")
            ) {
                Icon(Icons.Outlined.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Log Offline Study Time")
            }

            if (timerState.activeRoastLine.isNotBlank()) {
                Spacer(modifier = Modifier.height(18.dp))
                LedgerCard(
                    containerColor = if (timerState.running) {
                        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    },
                    borderColor = MaterialTheme.colorScheme.outline
                ) {
                    Text(
                        text = if (timerState.running) "STUDYING NOW" else "PAUSED • গালি ALERT",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (timerState.running) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "“${timerState.activeRoastLine}”",
                        fontFamily = AssameseFontFamily,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        fontStyle = FontStyle.Normal,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Start
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showSaveDialog && selectedTopic != null) {
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Study Session") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${DateKeyUtils.formatMinutes(timerState.loggedMinutesCandidate)} on ${selectedTopic.name}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it.take(300) },
                        label = { Text("What did you cover? (Optional)") },
                        placeholder = { Text("e.g. Chapter 4 solved examples") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("session_note_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveTimerSession(note)
                        showSaveDialog = false
                    },
                    modifier = Modifier.testTag("confirm_save_session_button")
                ) {
                    Text(stringResource(R.string.log_session))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    if (showManualDialog && selectedTopic != null) {
        var minsText by remember { mutableStateOf("30") }
        var note by remember { mutableStateOf("") }
        var chosenTopic by remember { mutableStateOf(selectedTopic) }
        var err by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showManualDialog = false },
            title = { Text("Log Offline Session") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        activeTopics.forEach { t ->
                            FilterChip(
                                selected = t.id == chosenTopic.id,
                                onClick = { chosenTopic = t },
                                label = { Text(t.name) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = minsText,
                        onValueChange = {
                            minsText = it.filter { ch -> ch.isDigit() }.take(3)
                            err = null
                        },
                        label = { Text("Minutes Studied") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("manual_minutes_input")
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it.take(300) },
                        label = { Text("Notes (Optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    err?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val mins = minsText.toIntOrNull() ?: 0
                        if (mins !in 1..720) {
                            err = "Enter between 1 and 720 minutes."
                            return@Button
                        }
                        onManualLog(chosenTopic, mins, note)
                        showManualDialog = false
                    },
                    modifier = Modifier.testTag("confirm_manual_log_button")
                ) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showManualDialog = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
}
