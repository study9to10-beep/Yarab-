package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String,
    val dailyGoalMinutes: Long,
    val roastIntensity: String,
    val scriptMode: String,
    val rivalName: String,
    val remindersEnabled: Boolean,
    val reminderHour: Long,
    val reminderMinute: Long,
    val reminderIntervalHours: Long,
    val updatedAtMillis: Long
)

@Entity(tableName = "study_topics")
data class StudyTopicEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val targetMinutesPerDay: Long,
    val totalMinutes: Long,
    val sessionsCount: Long,
    val lastStudiedDate: String,
    val accentKey: String,
    val archived: Boolean,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(tableName = "study_sessions")
data class StudySessionEntity(
    @PrimaryKey val id: String,
    val topicId: String,
    val topicName: String,
    val durationMinutes: Long,
    val dateKey: String,
    val note: String,
    val roastUsed: String,
    val createdAtMillis: Long
)

@Entity(tableName = "custom_roasts")
data class CustomRoastEntity(
    @PrimaryKey val id: String,
    val assameseText: String,
    val romanText: String,
    val comparisonLabel: String,
    val intensity: String,
    val createdAtMillis: Long
)

@Dao
interface SettingsDao {
    @Query("SELECT * FROM user_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<UserSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(entity: UserSettingsEntity)

    @Query("SELECT * FROM user_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettingsOnce(): UserSettingsEntity?
}

@Dao
interface TopicDao {
    @Query("SELECT * FROM study_topics ORDER BY archived ASC, updatedAtMillis DESC")
    fun observeTopics(): Flow<List<StudyTopicEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTopic(entity: StudyTopicEntity)

    @Query(
        "UPDATE study_topics SET name = :name, category = :category, targetMinutesPerDay = :targetMinutes, " +
            "accentKey = :accentKey, archived = :archived, updatedAtMillis = :updatedAt WHERE id = :id"
    )
    suspend fun updateTopicMetadata(
        id: String,
        name: String,
        category: String,
        targetMinutes: Long,
        accentKey: String,
        archived: Boolean,
        updatedAt: Long
    )

    @Query("UPDATE study_topics SET archived = :archived, updatedAtMillis = :updatedAt WHERE id = :id")
    suspend fun setArchived(id: String, archived: Boolean, updatedAt: Long)

    @Query(
        "UPDATE study_topics SET totalMinutes = totalMinutes + :addMinutes, " +
            "sessionsCount = sessionsCount + 1, lastStudiedDate = :dateKey, updatedAtMillis = :updatedAt WHERE id = :id"
    )
    suspend fun recordSessionOnTopic(id: String, addMinutes: Long, dateKey: String, updatedAt: Long)

    @Query(
        "UPDATE study_topics SET totalMinutes = MAX(0, totalMinutes - :minusMinutes), " +
            "sessionsCount = MAX(0, sessionsCount - 1), updatedAtMillis = :updatedAt WHERE id = :id"
    )
    suspend fun rollbackSessionOnTopic(id: String, minusMinutes: Long, updatedAt: Long)

    @Query("DELETE FROM study_topics WHERE id = :id")
    suspend fun deleteTopicById(id: String)
}

@Dao
interface SessionDao {
    @Query("SELECT * FROM study_sessions ORDER BY createdAtMillis DESC")
    fun observeSessions(): Flow<List<StudySessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(entity: StudySessionEntity)

    @Query("DELETE FROM study_sessions WHERE id = :id")
    suspend fun deleteSessionById(id: String)
}

@Dao
interface CustomRoastDao {
    @Query("SELECT * FROM custom_roasts ORDER BY createdAtMillis DESC")
    fun observeRoasts(): Flow<List<CustomRoastEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoast(entity: CustomRoastEntity)

    @Query("DELETE FROM custom_roasts WHERE id = :id")
    suspend fun deleteRoastById(id: String)
}

@Database(
    entities = [
        UserSettingsEntity::class,
        StudyTopicEntity::class,
        StudySessionEntity::class,
        CustomRoastEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PorhaGuruDatabase : RoomDatabase() {
    abstract fun settingsDao(): SettingsDao
    abstract fun topicDao(): TopicDao
    abstract fun sessionDao(): SessionDao
    abstract fun customRoastDao(): CustomRoastDao

    companion object {
        @Volatile
        private var instance: PorhaGuruDatabase? = null

        fun getInstance(context: Context): PorhaGuruDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PorhaGuruDatabase::class.java,
                    "porha_guru_local.db"
                ).build().also { instance = it }
            }
        }
    }
}
