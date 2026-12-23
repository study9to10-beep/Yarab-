package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DateKeyUtils
import com.example.data.RoastMessage
import com.example.data.ScriptMode
import com.example.data.StudyDashboardStats
import com.example.data.StudySession
import com.example.data.StudyTopic
import com.example.data.TopicAccent
import com.example.data.UserSettings
import com.example.ui.components.ClassicProgressRing
import com.example.ui.components.ColorDot
import com.example.ui.components.GamosaRule
import com.example.ui.components.LedgerCard
import com.example.ui.components.RoastQuoteCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.WeeklyStudyBarChart
import com.example.ui.components.topicAccentColor
import com.example.ui.theme.AssameseFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    settings: UserSettings,
    topics: List<StudyTopic>,
    sessions: List<StudySession>,
    stats: StudyDashboardStats,
    currentRoast: RoastMessage,
    onNextRoast: () -> Unit,
    onNotifyNow: () -> Unit,
    onStartStudyTopic: (StudyTopic) -> Unit,
    onOpenTopics: () -> Unit,
    onOpenTimer: () -> Unit,
    onDeleteSession: (StudySession) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTopics = topics.filterNot { it.archived }
    val scriptMode = ScriptMode.fromRaw(settings.scriptMode)
    val goalProgress = (stats.todayMinutes.toFloat() / stats.dailyGoalMinutes.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val todayLabel = SimpleDateFormat("EEEE, d MMM yyyy", Locale.US).format(Date())

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Classic Editorial Masthead
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = todayLabel.uppercase(Locale.US),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Porha Guru",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "নমস্কাৰ, ${settings.displayName}",
                            fontFamily = AssameseFontFamily,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                    ) {
                        IconButton(
                            onClick = onNotifyNow,
                            modifier = Modifier.testTag("masthead_notify_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NotificationsActive,
                                contentDescription = stringResource(R.string.cd_send_notification),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                GamosaRule()
            }

            // Classic Hero Desk Banner with Today's Progress Overlay
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.height(152.dp).fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_study_banner_1797994299729),
                            contentDescription = stringResource(R.string.cd_study_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xD91E1510),
                                            Color(0xAA1E1510),
                                            Color(0x441E1510)
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "DAILY STUDY LEDGER",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFE5B95C),
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${DateKeyUtils.formatMinutes(stats.todayMinutes)} of ${DateKeyUtils.formatMinutes(stats.dailyGoalMinutes)}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color(0xFFFFFDF8)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                val remaining = (stats.dailyGoalMinutes - stats.todayMinutes).coerceAtLeast(0)
                                Text(
                                    text = if (remaining == 0) "Target conquered! Great discipline."
                                    else "${DateKeyUtils.formatMinutes(remaining)} left • Beat ${settings.rivalName}",
                                    fontFamily = AssameseFontFamily,
                                    fontSize = 12.sp,
                                    color = Color(0xFFF2EADF),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            ClassicProgressRing(
                                progress = goalProgress,
                                centerTitle = "${(goalProgress * 100).toInt()}%",
                                centerSubtitle = "TODAY",
                                size = 90.dp,
                                strokeWidth = 7.dp,
                                trackColor = Color(0x44FFFFFF),
                                progressColor = if (goalProgress >= 1f) Color(0xFF82C49A) else Color(0xFFE5B95C)
                            )
                        }
                    }
                }
            }

            // Assamese Roast & Comparison Card
            item {
                RoastQuoteCard(
                    roast = currentRoast,
                    scriptMode = scriptMode,
                    onNextRoast = onNextRoast,
                    onNotifyNow = onNotifyNow
                )
            }

            // 2x2 Classic Stats Ledger Grid
            item {
                SectionHeader(
                    title = "Study Overview",
                    subtitle = "Your consistency at a glance"
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatLedgerCell(
                        icon = Icons.Outlined.Schedule,
                        label = "Today",
                        value = DateKeyUtils.formatMinutes(stats.todayMinutes),
                        sub = "${(goalProgress * 100).toInt()}% of goal",
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    StatLedgerCell(
                        icon = Icons.Outlined.LocalFireDepartment,
                        label = "Streak",
                        value = "${stats.currentStreakDays}d",
                        sub = if (stats.currentStreakDays > 0) "Keep going!" else "Start today",
                        accent = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatLedgerCell(
                        icon = Icons.Outlined.CalendarToday,
                        label = "This Week",
                        value = DateKeyUtils.formatMinutes(stats.weekMinutes),
                        sub = "Best: ${DateKeyUtils.formatMinutes(stats.bestDayMinutes)}",
                        accent = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f)
                    )
                    StatLedgerCell(
                        icon = Icons.Outlined.AutoStories,
                        label = "Lifetime",
                        value = DateKeyUtils.formatMinutes(stats.totalMinutes),
                        sub = "${stats.totalSessions} sessions",
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 7-Day Study Ledger Chart
            item {
                LedgerCard {
                    SectionHeader(
                        title = "7-Day Chronicle",
                        subtitle = "Dashed line marks your ${DateKeyUtils.formatMinutes(stats.dailyGoalMinutes)} daily goal"
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    WeeklyStudyBarChart(
                        days = stats.lastSevenDays,
                        goalMinutes = stats.dailyGoalMinutes
                    )
                }
            }

            // Active Topics Preview
            item {
                SectionHeader(
                    title = "Active Topics",
                    subtitle = "${activeTopics.size} custom subjects",
                    trailing = {
                        TextButton(
                            onClick = onOpenTopics,
                            modifier = Modifier.testTag("dashboard_manage_topics_button")
                        ) {
                            Text("Manage")
                        }
                    }
                )
            }

            if (activeTopics.isEmpty()) {
                item {
                    LedgerCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoStories,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Your ledger has no study topics yet",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Add your subjects so roasts can call them out by name.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = onOpenTopics,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.testTag("empty_add_topic_button")
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.add_topic))
                            }
                        }
                    }
                }
            } else {
                items(activeTopics.take(4), key = { "dash_topic_${it.id}" }) { topic ->
                    val todayMins = stats.todayByTopic[topic.id] ?: 0
                    val target = topic.targetMinutesPerDay.toInt().coerceAtLeast(1)
                    val progress = (todayMins.toFloat() / target.toFloat()).coerceIn(0f, 1f)
                    val accent = topicAccentColor(TopicAccent.fromRaw(topic.accentKey))

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outline),
                        tonalElevation = 1.dp,
                        modifier = Modifier
                            .animateItem()
                            .fillMaxWidth()
                            .clickable { onStartStudyTopic(topic) }
                            .testTag("dashboard_topic_card_${topic.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ColorDot(color = accent, size = 12.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = topic.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${todayMins}m / ${target}m",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (progress >= 1f) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { progress },
                                    color = if (progress >= 1f) MaterialTheme.colorScheme.tertiary else accent,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            IconButton(
                                onClick = { onStartStudyTopic(topic) },
                                modifier = Modifier.testTag("quick_study_topic_${topic.id}")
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
            }

            // Recent Sessions Ledger
            if (sessions.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Recent Entries",
                        subtitle = "Last logged study sessions",
                        trailing = {
                            TextButton(onClick = onOpenTimer) {
                                Text("Log Time")
                            }
                        }
                    )
                }
                item {
                    LedgerCard {
                        sessions.take(5).forEachIndexed { index, session ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = session.topicName,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val subtitle = buildString {
                                        append(session.dateKey)
                                        if (session.note.isNotBlank()) {
                                            append(" • ")
                                            append(session.note)
                                        }
                                    }
                                    Text(
                                        text = subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = DateKeyUtils.formatMinutes(session.durationMinutes.toInt()),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                                IconButton(
                                    onClick = { onDeleteSession(session) },
                                    modifier = Modifier.testTag("delete_session_${session.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = stringResource(R.string.cd_delete_item),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            if (index < sessions.take(5).lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun StatLedgerCell(
    icon: ImageVector,
    label: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label.uppercase(Locale.US),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.6.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
