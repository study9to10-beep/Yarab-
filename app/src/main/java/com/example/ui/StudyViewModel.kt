package com.example.ui

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AssameseRoastEngine
import com.example.data.CustomRoast
import com.example.data.DailyBarPoint
import com.example.data.DateKeyUtils
import com.example.data.RoastIntensity
import com.example.data.RoastMessage
import com.example.data.ScriptMode
import com.example.data.StudyDashboardStats
import com.example.data.StudyRepository
import com.example.data.StudySession
import com.example.data.StudyTopic
import com.example.data.TopicAccent
import com.example.data.UiState
import com.example.data.UserSettings
import com.example.notifications.RoastNotificationManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TimerMode { FOCUS, STOPWATCH }

data class TimerUiState(
    val selectedTopicId: String? = null,
    val mode: TimerMode = TimerMode.FOCUS,
    val focusPresetMinutes: Int = 25,
    val elapsedSeconds: Int = 0,
    val running: Boolean = false,
    val hasStarted: Boolean = false,
    val activeRoastLine: String = ""
) {
    val totalFocusSeconds: Int get() = focusPresetMinutes * 60
    val displaySeconds: Int
        get() = if (mode == TimerMode.FOCUS) (totalFocusSeconds - elapsedSeconds).coerceAtLeast(0) else elapsedSeconds
    val progress: Float
        get() = if (mode == TimerMode.FOCUS && totalFocusSeconds > 0) {
            (elapsedSeconds.toFloat() / totalFocusSeconds.toFloat()).coerceIn(0f, 1f)
        } else {
            ((elapsedSeconds % 3600) / 3600f).coerceIn(0f, 1f)
        }
    val loggedMinutesCandidate: Int
        get() = ((elapsedSeconds + 59) / 60).coerceAtLeast(1)
}

