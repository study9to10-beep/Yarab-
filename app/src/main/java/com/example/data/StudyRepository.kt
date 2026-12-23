package com.example.data

import androidx.room.withTransaction
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class StudyRepository(
    private val db: PorhaGuruDatabase
) {
    private val settingsDao = db.settingsDao()
    private val topicDao = db.topicDao()
    private val sessionDao = db.sessionDao()
    private val customRoastDao = db.customRoastDao()

    fun observeSettings(): Flow<UserSettings?> = settingsDao.observeSettings().map { entity ->
        entity?.let {
            UserSettings(
                displayName = it.displayName,
                dailyGoalMinutes = it.dailyGoalMinutes,
                roastIntensity = it.roastIntensity,
                scriptMode = it.scriptMode,
                rivalName = it.rivalName,
                remindersEnabled = it.remindersEnabled,
                reminderHour = it.reminderHour,
                reminderMinute = it.reminderMinute,
                reminderIntervalHours = it.reminderIntervalHours,
                updatedAtMillis = it.updatedAtMillis
            )
        }
    }

    fun observeTopics(): Flow<List<StudyTopic>> = topicDao.observeTopics().map { list ->
        list.map {
            StudyTopic(
                id = it.id,
                name = it.name,
                category = it.category,
                targetMinutesPerDay = it.targetMinutesPerDay,
                totalMinutes = it.totalMinutes,
                sessionsCount = it.sessionsCount,
                lastStudiedDate = it.lastStudiedDate,
                accentKey = it.accentKey,
                archived = it.archived,
                createdAtMillis = it.createdAtMillis,
                updatedAtMillis = it.updatedAtMillis
            )
        }
    }

    fun observeSessions(): Flow<List<StudySession>> = sessionDao.observeSessions().map { list ->
        list.map {
            StudySession(
                id = it.id,
                topicId = it.topicId,
                topicName = it.topicName,
                durationMinutes = it.durationMinutes,
                dateKey = it.dateKey,
                note = it.note,
                roastUsed = it.roastUsed,
                createdAtMillis = it.createdAtMillis
            )
        }
    }

    fun observeCustomRoasts(): Flow<List<CustomRoast>> = customRoastDao.observeRoasts().map { list ->
        list.map {
            CustomRoast(
                id = it.id,
                assameseText = it.assameseText,
                romanText = it.romanText,
                comparisonLabel = it.comparisonLabel,
                intensity = it.intensity,
                createdAtMillis = it.createdAtMillis
            )
        }
    }

    suspend fun ensureDefaultSettings(): Result<Unit> = runSafe {
        if (settingsDao.getSettingsOnce() == null) {
            settingsDao.upsertSettings(
                UserSettingsEntity(
                    id = 1,
                    displayName = "বন্ধু",
                    dailyGoalMinutes = 120L,
                    roastIntensity = RoastIntensity.SAVAGE.name,
                    scriptMode = ScriptMode.BOTH.name,
                    rivalName = AssameseRoastEngine.rivalPresets.first(),
                    remindersEnabled = true,
                    reminderHour = 19L,
                    reminderMinute = 0L,
                    reminderIntervalHours = 3L,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun saveSettings(
        displayName: String,
        dailyGoalMinutes: Int,
        roastIntensity: RoastIntensity,
        scriptMode: ScriptMode,
        rivalName: String,
        remindersEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int,
        reminderIntervalHours: Int
    ): Result<Unit> = runSafe {
        val cleanName = displayName.trim().take(60).ifBlank { "বন্ধু" }
        val cleanRival = rivalName.trim().take(40).ifBlank { AssameseRoastEngine.rivalPresets.first() }
        settingsDao.upsertSettings(
            UserSettingsEntity(
                id = 1,
                displayName = cleanName,
                dailyGoalMinutes = dailyGoalMinutes.coerceIn(15, 720).toLong(),
                roastIntensity = roastIntensity.name,
                scriptMode = scriptMode.name,
                rivalName = cleanRival,
                remindersEnabled = remindersEnabled,
                reminderHour = reminderHour.coerceIn(0, 23).toLong(),
                reminderMinute = reminderMinute.coerceIn(0, 59).toLong(),
                reminderIntervalHours = reminderIntervalHours.coerceIn(1, 24).toLong(),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun addTopic(
        name: String,
        category: String,
        targetMinutesPerDay: Int,
        accent: TopicAccent
    ): Result<String> = runSafe {
        val cleanName = name.trim().take(80)
        require(cleanName.isNotEmpty()) { "Topic name is required." }
        val now = System.currentTimeMillis()
        val id = UUID.randomUUID().toString()
        topicDao.upsertTopic(
            StudyTopicEntity(
                id = id,
                name = cleanName,
                category = category.trim().take(40).ifBlank { "General" },
                targetMinutesPerDay = targetMinutesPerDay.coerceIn(5, 480).toLong(),
                totalMinutes = 0L,
                sessionsCount = 0L,
                lastStudiedDate = "",
                accentKey = accent.name,
                archived = false,
                createdAtMillis = now,
                updatedAtMillis = now
            )
        )
        id
    }

    suspend fun updateTopic(
        topicId: String,
        name: String,
        category: String,
        targetMinutesPerDay: Int,
        accent: TopicAccent,
        archived: Boolean
    ): Result<Unit> = runSafe {
        val cleanName = name.trim().take(80)
        require(cleanName.isNotEmpty()) { "Topic name is required." }
        topicDao.updateTopicMetadata(
            id = topicId,
            name = cleanName,
            category = category.trim().take(40).ifBlank { "General" },
            targetMinutes = targetMinutesPerDay.coerceIn(5, 480).toLong(),
            accentKey = accent.name,
            archived = archived,
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun toggleTopicArchived(topicId: String, archived: Boolean): Result<Unit> = runSafe {
        topicDao.setArchived(topicId, archived, System.currentTimeMillis())
    }

    suspend fun deleteTopic(topicId: String): Result<Unit> = runSafe {
        topicDao.deleteTopicById(topicId)
    }

    suspend fun logStudySession(
        topic: StudyTopic,
        durationMinutes: Int,
        note: String,
        roastUsed: String,
        dateKey: String = DateKeyUtils.todayKey()
    ): Result<Unit> = runSafe {
        val safeDuration = durationMinutes.coerceIn(1, 720).toLong()
        val now = System.currentTimeMillis()
        db.withTransaction {
            sessionDao.insertSession(
                StudySessionEntity(
                    id = UUID.randomUUID().toString(),
                    topicId = topic.id,
                    topicName = topic.name.trim().take(80),
                    durationMinutes = safeDuration,
                    dateKey = dateKey,
                    note = note.trim().take(300),
                    roastUsed = roastUsed.trim().take(300),
                    createdAtMillis = now
                )
            )
            topicDao.recordSessionOnTopic(
                id = topic.id,
                addMinutes = safeDuration,
                dateKey = dateKey,
                updatedAt = now
            )
        }
    }

    suspend fun deleteSession(session: StudySession): Result<Unit> = runSafe {
        db.withTransaction {
            sessionDao.deleteSessionById(session.id)
            topicDao.rollbackSessionOnTopic(
                id = session.topicId,
                minusMinutes = session.durationMinutes,
                updatedAt = System.currentTimeMillis()
            )
        }
    }

    suspend fun addCustomRoast(
        assameseText: String,
        romanText: String,
        comparisonLabel: String,
        intensity: RoastIntensity
    ): Result<Unit> = runSafe {
        val cleanAssamese = assameseText.trim().take(280)
        require(cleanAssamese.isNotEmpty()) { "Assamese roast line cannot be empty." }
        customRoastDao.insertRoast(
            CustomRoastEntity(
                id = UUID.randomUUID().toString(),
                assameseText = cleanAssamese,
                romanText = romanText.trim().take(280),
                comparisonLabel = comparisonLabel.trim().take(80),
                intensity = intensity.name,
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteCustomRoast(roastId: String): Result<Unit> = runSafe {
        customRoastDao.deleteRoastById(roastId)
    }

    private suspend inline fun <T> runSafe(block: suspend () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
