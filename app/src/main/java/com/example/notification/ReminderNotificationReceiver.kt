package com.example.notification

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import com.example.data.AppDatabase
import com.example.data.ReminderRepository
import com.example.model.RepeatOption
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

class ReminderNotificationReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "ReminderReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getLongExtra(NotificationHelper.EXTRA_REMINDER_ID, -1L)
        if (reminderId == -1L) return

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        when (intent.action) {
            NotificationHelper.ACTION_GOT_REMINDED,
            NotificationHelper.ACTION_MARK_DONE -> {
                Log.d(TAG, "Acknowledge / Done action received for reminder #$reminderId")
                notificationManager.cancel(reminderId.toInt())

                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val db = AppDatabase.getInstance(context)
                        val repo = ReminderRepository(db.reminderDao(), context)
                        val reminder = repo.getReminderById(reminderId)

                        if (reminder != null) {
                            if (reminder.repeatOption != RepeatOption.NONE && reminder.dueDateMillis != null) {
                                // Calculate next occurrence date
                                val nextDueDate = calculateNextOccurrence(reminder.dueDateMillis, reminder.repeatOption)
                                val updated = reminder.copy(
                                    isCompleted = false,
                                    dueDateMillis = nextDueDate,
                                    snoozeCount = 0,
                                    snoozedUntilMillis = null,
                                    completedAtMillis = System.currentTimeMillis()
                                )
                                repo.updateReminder(updated)
                                repo.incrementStreakIfNewDay()
                                // Re-schedule next daily/recurring alarm!
                                AlarmScheduler.scheduleReminderAlarm(context, updated)

                                Handler(Looper.getMainLooper()).post {
                                    Toast.makeText(context, "✅ Done! Next reminder scheduled.", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                val updated = reminder.copy(
                                    isCompleted = true,
                                    snoozeCount = 0,
                                    snoozedUntilMillis = null,
                                    completedAtMillis = System.currentTimeMillis()
                                )
                                repo.updateReminder(updated)
                                repo.incrementStreakIfNewDay()
                                AlarmScheduler.cancelReminderAlarm(context, reminderId)

                                Handler(Looper.getMainLooper()).post {
                                    Toast.makeText(context, "✅ Got reminded! Task completed.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error handling got reminded action", e)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            NotificationHelper.ACTION_SNOOZE -> {
                Log.d(TAG, "Snooze action received for reminder #$reminderId")
                notificationManager.cancel(reminderId.toInt())

                val title = intent.getStringExtra(NotificationHelper.EXTRA_REMINDER_TITLE) ?: "Reminder"
                val notes = intent.getStringExtra(NotificationHelper.EXTRA_REMINDER_NOTES) ?: ""
                val isUrgent = intent.getBooleanExtra(NotificationHelper.EXTRA_IS_URGENT, false)
                val repeatOptionStr = intent.getStringExtra(NotificationHelper.EXTRA_REPEAT_OPTION) ?: "NONE"
                val soundTypeStr = intent.getStringExtra(NotificationHelper.EXTRA_SOUND_TYPE) ?: "SYSTEM_ALARM"
                val customSoundUri = intent.getStringExtra(NotificationHelper.EXTRA_CUSTOM_SOUND_URI)
                val snoozeMinutes = 10

                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val db = AppDatabase.getInstance(context)
                        val repo = ReminderRepository(db.reminderDao(), context)
                        val reminder = repo.getReminderById(reminderId)

                        if (reminder != null) {
                            repo.snoozeReminder(reminder, snoozeMinutes)
                        }

                        // Schedule the exact snooze alarm
                        AlarmScheduler.scheduleSnoozeAlarm(
                            context = context,
                            reminderId = reminderId,
                            snoozeMinutes = snoozeMinutes,
                            title = title,
                            notes = notes,
                            isUrgent = isUrgent,
                            repeatOptionStr = repeatOptionStr,
                            soundTypeStr = soundTypeStr,
                            customSoundUri = customSoundUri
                        )

                        Handler(Looper.getMainLooper()).post {
                            Toast.makeText(context, "⏰ Snoozed for $snoozeMinutes minutes", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error snoozing reminder", e)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            NotificationHelper.ACTION_DISMISS -> {
                Log.d(TAG, "Dismiss action received for reminder #$reminderId")
                notificationManager.cancel(reminderId.toInt())

                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val db = AppDatabase.getInstance(context)
                        val reminder = db.reminderDao().getReminderById(reminderId)
                        if (reminder != null && reminder.repeatOption != RepeatOption.NONE) {
                            // Ensure next future alarm is scheduled
                            AlarmScheduler.scheduleReminderAlarm(context, reminder)
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error on dismiss action", e)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            else -> {
                // Fired by AlarmManager
                val title = intent.getStringExtra(NotificationHelper.EXTRA_REMINDER_TITLE) ?: "Reminder"
                val notes = intent.getStringExtra(NotificationHelper.EXTRA_REMINDER_NOTES) ?: ""
                val isUrgent = intent.getBooleanExtra(NotificationHelper.EXTRA_IS_URGENT, false)
                val repeatOptionStr = intent.getStringExtra(NotificationHelper.EXTRA_REPEAT_OPTION) ?: "NONE"
                val soundTypeStr = intent.getStringExtra(NotificationHelper.EXTRA_SOUND_TYPE) ?: "SYSTEM_ALARM"
                val customSoundUri = intent.getStringExtra(NotificationHelper.EXTRA_CUSTOM_SOUND_URI)

                Log.d(TAG, "Alarm triggered for reminder #$reminderId ('$title')")
                NotificationHelper.showReminderNotification(
                    context = context,
                    reminderId = reminderId,
                    title = title,
                    notes = notes,
                    isUrgent = isUrgent,
                    repeatOptionStr = repeatOptionStr,
                    soundTypeStr = soundTypeStr,
                    customSoundUri = customSoundUri
                )
            }
        }
    }

    private fun calculateNextOccurrence(currentDateMillis: Long, repeat: RepeatOption): Long {
        val cal = Calendar.getInstance().apply { timeInMillis = currentDateMillis }
        val now = System.currentTimeMillis()
        var iterations = 0

        while (cal.timeInMillis <= now && iterations < 366) {
            iterations++
            when (repeat) {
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
        return cal.timeInMillis
    }
}