class StudyViewModel(
    private val repository: StudyRepository,
    private val appContext: Context
) : ViewModel() {

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    val settingsState: StateFlow<UiState<UserSettings>> = repository.observeSettings()
        .map<UserSettings?, UiState<UserSettings>> { loaded ->
            UiState.Success(loaded ?: UserSettings())
        }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing settings", error)
            emit(UiState.Success(UserSettings()))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Success(UserSettings()))

    val topicsState: StateFlow<UiState<List<StudyTopic>>> = repository.observeTopics()
        .map<List<StudyTopic>, UiState<List<StudyTopic>>> { UiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing topics", error)
            emit(UiState.Error(error.localizedMessage ?: "Failed to load topics"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Success(emptyList()))

    val sessionsState: StateFlow<UiState<List<StudySession>>> = repository.observeSessions()
        .map<List<StudySession>, UiState<List<StudySession>>> { UiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing sessions", error)
            emit(UiState.Error(error.localizedMessage ?: "Failed to load sessions"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Success(emptyList()))

    val customRoastsState: StateFlow<UiState<List<CustomRoast>>> = repository.observeCustomRoasts()
        .map<List<CustomRoast>, UiState<List<CustomRoast>>> { UiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing roasts", error)
            emit(UiState.Success(emptyList()))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), UiState.Success(emptyList()))

    val dashboardStats: StateFlow<StudyDashboardStats> = combine(
        sessionsState,
        topicsState,
        settingsState
    ) { sessState, topState, setState ->
        val sessions = (sessState as? UiState.Success)?.data.orEmpty()
        val topics = (topState as? UiState.Success)?.data.orEmpty()
        val goal = ((setState as? UiState.Success)?.data?.dailyGoalMinutes ?: 120L).toInt()
        computeStats(sessions, topics, goal)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), StudyDashboardStats())

    private val _currentRoast = MutableStateFlow(
        AssameseRoastEngine.pickRoast(
            intensity = RoastIntensity.SAVAGE,
            displayName = "বন্ধু",
            rivalName = AssameseRoastEngine.rivalPresets.first(),
            topicName = null,
            remainingMinutes = 120
        )
    )
    val currentRoast: StateFlow<RoastMessage> = _currentRoast.asStateFlow()

    private val _timerState = MutableStateFlow(TimerUiState())
    val timerState: StateFlow<TimerUiState> = _timerState.asStateFlow()

    private var timerJob: Job? = null
    private var roastInitialized = false

    init {
        viewModelScope.launch {
            repository.ensureDefaultSettings()
        }
        viewModelScope.launch {
            combine(settingsState, topicsState, customRoastsState, dashboardStats) { setS, topS, rS, stats ->
                Triple(setS, topS, rS) to stats
            }.collect { (triple, stats) ->
                val settings = (triple.first as? UiState.Success)?.data ?: return@collect
                val topics = (triple.second as? UiState.Success)?.data.orEmpty().filterNot { it.archived }
                val custom = (triple.third as? UiState.Success)?.data.orEmpty()
                val remaining = (stats.dailyGoalMinutes - stats.todayMinutes).coerceAtLeast(15)
                val primaryTopic = topics.firstOrNull()?.name

                RoastNotificationManager.cacheAndSyncSchedule(
                    context = appContext,
                    settings = settings,
                    topTopicName = primaryTopic,
                    remainingMinutes = remaining
                )

                if (!roastInitialized) {
                    roastInitialized = true
                    _currentRoast.value = AssameseRoastEngine.pickRoast(
                        intensity = RoastIntensity.fromRaw(settings.roastIntensity),
                        displayName = settings.displayName,
                        rivalName = settings.rivalName,
                        topicName = primaryTopic,
                        remainingMinutes = remaining,
                        customRoasts = custom
                    )
                }

                if (_timerState.value.selectedTopicId == null && topics.isNotEmpty()) {
                    _timerState.value = _timerState.value.copy(selectedTopicId = topics.first().id)
                }
            }
        }
    }

    private fun computeStats(
        sessions: List<StudySession>,
        topics: List<StudyTopic>,
        dailyGoalMinutes: Int
    ): StudyDashboardStats {
        val todayKey = DateKeyUtils.todayKey()
        val minutesByDate = mutableMapOf<String, Int>()
        val todayByTopic = mutableMapOf<String, Int>()
        val topicCategoryMap = topics.associate { it.id to it.category }
        val categoryTotals = mutableMapOf<String, Int>()

        var totalMinutes = 0
        sessions.forEach { s ->
            val mins = s.durationMinutes.toInt().coerceAtLeast(0)
            totalMinutes += mins
            minutesByDate[s.dateKey] = (minutesByDate[s.dateKey] ?: 0) + mins
            if (s.dateKey == todayKey) {
                todayByTopic[s.topicId] = (todayByTopic[s.topicId] ?: 0) + mins
            }
            val category = topicCategoryMap[s.topicId] ?: "General"
            categoryTotals[category] = (categoryTotals[category] ?: 0) + mins
        }

        val last7 = (6 downTo 0).map { daysAgo ->
            val key = DateKeyUtils.keyDaysAgo(daysAgo)
            DailyBarPoint(
                dateKey = key,
                dayLabel = DateKeyUtils.shortDayLabel(daysAgo),
                minutes = minutesByDate[key] ?: 0
            )
        }

        val todayMinutes = minutesByDate[todayKey] ?: 0
        val weekMinutes = last7.sumOf { it.minutes }
        val bestDay = minutesByDate.values.maxOrNull() ?: 0
        val streak = DateKeyUtils.computeStreak(sessions)

        return StudyDashboardStats(
            todayMinutes = todayMinutes,
            weekMinutes = weekMinutes,
            totalMinutes = totalMinutes,
            totalSessions = sessions.size,
            currentStreakDays = streak,
            bestDayMinutes = bestDay,
            dailyGoalMinutes = dailyGoalMinutes.coerceAtLeast(15),
            todayByTopic = todayByTopic,
            lastSevenDays = last7,
            categoryTotals = categoryTotals.entries
                .sortedByDescending { it.value }
                .map { it.key to it.value }
        )
    }

    fun nextRoast(topicOverride: String? = null) {
        val settings = (settingsState.value as? UiState.Success)?.data ?: UserSettings()
        val topics = (topicsState.value as? UiState.Success)?.data.orEmpty().filterNot { it.archived }
        val custom = (customRoastsState.value as? UiState.Success)?.data.orEmpty()
        val stats = dashboardStats.value
        val remaining = (stats.dailyGoalMinutes - stats.todayMinutes).coerceAtLeast(15)
        val topicName = topicOverride
            ?: topics.firstOrNull { it.id == _timerState.value.selectedTopicId }?.name
            ?: topics.firstOrNull()?.name

        _currentRoast.value = AssameseRoastEngine.pickRoast(
            intensity = RoastIntensity.fromRaw(settings.roastIntensity),
            displayName = settings.displayName,
            rivalName = settings.rivalName,
            topicName = topicName,
            remainingMinutes = remaining,
            customRoasts = custom,
            excludeId = _currentRoast.value.id
        )
    }

    fun sendRoastNotification(roastOverride: RoastMessage? = null) {
        val settings = (settingsState.value as? UiState.Success)?.data ?: UserSettings()
        val scriptMode = ScriptMode.fromRaw(settings.scriptMode)
        val roast = roastOverride ?: _currentRoast.value
        val posted = RoastNotificationManager.showRoastNotification(appContext, roast, scriptMode)
        if (posted) {
            emitMessage("Roast notification sent in Assamese!")
        } else {
            emitMessage("Enable notification permission to receive Assamese roast alerts.")
        }
    }

    fun addTopic(name: String, category: String, targetMinutes: Int, accent: TopicAccent) {
        viewModelScope.launch {
            repository.addTopic(name, category, targetMinutes, accent)
                .onSuccess { newId ->
                    if (_timerState.value.selectedTopicId == null) {
                        _timerState.value = _timerState.value.copy(selectedTopicId = newId)
                    }
                    emitMessage("Added topic \"$name\"")
                }
                .onFailure { emitMessage(it.localizedMessage ?: "Could not add topic") }
        }
    }

    fun updateTopic(
        topicId: String,
        name: String,
        category: String,
        targetMinutes: Int,
        accent: TopicAccent,
        archived: Boolean
    ) {
        viewModelScope.launch {
            repository.updateTopic(topicId, name, category, targetMinutes, accent, archived)
                .onSuccess { emitMessage("Updated \"$name\"") }
                .onFailure { emitMessage(it.localizedMessage ?: "Could not update topic") }
        }
    }

    fun toggleArchive(topic: StudyTopic) {
        viewModelScope.launch {
            repository.toggleTopicArchived(topic.id, !topic.archived)
                .onSuccess {
                    emitMessage(if (!topic.archived) "Archived \"${topic.name}\"" else "Restored \"${topic.name}\"")
                }
                .onFailure { emitMessage(it.localizedMessage ?: "Could not update topic") }
        }
    }

    fun deleteTopic(topic: StudyTopic) {
        viewModelScope.launch {
            repository.deleteTopic(topic.id)
                .onSuccess {
                    if (_timerState.value.selectedTopicId == topic.id) {
                        _timerState.value = _timerState.value.copy(selectedTopicId = null)
                    }
                    emitMessage("Removed \"${topic.name}\"")
                }
                .onFailure { emitMessage(it.localizedMessage ?: "Could not delete topic") }
        }
    }

    fun logManualSession(topic: StudyTopic, minutes: Int, note: String) {
        viewModelScope.launch {
            val roastUsed = _currentRoast.value.assameseText
            repository.logStudySession(topic, minutes, note, roastUsed)
                .onSuccess {
                    val settings = (settingsState.value as? UiState.Success)?.data ?: UserSettings()
                    val newTotal = dashboardStats.value.todayMinutes + minutes
                    if (newTotal >= settings.dailyGoalMinutes.toInt()) {
                        _currentRoast.value = AssameseRoastEngine.praiseMessage(
                            settings.displayName, newTotal, settings.rivalName
                        )
                    }
                    emitMessage("Logged ${DateKeyUtils.formatMinutes(minutes)} on ${topic.name}")
                }
                .onFailure { emitMessage(it.localizedMessage ?: "Failed to save session") }
        }
    }

    fun deleteSession(session: StudySession) {
        viewModelScope.launch {
            repository.deleteSession(session)
                .onSuccess { emitMessage("Session deleted") }
                .onFailure { emitMessage(it.localizedMessage ?: "Could not delete session") }
        }
    }

    fun addCustomRoast(
        assameseText: String,
        romanText: String,
        comparisonLabel: String,
        intensity: RoastIntensity
    ) {
        viewModelScope.launch {
            repository.addCustomRoast(assameseText, romanText, comparisonLabel, intensity)
                .onSuccess { emitMessage("Custom Assamese roast saved!") }
                .onFailure { emitMessage(it.localizedMessage ?: "Could not save custom roast") }
        }
    }

    fun deleteCustomRoast(roast: CustomRoast) {
        viewModelScope.launch {
            repository.deleteCustomRoast(roast.id)
                .onSuccess { emitMessage("Custom roast removed") }
                .onFailure { emitMessage(it.localizedMessage ?: "Could not remove roast") }
        }
    }

    fun saveSettings(
        displayName: String,
        dailyGoalMinutes: Int,
        roastIntensity: RoastIntensity,
        scriptMode: ScriptMode,
        rivalName: String,
        remindersEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int,
        reminderIntervalHours: Int
    ) {
        viewModelScope.launch {
            repository.saveSettings(
                displayName = displayName,
                dailyGoalMinutes = dailyGoalMinutes,
                roastIntensity = roastIntensity,
                scriptMode = scriptMode,
                rivalName = rivalName,
                remindersEnabled = remindersEnabled,
                reminderHour = reminderHour,
                reminderMinute = reminderMinute,
                reminderIntervalHours = reminderIntervalHours
            ).onSuccess {
                nextRoast()
                emitMessage("Preferences saved & roast schedule updated")
            }.onFailure {
                emitMessage(it.localizedMessage ?: "Could not save settings")
            }
        }
    }

    // --- Study Timer Controls ---
    fun selectTimerTopic(topicId: String) {
        _timerState.value = _timerState.value.copy(selectedTopicId = topicId)
    }

    fun setTimerMode(mode: TimerMode) {
        if (_timerState.value.running) return
        _timerState.value = _timerState.value.copy(mode = mode, elapsedSeconds = 0, hasStarted = false)
    }

    fun setFocusPreset(minutes: Int) {
        if (_timerState.value.running) return
        _timerState.value = _timerState.value.copy(
            mode = TimerMode.FOCUS,
            focusPresetMinutes = minutes.coerceIn(5, 180),
            elapsedSeconds = 0,
            hasStarted = false
        )
    }

    fun startOrResumeTimer() {
        if (_timerState.value.running) return
        val topics = (topicsState.value as? UiState.Success)?.data.orEmpty()
        val selectedTopic = topics.firstOrNull { it.id == _timerState.value.selectedTopicId }
        val settings = (settingsState.value as? UiState.Success)?.data ?: UserSettings()
        val nudge = AssameseRoastEngine.pickRoast(
            intensity = RoastIntensity.MILD,
            displayName = settings.displayName,
            rivalName = settings.rivalName,
            topicName = selectedTopic?.name,
            remainingMinutes = (dashboardStats.value.dailyGoalMinutes - dashboardStats.value.todayMinutes).coerceAtLeast(15)
        ).assameseText

        _timerState.value = _timerState.value.copy(
            running = true,
            hasStarted = true,
            activeRoastLine = nudge
        )
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_timerState.value.running) {
                delay(1000L)
                val next = _timerState.value.elapsedSeconds + 1
                if (_timerState.value.mode == TimerMode.FOCUS && next >= _timerState.value.totalFocusSeconds) {
                    _timerState.value = _timerState.value.copy(
                        elapsedSeconds = _timerState.value.totalFocusSeconds,
                        running = false
                    )
                    emitMessage("Focus session complete! Save your progress.")
                    break
                } else {
                    _timerState.value = _timerState.value.copy(elapsedSeconds = next)
                }
            }
        }
    }

    fun pauseTimer() {
        timerJob?.cancel()
        val settings = (settingsState.value as? UiState.Success)?.data ?: UserSettings()
        val topics = (topicsState.value as? UiState.Success)?.data.orEmpty()
        val selectedTopic = topics.firstOrNull { it.id == _timerState.value.selectedTopicId }
        val scold = AssameseRoastEngine.pickRoast(
            intensity = RoastIntensity.SAVAGE,
            displayName = settings.displayName,
            rivalName = settings.rivalName,
            topicName = selectedTopic?.name,
            remainingMinutes = (dashboardStats.value.dailyGoalMinutes - dashboardStats.value.todayMinutes).coerceAtLeast(15)
        ).assameseText
        _timerState.value = _timerState.value.copy(running = false, activeRoastLine = scold)
    }

    fun resetTimer() {
        timerJob?.cancel()
        _timerState.value = _timerState.value.copy(
            running = false,
            elapsedSeconds = 0,
            hasStarted = false,
            activeRoastLine = ""
        )
    }

    fun saveTimerSession(note: String) {
        val current = _timerState.value
        val topics = (topicsState.value as? UiState.Success)?.data.orEmpty()
        val topic = topics.firstOrNull { it.id == current.selectedTopicId }
        if (topic == null) {
            emitMessage("Add and select a topic before saving a session.")
            return
        }
        val minutes = current.loggedMinutesCandidate
        timerJob?.cancel()
        _timerState.value = current.copy(running = false, elapsedSeconds = 0, hasStarted = false, activeRoastLine = "")
        logManualSession(topic, minutes, note)
    }

    private fun emitMessage(message: String) {
        _events.tryEmit(message)
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    companion object {
        private const val TAG = "StudyViewModel"
        private const val STOP_TIMEOUT = 5000L
    }
}
