package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class RoastIntensity(
    val labelEn: String,
    val labelAs: String,
    val description: String
) {
    MILD("Mild", "নৰম গালি", "Playful teasing and gentle nudges"),
    SPICY("Spicy", "জ্বলা গালি", "Sharp sarcasm and rival comparisons"),
    SAVAGE("Gali Mode", "কঢ়া গালি", "Peak tough-love Assamese local slang");

    companion object {
        fun fromRaw(raw: String?): RoastIntensity =
            entries.firstOrNull { it.name == raw } ?: SPICY
    }
}

enum class ScriptMode(val label: String, val subtitle: String) {
    ASSAMESE("অসমীয়া", "Assamese script only"),
    BOTH("অসমীয়া + EN", "Script with Romanized guide"),
    ROMAN("Romanized", "English alphabet Axomiya");

    companion object {
        fun fromRaw(raw: String?): ScriptMode =
            entries.firstOrNull { it.name == raw } ?: BOTH
    }
}

enum class TopicAccent(val label: String) {
    CRIMSON("Crimson"),
    BRASS("Muga Gold"),
    FOREST("Tea Green"),
    SLATE("Ink Slate"),
    PLUM("Heritage Plum");

    companion object {
        fun fromRaw(raw: String?): TopicAccent =
            entries.firstOrNull { it.name == raw } ?: CRIMSON
    }
}

data class UserSettings(
    val displayName: String = "বন্ধু",
    val dailyGoalMinutes: Long = 120L,
    val roastIntensity: String = RoastIntensity.SAVAGE.name,
    val scriptMode: String = ScriptMode.BOTH.name,
    val rivalName: String = "বৰুৱাৰ ল'ৰা",
    val remindersEnabled: Boolean = true,
    val reminderHour: Long = 19L,
    val reminderMinute: Long = 0L,
    val reminderIntervalHours: Long = 3L,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class StudyTopic(
    val id: String = "",
    val name: String = "",
    val category: String = "General",
    val targetMinutesPerDay: Long = 45L,
    val totalMinutes: Long = 0L,
    val sessionsCount: Long = 0L,
    val lastStudiedDate: String = "",
    val accentKey: String = TopicAccent.CRIMSON.name,
    val archived: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class StudySession(
    val id: String = "",
    val topicId: String = "",
    val topicName: String = "",
    val durationMinutes: Long = 0L,
    val dateKey: String = "",
    val note: String = "",
    val roastUsed: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class CustomRoast(
    val id: String = "",
    val assameseText: String = "",
    val romanText: String = "",
    val comparisonLabel: String = "",
    val intensity: String = RoastIntensity.SAVAGE.name,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class RoastMessage(
    val id: String,
    val assameseText: String,
    val romanText: String,
    val comparisonBadge: String,
    val intensity: RoastIntensity,
    val isCustom: Boolean = false
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class DailyBarPoint(
    val dateKey: String,
    val dayLabel: String,
    val minutes: Int
)

data class StudyDashboardStats(
    val todayMinutes: Int = 0,
    val weekMinutes: Int = 0,
    val totalMinutes: Int = 0,
    val totalSessions: Int = 0,
    val currentStreakDays: Int = 0,
    val bestDayMinutes: Int = 0,
    val dailyGoalMinutes: Int = 120,
    val todayByTopic: Map<String, Int> = emptyMap(),
    val lastSevenDays: List<DailyBarPoint> = emptyList(),
    val categoryTotals: List<Pair<String, Int>> = emptyList()
)

object DateKeyUtils {
    private val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val shortDayFormatter = SimpleDateFormat("EEE", Locale.US)

    fun todayKey(): String = formatter.format(Date())

    fun keyDaysAgo(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return formatter.format(cal.time)
    }

    fun shortDayLabel(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return shortDayFormatter.format(cal.time)
    }

    fun computeStreak(sessions: List<StudySession>): Int {
        if (sessions.isEmpty()) return 0
        val activeDates = sessions.map { it.dateKey }.toSet()
        var streak = 0
        var offset = 0
        if (!activeDates.contains(todayKey())) {
            if (activeDates.contains(keyDaysAgo(1))) {
                offset = 1
            } else {
                return 0
            }
        }
        while (activeDates.contains(keyDaysAgo(offset))) {
            streak++
            offset++
        }
        return streak
    }

    fun formatMinutes(minutes: Int): String {
        if (minutes < 60) return "${minutes}m"
        val h = minutes / 60
        val m = minutes % 60
        return if (m == 0) "${h}h" else "${h}h ${m}m"
    }

    fun formatClock(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val hrs = safe / 3600
        val mins = (safe % 3600) / 60
        val secs = safe % 60
        return if (hrs > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hrs, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d", mins, secs)
        }
    }
}
