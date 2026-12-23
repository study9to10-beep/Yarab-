package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AssameseRoastEngine
import com.example.data.DateKeyUtils
import com.example.data.StudyDashboardStats
import com.example.data.StudyTopic
import com.example.data.TopicAccent
import com.example.ui.components.ColorDot
import com.example.ui.components.GamosaRule
import com.example.ui.components.LedgerCard
import com.example.ui.components.rawAccentColor
import com.example.ui.components.topicAccentColor

@Composable
fun TopicsScreen(
    topics: List<StudyTopic>,
    stats: StudyDashboardStats,
    onAddTopic: (name: String, category: String, targetMinutes: Int, accent: TopicAccent) -> Unit,
    onUpdateTopic: (id: String, name: String, category: String, targetMinutes: Int, accent: TopicAccent, archived: Boolean) -> Unit,
    onToggleArchive: (StudyTopic) -> Unit,
    onDeleteTopic: (StudyTopic) -> Unit,
    onStudyTopic: (StudyTopic) -> Unit,
    modifier: Modifier = Modifier
) {
    var showArchived by remember { mutableStateOf(false) }
    var editorTarget by remember { mutableStateOf<StudyTopic?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var deleteConfirmTarget by remember { mutableStateOf<StudyTopic?>(null) }

    val filtered = topics.filter { if (showArchived) true else !it.archived }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Study Topics",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Customize subjects and daily minute targets",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = { showCreateDialog = true },
                        shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("add_topic_button")
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New")
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                GamosaRule()
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !showArchived,
                        onClick = { showArchived = false },
                        label = { Text("Active (${topics.count { !it.archived }})") },
                        modifier = Modifier.testTag("filter_active_topics")
                    )
                    FilterChip(
                        selected = showArchived,
                        onClick = { showArchived = true },
                        label = { Text("All (${topics.size})") },
                        modifier = Modifier.testTag("filter_all_topics")
                    )
                }
            }

            if (filtered.isEmpty()) {
                item {
                    LedgerCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoStories,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("No topics yet", style = MaterialTheme.typography.titleLarge)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Create subjects like Assamese, Organic Chemistry, or Aptitude to track your progress.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = { showCreateDialog = true },
                                modifier = Modifier.testTag("topics_empty_add_button")
                            ) {
                                Text(stringResource(R.string.add_topic))
                            }
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { topic ->
                    val todayMins = stats.todayByTopic[topic.id] ?: 0
                    val target = topic.targetMinutesPerDay.toInt().coerceAtLeast(1)
                    val progress = (todayMins.toFloat() / target.toFloat()).coerceIn(0f, 1f)
                    val accent = topicAccentColor(TopicAccent.fromRaw(topic.accentKey))

                    LedgerCard(
                        modifier = Modifier.animateItem(),
                        containerColor = if (topic.archived) {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ColorDot(color = accent, size = 12.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = topic.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${topic.category}${if (topic.archived) " • Archived" else ""}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (!topic.archived) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    IconButton(
                                        onClick = { onStudyTopic(topic) },
                                        modifier = Modifier.testTag("study_topic_btn_${topic.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.PlayArrow,
                                            contentDescription = "Study ${topic.name}",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Today: ${todayMins}m / ${target}m goal",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Total: ${DateKeyUtils.formatMinutes(topic.totalMinutes.toInt())} (${topic.sessionsCount}×)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            color = if (progress >= 1f) MaterialTheme.colorScheme.tertiary else accent,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            IconButton(
                                onClick = { editorTarget = topic },
                                modifier = Modifier.testTag("edit_topic_${topic.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = stringResource(R.string.cd_edit_item),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            IconButton(
                                onClick = { onToggleArchive(topic) },
                                modifier = Modifier.testTag("archive_topic_${topic.id}")
                            ) {
                                Icon(
                                    imageVector = if (topic.archived) Icons.Outlined.Unarchive else Icons.Outlined.Archive,
                                    contentDescription = stringResource(R.string.cd_archive_topic),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            IconButton(
                                onClick = { deleteConfirmTarget = topic },
                                modifier = Modifier.testTag("delete_topic_${topic.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = stringResource(R.string.cd_delete_item),
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showCreateDialog) {
        TopicEditorDialog(
            initialTopic = null,
            onDismiss = { showCreateDialog = false },
            onSave = { name, category, target, accent ->
                onAddTopic(name, category, target, accent)
                showCreateDialog = false
            }
        )
    }

    editorTarget?.let { target ->
        TopicEditorDialog(
            initialTopic = target,
            onDismiss = { editorTarget = null },
            onSave = { name, category, goalMins, accent ->
                onUpdateTopic(target.id, name, category, goalMins, accent, target.archived)
                editorTarget = null
            }
        )
    }

    deleteConfirmTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteConfirmTarget = null },
            title = { Text("Delete Topic?") },
            text = { Text("Remove \"${target.name}\" from your topic list? Past logged sessions stay in your chronicle.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteTopic(target)
                        deleteConfirmTarget = null
                    },
                    modifier = Modifier.testTag("confirm_delete_topic_button")
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmTarget = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun TopicEditorDialog(
    initialTopic: StudyTopic?,
    onDismiss: () -> Unit,
    onSave: (name: String, category: String, targetMinutes: Int, accent: TopicAccent) -> Unit
) {
    var name by remember { mutableStateOf(initialTopic?.name ?: "") }
    var category by remember { mutableStateOf(initialTopic?.category ?: AssameseRoastEngine.topicCategories.first()) }
    var targetText by remember { mutableStateOf((initialTopic?.targetMinutesPerDay ?: 45L).toString()) }
    var accent by remember { mutableStateOf(TopicAccent.fromRaw(initialTopic?.accentKey)) }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialTopic == null) "Add Study Topic" else "Edit Study Topic") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it.take(80)
                        validationError = null
                    },
                    label = { Text("Topic Name") },
                    placeholder = { Text("e.g. Organic Chemistry") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("topic_name_input")
                )
                Text("Category", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AssameseRoastEngine.topicCategories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = it.filter { ch -> ch.isDigit() }.take(3) },
                    label = { Text("Daily Target (minutes)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("topic_target_input")
                )
                Text("Ledger Ink Color", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TopicAccent.entries.forEach { option ->
                        val color = rawAccentColor(option)
                        val selected = accent == option
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                                    shape = CircleShape
                                )
                                .clickable { accent = option }
                        )
                    }
                }
                validationError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val clean = name.trim()
                    val mins = targetText.toIntOrNull() ?: 0
                    if (clean.isEmpty()) {
                        validationError = "Please enter a topic name."
                        return@Button
                    }
                    if (mins !in 5..480) {
                        validationError = "Daily target must be between 5 and 480 minutes."
                        return@Button
                    }
                    onSave(clean, category, mins, accent)
                },
                modifier = Modifier.testTag("save_topic_dialog_button")
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
