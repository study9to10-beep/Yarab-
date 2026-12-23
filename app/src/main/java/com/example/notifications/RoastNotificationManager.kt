package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AssameseRoastEngine
import com.example.data.CustomRoast
import com.example.data.RoastIntensity
import com.example.data.RoastMessage
import com.example.data.ScriptMode
import com.example.data.UserSettings
import java.util.Calendar

object RoastNotificationManager {

    const val CHANNEL_ID = "porha_guru_roasts"
    private const val PREFS_NAME = "porha_guru_reminder_prefs"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_HOUR = "hour"
    private const val KEY_MINUTE = "minute"
    private const val KEY_INTERVAL = "interval_hours"
    private const val KEY_DISPLAY_NAME = "display_name"
    private const val KEY_RIVAL_NAME = "rival_name"
    private const val KEY_INTENSITY = "intensity"
    private const val KEY_SCRIPT_MODE = "script_mode"
    private const val KEY_TOPIC_NAME = "topic_name"
    private const val KEY_REMAINING_MINUTES = "remaining_minutes"

    private const val ALARM_REQUEST_CODE = 4201
    private const val NOTIFICATION_ID_BASE = 7100

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = context.getString(R.string.notification_channel_desc)
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun cacheAndSyncSchedule(
        context: Context,
        settings: UserSettings,
        topTopicName: String?,
        remainingMinutes: Int
    ) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean(KEY_ENABLED, settings.remindersEnabled)
            .putInt(KEY_HOUR, settings.reminderHour.toInt().coerceIn(0, 23))
            .putInt(KEY_MINUTE, settings.reminderMinute.toInt().coerceIn(0, 59))
            .putInt(KEY_INTERVAL, settings.reminderIntervalHours.toInt().coerceIn(1, 24))
            .putString(KEY_DISPLAY_NAME, settings.displayName)
            .putString(KEY_RIVAL_NAME, settings.rivalName)
            .putString(KEY_INTENSITY, settings.roastIntensity)
            .putString(KEY_SCRIPT_MODE, settings.scriptMode)
            .putString(KEY_TOPIC_NAME, topTopicName ?: "পঢ়া-শুনা")
            .putInt(KEY_REMAINING_MINUTES, remainingMinutes.coerceAtLeast(15))
            .apply()

        if (settings.remindersEnabled) {
            scheduleRepeatingRoast(
                context = context,
                hour = settings.reminderHour.toInt().coerceIn(0, 23),
                minute = settings.reminderMinute.toInt().coerceIn(0, 59),
                intervalHours = settings.reminderIntervalHours.toInt().coerceIn(1, 24)
            )
        } else {
            cancelScheduledRoasts(context)
        }
    }

    fun rescheduleFromCache(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_ENABLED, false)) return
        scheduleRepeatingRoast(
            context = context,
            hour = prefs.getInt(KEY_HOUR, 19),
            minute = prefs.getInt(KEY_MINUTE, 0),
            intervalHours = prefs.getInt(KEY_INTERVAL, 3)
        )
    }

    private fun scheduleRepeatingRoast(
        context: Context,
        hour: Int,
        minute: Int,
        intervalHours: Int
    ) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val pendingIntent = buildAlarmPendingIntent(context)
        val firstTrigger = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis() + 30_000L) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        val intervalMillis = intervalHours.coerceIn(1, 24) * AlarmManager.INTERVAL_HOUR
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            firstTrigger.timeInMillis,
            intervalMillis,
            pendingIntent
        )
    }

    fun cancelScheduledRoasts(context: Context) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        alarmManager.cancel(buildAlarmPendingIntent(context))
    }

    private fun buildAlarmPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, RoastAlarmReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun showRoastFromCache(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val intensity = RoastIntensity.fromRaw(prefs.getString(KEY_INTENSITY, RoastIntensity.SAVAGE.name))
        val scriptMode = ScriptMode.fromRaw(prefs.getString(KEY_SCRIPT_MODE, ScriptMode.BOTH.name))
        val roast = AssameseRoastEngine.pickRoast(
            intensity = intensity,
            displayName = prefs.getString(KEY_DISPLAY_NAME, "বন্ধু") ?: "বন্ধু",
            rivalName = prefs.getString(KEY_RIVAL_NAME, "বৰুৱাৰ ল'ৰা") ?: "বৰুৱাৰ ল'ৰা",
            topicName = prefs.getString(KEY_TOPIC_NAME, "পঢ়া-শুনা"),
            remainingMinutes = prefs.getInt(KEY_REMAINING_MINUTES, 60)
        )
        showRoastNotification(context, roast, scriptMode)
    }

    fun showRoastNotification(
        context: Context,
        roast: RoastMessage,
        scriptMode: ScriptMode
    ): Boolean {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) return false

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_BASE,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = when (roast.intensity) {
            RoastIntensity.MILD -> "পঢ়া গুৰু • ${roast.comparisonBadge}"
            RoastIntensity.SPICY -> "অই! ${roast.comparisonBadge}"
            RoastIntensity.SAVAGE -> "উঠ এতিয়াই! • ${roast.comparisonBadge}"
        }

        val body = when (scriptMode) {
            ScriptMode.ASSAMESE -> roast.assameseText
            ScriptMode.ROMAN -> roast.romanText.ifBlank { roast.assameseText }
            ScriptMode.BOTH -> buildString {
                append(roast.assameseText)
                if (roast.romanText.isNotBlank()) {
                    append("\n")
                    append(roast.romanText)
                }
            }
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_roast_notification)
            .setContentTitle(title)
            .setContentText(body.lineSequence().firstOrNull() ?: body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body).setBigContentTitle(title))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .setColor(ContextCompat.getColor(context, R.color.porha_crimson))
            .build()

        return try {
            NotificationManagerCompat.from(context)
                .notify(NOTIFICATION_ID_BASE + (System.currentTimeMillis() % 100).toInt(), notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }
}
