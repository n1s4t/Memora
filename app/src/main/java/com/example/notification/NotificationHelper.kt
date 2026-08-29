package com.example.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.model.SoundHelper
import com.example.model.SoundType

object NotificationHelper {
    const val CHANNEL_ID_ALARM_REMINDERS = "memora_alarm_reminders_v2"
    const val CHANNEL_NAME_ALARM_REMINDERS = "Task Alarms & Reminders"

    const val CHANNEL_ID_URGENT = "memora_alarm_urgent_v2"
    const val CHANNEL_NAME_URGENT = "Urgent Alarms"

    const val ACTION_GOT_REMINDED = "com.example.memora.ACTION_GOT_REMINDED"
    const val ACTION_MARK_DONE = "com.example.memora.ACTION_MARK_DONE"
    const val ACTION_SNOOZE = "com.example.memora.ACTION_SNOOZE"
    const val ACTION_DISMISS = "com.example.memora.ACTION_DISMISS"

    const val EXTRA_REMINDER_ID = "extra_reminder_id"
    const val EXTRA_REMINDER_TITLE = "extra_reminder_title"
    const val EXTRA_REMINDER_NOTES = "extra_reminder_notes"
    const val EXTRA_IS_URGENT = "extra_is_urgent"
    const val EXTRA_REPEAT_OPTION = "extra_repeat_option"
    const val EXTRA_SOUND_TYPE = "extra_sound_type"
    const val EXTRA_CUSTOM_SOUND_URI = "extra_custom_sound_uri"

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

    fun openAppNotificationSettings(context: Context) {
        try {
            val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
            } else {
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            val intent = Intent(Settings.ACTION_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        }
    }

    fun getChannelForSound(
        context: Context,
        soundType: SoundType,
        customSoundUri: String?,
        isUrgent: Boolean
    ): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val channelKey = if (soundType == SoundType.CUSTOM_URI && !customSoundUri.isNullOrBlank()) {
                val safeHash = Math.abs(customSoundUri.hashCode()).toString()
                "memora_sound_custom_${safeHash}"
            } else {
                "memora_sound_${soundType.name.lowercase()}" + (if (isUrgent) "_urgent" else "")
            }

            val channelName = "${if (isUrgent) "Urgent • " else ""}Alarm (${soundType.title})"

            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_ALARM)
                .build()

            val soundUri = SoundHelper.getSoundUri(context, soundType, customSoundUri)

