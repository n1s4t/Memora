package com.example.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.data.AppDatabase
import com.example.model.Priority
import com.example.model.Reminder
import com.example.model.RepeatOption
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

object AlarmScheduler {

    private const val TAG = "AlarmScheduler"

    /**
     * Calculates the exact next millisecond timestamp when the reminder/alarm should fire.
     * If the scheduled time for a recurring reminder has already passed today, it smartly
     * rolls forward to tomorrow (or the next valid repeat interval) so recurring alarms never stop.
     */
    fun calculateNextTriggerTime(reminder: Reminder, now: Long = System.currentTimeMillis()): Long? {
        if (reminder.isCompleted) return null

        // 1. Check active snooze
        if (reminder.snoozedUntilMillis != null && reminder.snoozedUntilMillis > now) {
            return reminder.snoozedUntilMillis
        }

        if (reminder.dueDateMillis == null) return null

        val cal = Calendar.getInstance().apply {
            timeInMillis = reminder.dueDateMillis
            val minutes = reminder.dueTimeMinutes ?: (9 * 60)
            set(Calendar.HOUR_OF_DAY, minutes / 60)
            set(Calendar.MINUTE, minutes % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        var triggerTime = cal.timeInMillis

        // If trigger time is in the future, return it
        if (triggerTime > now) {
            return triggerTime
        }

        // If trigger time is in the past, but it is recurring, roll forward to future occurrence
        if (reminder.repeatOption != RepeatOption.NONE) {
            var iterations = 0
            while (cal.timeInMillis <= now && iterations < 366) {
                iterations++
                when (reminder.repeatOption) {
                    RepeatOption.DAILY -> cal.add(Calendar.DAY_OF_YEAR, 1)
                    RepeatOption.WEEKDAYS -> {
                        do {
                            cal.add(Calendar.DAY_OF_YEAR, 1)
                        } while (cal.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY || cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY)
                    }
                    RepeatOption.WEEKLY -> cal.add(Calendar.WEEK_OF_YEAR, 1)
                    RepeatOption.MONTHLY -> cal.add(Calendar.MONTH, 1)
                    RepeatOption.YEARLY -> cal.add(Calendar.YEAR, 1)
                    RepeatOption.NONE -> break
                }
            }
            return if (cal.timeInMillis > now) cal.timeInMillis else null
        }

        return null
    }

    fun scheduleReminderAlarm(context: Context, reminder: Reminder) {
        if (reminder.isCompleted) {
            cancelReminderAlarm(context, reminder.id)
            return
        }

        val triggerTime = calculateNextTriggerTime(reminder) ?: return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val intent = Intent(context, ReminderNotificationReceiver::class.java).apply {
            putExtra(NotificationHelper.EXTRA_REMINDER_ID, reminder.id)
            putExtra(NotificationHelper.EXTRA_REMINDER_TITLE, reminder.title)
            putExtra(NotificationHelper.EXTRA_REMINDER_NOTES, reminder.notes)
            putExtra(NotificationHelper.EXTRA_IS_URGENT, reminder.priority == Priority.URGENT || reminder.priority == Priority.HIGH)
            putExtra(NotificationHelper.EXTRA_REPEAT_OPTION, reminder.repeatOption.name)
            putExtra(NotificationHelper.EXTRA_SOUND_TYPE, reminder.soundType.name)
            putExtra(NotificationHelper.EXTRA_CUSTOM_SOUND_URI, reminder.customSoundUri)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
            }
            Log.d(TAG, "Scheduled alarm for reminder #${reminder.id} ('${reminder.title}') at $triggerTime (Repeat: ${reminder.repeatOption})")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to schedule alarm for reminder #${reminder.id}", e)
        }
    }

    fun scheduleSnoozeAlarm(
        context: Context,
        reminderId: Long,
        snoozeMinutes: Int,
        title: String,
        notes: String,
        isUrgent: Boolean,
        repeatOptionStr: String = RepeatOption.NONE.name,
        soundTypeStr: String = "SYSTEM_ALARM",
        customSoundUri: String? = null
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val triggerTime = System.currentTimeMillis() + snoozeMinutes * 60 * 1000L

        val intent = Intent(context, ReminderNotificationReceiver::class.java).apply {
            putExtra(NotificationHelper.EXTRA_REMINDER_ID, reminderId)
            putExtra(NotificationHelper.EXTRA_REMINDER_TITLE, title)
            putExtra(NotificationHelper.EXTRA_REMINDER_NOTES, notes)
            putExtra(NotificationHelper.EXTRA_IS_URGENT, isUrgent)
            putExtra(NotificationHelper.EXTRA_REPEAT_OPTION, repeatOptionStr)
            putExtra(NotificationHelper.EXTRA_SOUND_TYPE, soundTypeStr)
            putExtra(NotificationHelper.EXTRA_CUSTOM_SOUND_URI, customSoundUri)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminderId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
            }
            Log.d(TAG, "Scheduled snooze alarm for reminder #$reminderId for +$snoozeMinutes min")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to schedule snooze alarm for reminder #$reminderId", e)
        }
    }

    fun cancelReminderAlarm(context: Context, reminderId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderNotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminderId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )
        alarmManager.cancel(pendingIntent)
    }

    /**
     * Reschedules all active reminders in the database (e.g. after phone boot, timezone changes, app upgrades).
     */
    suspend fun rescheduleAll(context: Context) = withContext(Dispatchers.IO) {
        try {
            val db = AppDatabase.getInstance(context)
            val activeList = db.reminderDao().getActiveRemindersList()
            Log.d(TAG, "Rescheduling ${activeList.size} active reminders...")
            for (reminder in activeList) {
                scheduleReminderAlarm(context, reminder)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Error rescheduling all reminders", e)
        }
    }
}
