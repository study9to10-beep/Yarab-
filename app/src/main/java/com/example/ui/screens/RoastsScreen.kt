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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AssameseRoastEngine
import com.example.data.CustomRoast
import com.example.data.RoastIntensity
import com.example.data.RoastMessage
import com.example.data.ScriptMode
import com.example.data.StudyDashboardStats
import com.example.data.StudyTopic
import com.example.data.UserSettings
import com.example.ui.components.GamosaRule
import com.example.ui.components.LedgerCard
import com.example.ui.theme.AssameseFontFamily

@Composable
fun RoastsScreen(
    settings: UserSettings,
    topics: List<StudyTopic>,
    stats: StudyDashboardStats,
    customRoasts: List<CustomRoast>,
    onSendRoastNotification: (RoastMessage) -> Unit,
    onAddCustomRoast: (assamese: String, roman: String, comparison: String, intensity: RoastIntensity) -> Unit,
    onDeleteCustomRoast: (CustomRoast) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedIntensity by remember { mutableStateOf(RoastIntensity.SAVAGE) }
    var showAddDialog by remember { mutableStateOf(false) }

    val scriptMode = ScriptMode.fromRaw(settings.scriptMode)
    val primaryTopic = topics.firstOrNull { !it.archived }?.name
    val remaining = (stats.dailyGoalMinutes - stats.todayMinutes).coerceAtLeast(15)

    val builtInList = remember(selectedIntensity, settings, primaryTopic, remaining) {
        AssameseRoastEngine.getAllBuiltInForIntensity(
            intensity = selectedIntensity,
            displayName = settings.displayName,
            rivalName = settings.rivalName,
            topicName = primaryTopic,
            remainingMinutes = remaining
        )
    }
    val customFiltered = customRoasts.filter { RoastIntensity.fromRaw(it.intensity) == selectedIntensity }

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
                            text = "Roast Archive",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "অসমীয়া গালি আৰু তুলনাৰ ভঁৰাল",
                            fontFamily = AssameseFontFamily,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = { showAddDialog = true },
                        shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("add_custom_roast_button")
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Write")
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                GamosaRule()
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RoastIntensity.entries.forEach { level ->
                        FilterChip(
                            selected = selectedIntensity == level,
                            onClick = { selectedIntensity = level },
                            label = { Text("${level.labelAs} (${level.labelEn})") },
                            modifier = Modifier.testTag("roast_filter_${level.name.lowercase()}")
                        )
                    }
                }
            }

            if (customFiltered.isNotEmpty()) {
                item {
                    Text(
                        text = "YOUR CUSTOM ROASTS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        letterSpacing = 0.8.sp
                    )
                }
                items(customFiltered, key = { "custom_${it.id}" }) { custom ->
                    val message = RoastMessage(
                        id = "custom_${custom.id}",
                        assameseText = custom.assameseText,
                        romanText = custom.romanText,
                        comparisonBadge = custom.comparisonLabel.ifBlank { "Custom" },
                        intensity = RoastIntensity.fromRaw(custom.intensity),
                        isCustom = true
                    )
                    RoastListCard(
                        roast = message,
                        scriptMode = scriptMode,
                        onNotify = { onSendRoastNotification(message) },
                        onDelete = { onDeleteCustomRoast(custom) },
                        modifier = Modifier.animateItem()
                    )
                }
            }

            item {
                Text(
                    text = "CURATED ASSAMESE LIBRARY",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.8.sp
                )
            }

            items(builtInList, key = { it.id }) { roast ->
                RoastListCard(
                    roast = roast,
                    scriptMode = scriptMode,
                    onNotify = { onSendRoastNotification(roast) },
                    onDelete = null,
                    modifier = Modifier.animateItem()
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showAddDialog) {
        AddCustomRoastDialog(
            defaultIntensity = selectedIntensity,
            onDismiss = { showAddDialog = false },
            onSave = { asText, romText, comp, level ->
                onAddCustomRoast(asText, romText, comp, level)
                selectedIntensity = level
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun RoastListCard(
    roast: RoastMessage,
    scriptMode: ScriptMode,
    onNotify: () -> Unit,
    onDelete: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    LedgerCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        if (roast.isCustom) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.primaryContainer
                    )
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = roast.comparisonBadge,
                    fontFamily = AssameseFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (roast.isCustom) MaterialTheme.colorScheme.onSecondaryContainer
                    else MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Row {
                IconButton(
                    onClick = onNotify,
                    modifier = Modifier.testTag("notify_roast_${roast.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.NotificationsActive,
                        contentDescription = stringResource(R.string.cd_send_notification),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(19.dp)
                    )
                }
                if (onDelete != null) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_roast_${roast.id}")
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
        Spacer(modifier = Modifier.height(6.dp))
        if (scriptMode != ScriptMode.ROMAN) {
            Text(
                text = "“${roast.assameseText}”",
                fontFamily = AssameseFontFamily,
                fontSize = 15.sp,
                lineHeight = 23.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        if ((scriptMode == ScriptMode.BOTH || scriptMode == ScriptMode.ROMAN) && roast.romanText.isNotBlank()) {
            if (scriptMode == ScriptMode.BOTH) Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = roast.romanText,
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
                color = if (scriptMode == ScriptMode.ROMAN) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AddCustomRoastDialog(
    defaultIntensity: RoastIntensity,
    onDismiss: () -> Unit,
    onSave: (assamese: String, roman: String, comparison: String, intensity: RoastIntensity) -> Unit
) {
    var assamese by remember { mutableStateOf("") }
    var roman by remember { mutableStateOf("") }
    var comparison by remember { mutableStateOf("") }
    var intensity by remember { mutableStateOf(defaultIntensity) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_custom_roast)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Tip: Use {name}, {rival}, {topic}, or {remaining} to personalize automatically!",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                OutlinedTextField(
                    value = assamese,
                    onValueChange = {
                        assamese = it.take(280)
                        error = null
                    },
                    label = { Text("Assamese Roast / Gali Line") },
                    placeholder = { Text("ওই এলাহুৱা, {topic} পঢ়িব নে নাই?") },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_roast_assamese_input")
                )
                OutlinedTextField(
                    value = roman,
                    onValueChange = { roman = it.take(280) },
                    label = { Text("Romanized Guide (Optional)") },
                    placeholder = { Text("Oi elahuwa, {topic} porhibo ne nai?") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = comparison,
                    onValueChange = { comparison = it.take(80) },
                    label = { Text("Comparison Badge (Optional)") },
                    placeholder = { Text("e.g. বৰুৱাৰ ল'ৰা") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RoastIntensity.entries.forEach { level ->
                        FilterChip(
                            selected = intensity == level,
                            onClick = { intensity = level },
                            label = { Text(level.labelAs) }
                        )
                    }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val clean = assamese.trim()
                    if (clean.isEmpty()) {
                        error = "Write an Assamese roast line first."
                        return@Button
                    }
                    onSave(clean, roman.trim(), comparison.trim(), intensity)
                },
                modifier = Modifier.testTag("save_custom_roast_button")
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}