            val existing = notificationManager.getNotificationChannel(channelKey)
            if (existing == null) {
                val channel = NotificationChannel(
                    channelKey,
                    channelName,
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Alerts with ${soundType.title}"
                    enableVibration(true)
                    vibrationPattern = if (isUrgent) {
                        longArrayOf(0, 700, 200, 700, 200, 700)
                    } else {
                        longArrayOf(0, 500, 250, 500, 250, 500)
                    }
                    setSound(soundUri, audioAttributes)
                    setShowBadge(true)
                    lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
                    setBypassDnd(true)
                }
                notificationManager.createNotificationChannel(channel)
            }
            return channelKey
        }
        return CHANNEL_ID_ALARM_REMINDERS
    }

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val alarmSound: Uri = SoundHelper.getDefaultAlarmUri(context)

            val alarmAudioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_ALARM)
                .build()

            val vibrationPattern = longArrayOf(0, 500, 250, 500, 250, 500)

            val channelDefault = NotificationChannel(
                CHANNEL_ID_ALARM_REMINDERS,
                CHANNEL_NAME_ALARM_REMINDERS,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Audible alarm-level alerts for scheduled reminders and daily habits"
                enableVibration(true)
                this.vibrationPattern = vibrationPattern
                setSound(alarmSound, alarmAudioAttributes)
                setShowBadge(true)
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
                setBypassDnd(true)
            }

            val channelUrgent = NotificationChannel(
                CHANNEL_ID_URGENT,
                CHANNEL_NAME_URGENT,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "High priority and time-sensitive alarm reminders"
                enableVibration(true)
                this.vibrationPattern = longArrayOf(0, 700, 200, 700, 200, 700)
                setSound(alarmSound, alarmAudioAttributes)
                setShowBadge(true)
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
                setBypassDnd(true)
            }

            notificationManager.createNotificationChannel(channelDefault)
            notificationManager.createNotificationChannel(channelUrgent)
        }
    }

    fun showReminderNotification(
        context: Context,
        reminderId: Long,
        title: String,
        notes: String,
        isUrgent: Boolean,
        repeatOptionStr: String = "NONE",
        soundTypeStr: String = SoundType.SYSTEM_ALARM.name,
        customSoundUri: String? = null
    ) {
        createNotificationChannels(context)

        val soundType = SoundType.fromKey(soundTypeStr)
        val channelId = getChannelForSound(context, soundType, customSoundUri, isUrgent)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra(EXTRA_REMINDER_ID, reminderId)
        }
        val openAppPendingIntent = PendingIntent.getActivity(
            context,
            reminderId.toInt(),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        // Action 1: "Yes, Got Reminded / Done"
        val gotRemindedIntent = Intent(context, ReminderNotificationReceiver::class.java).apply {
            action = ACTION_GOT_REMINDED
            putExtra(EXTRA_REMINDER_ID, reminderId)
            putExtra(EXTRA_REPEAT_OPTION, repeatOptionStr)
            putExtra(EXTRA_SOUND_TYPE, soundTypeStr)
            putExtra(EXTRA_CUSTOM_SOUND_URI, customSoundUri)
        }
        val gotRemindedPendingIntent = PendingIntent.getBroadcast(
            context,
            (reminderId + 100000).toInt(),
            gotRemindedIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        // Action 2: "Snooze 10m"
        val snoozeIntent = Intent(context, ReminderNotificationReceiver::class.java).apply {
            action = ACTION_SNOOZE
            putExtra(EXTRA_REMINDER_ID, reminderId)
            putExtra(EXTRA_REMINDER_TITLE, title)
            putExtra(EXTRA_REMINDER_NOTES, notes)
            putExtra(EXTRA_IS_URGENT, isUrgent)
            putExtra(EXTRA_REPEAT_OPTION, repeatOptionStr)
            putExtra(EXTRA_SOUND_TYPE, soundTypeStr)
            putExtra(EXTRA_CUSTOM_SOUND_URI, customSoundUri)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            (reminderId + 200000).toInt(),
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        // Action 3: Dismiss Alarm
        val dismissIntent = Intent(context, ReminderNotificationReceiver::class.java).apply {
            action = ACTION_DISMISS
            putExtra(EXTRA_REMINDER_ID, reminderId)
        }
        val dismissPendingIntent = PendingIntent.getBroadcast(
            context,
            (reminderId + 300000).toInt(),
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        val soundUri: Uri = SoundHelper.getSoundUri(context, soundType, customSoundUri)

        val isRecurring = repeatOptionStr.isNotBlank() && repeatOptionStr != "NONE"
        val recurrenceLabel = if (isRecurring) " (🔁 $repeatOptionStr)" else ""

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("⏰ $title$recurrenceLabel")
            .setContentText(notes.ifBlank { "Scheduled reminder is ringing now" })
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(
                        if (notes.isNotBlank()) "$notes\n\nSound: ${soundType.title} • Tap 'Yes, Got Reminded' to complete."
                        else "Scheduled reminder is ringing. Sound: ${soundType.title} • Tap 'Yes, Got Reminded' to complete."
                    )
            )
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setSound(soundUri)
            .setVibrate(longArrayOf(0, 500, 250, 500, 250, 500))
            .setFullScreenIntent(openAppPendingIntent, true)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent)
            .addAction(
                android.R.drawable.checkbox_on_background,
                "✅ Yes, Got Reminded",
                gotRemindedPendingIntent
            )
            .addAction(
                android.R.drawable.ic_lock_idle_alarm,
                "⏰ Snooze 10m",
                snoozePendingIntent
            )
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                "Dismiss",
                dismissPendingIntent
            )

        try {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.notify(reminderId.toInt(), builder.build())
        } catch (e: SecurityException) {
            // Permission not granted
        } catch (e: Exception) {
            // Fallback
        }
    }
}
