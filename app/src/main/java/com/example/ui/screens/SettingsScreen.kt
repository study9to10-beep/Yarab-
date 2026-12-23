package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AssameseRoastEngine
import com.example.data.DateKeyUtils
import com.example.data.RoastIntensity
import com.example.data.ScriptMode
import com.example.data.UserSettings
import com.example.notifications.RoastNotificationManager
import com.example.ui.components.GamosaRule
import com.example.ui.components.LedgerCard
import com.example.ui.theme.AssameseFontFamily
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: UserSettings,
    onSaveSettings: (
        displayName: String,
        dailyGoalMinutes: Int,
        roastIntensity: RoastIntensity,
        scriptMode: ScriptMode,
        rivalName: String,
        remindersEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int,
        reminderIntervalHours: Int
    ) -> Unit,
    onTestNotification: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    var displayName by remember(settings) { mutableStateOf(settings.displayName) }
    var rivalName by remember(settings) { mutableStateOf(settings.rivalName) }
    var dailyGoal by remember(settings) { mutableIntStateOf(settings.dailyGoalMinutes.toInt().coerceIn(15, 480)) }
    var intensity by remember(settings) { mutableStateOf(RoastIntensity.fromRaw(settings.roastIntensity)) }
    var scriptMode by remember(settings) { mutableStateOf(ScriptMode.fromRaw(settings.scriptMode)) }
    var remindersEnabled by remember(settings) { mutableStateOf(settings.remindersEnabled) }
    var reminderHour by remember(settings) { mutableIntStateOf(settings.reminderHour.toInt().coerceIn(0, 23)) }
    var reminderMinute by remember(settings) { mutableIntStateOf(settings.reminderMinute.toInt().coerceIn(0, 59)) }
    var intervalHours by remember(settings) { mutableIntStateOf(settings.reminderIntervalHours.toInt().coerceIn(1, 24)) }
    var hasPermission by remember { mutableStateOf(RoastNotificationManager.hasNotificationPermission(context)) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (granted) onTestNotification()
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Tune your Assamese roast intensity & notification schedule",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            GamosaRule()

            // Personalization Ledger Card
            LedgerCard {
                Text(
                    text = "Personalization",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it.take(60) },
                    label = { Text("Your Name / Nickname (used in roasts)") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_name_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = rivalName,
                    onValueChange = { rivalName = it.take(40) },
                    label = { Text("Comparison Rival (তুলনাৰ বাবে)") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_rival_input")
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AssameseRoastEngine.rivalPresets.forEach { preset ->
                        FilterChip(
                            selected = rivalName == preset,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                rivalName = preset
                            },
                            label = {
                                Text(preset, fontFamily = AssameseFontFamily, fontSize = 12.sp)
                            }
                        )
                    }
                }
            }

            // Roast Style Card
            LedgerCard {
                Text(
                    text = "Assamese Roast Style",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Intensity Level", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RoastIntensity.entries.forEach { level ->
                        FilterChip(
                            selected = intensity == level,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                intensity = level
                            },
                            label = { Text("${level.labelAs} • ${level.labelEn}") },
                            modifier = Modifier.testTag("settings_intensity_${level.name.lowercase()}")
                        )
                    }
                }
                Text(
                    text = intensity.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text("Language Script", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ScriptMode.entries.forEach { mode ->
                        FilterChip(
                            selected = scriptMode == mode,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                scriptMode = mode
                            },
                            label = { Text(mode.label) },
                            modifier = Modifier.testTag("settings_script_${mode.name.lowercase()}")
                        )
                    }
                }
            }

            // Daily Goal Card
            LedgerCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Daily Study Goal", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = DateKeyUtils.formatMinutes(dailyGoal),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = dailyGoal.toFloat(),
                    onValueChange = { dailyGoal = (it / 15f).roundToInt() * 15 },
                    valueRange = 15f..360f,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("settings_goal_slider")
                )
            }

            // Notification Schedule Card
            LedgerCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Roast Notifications", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = if (hasPermission) "Alerts permitted" else "Permission needed for Android 13+",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (hasPermission) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                        )
                    }
                    Switch(
                        checked = remindersEnabled,
                        onCheckedChange = { enabled ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            remindersEnabled = enabled
                            if (enabled && !hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        modifier = Modifier.testTag("settings_reminders_switch")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = String.format(Locale.US, "Starts at %02d:%02d", reminderHour, reminderMinute),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Row {
                        TextButton(onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            reminderHour = (reminderHour + 23) % 24
                        }) { Text("−1h") }
                        TextButton(onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            reminderHour = (reminderHour + 1) % 24
                        }) { Text("+1h") }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text("Repeat Frequency", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(1, 2, 3, 4, 6, 12).forEach { hrs ->
                        FilterChip(
                            selected = intervalHours == hrs,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                intervalHours = hrs
                            },
                            label = { Text("Every ${hrs}h") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onTestNotification()
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_test_notification_button")
                ) {
                    Icon(Icons.Outlined.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.test_roast_notification))
                }
            }

            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSaveSettings(
                        displayName.ifBlank { "বন্ধু" },
                        dailyGoal,
                        intensity,
                        scriptMode,
                        rivalName.ifBlank { AssameseRoastEngine.rivalPresets.first() },
                        remindersEnabled,
                        reminderHour,
                        reminderMinute,
                        intervalHours
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("settings_save_button")
            ) {
                Text("Save Preferences", style = MaterialTheme.typography.labelLarge)
            }

            // Private on-device storage note (no login required)
            LedgerCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Private On-Device Ledger",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "No sign-in required. All your topics, study logs, and Assamese roasts stay privately on this device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
