package com.example.model

import android.content.Context
import android.media.RingtoneManager
import android.net.Uri
import android.provider.Settings

enum class SoundType(val title: String, val subtitle: String, val emoji: String) {
    SYSTEM_ALARM("System Alarm", "Default Android alarm bell", "⏰"),
    SYSTEM_NOTIFICATION("Default Chime", "Standard notification sound", "🔔"),
    RADAR_PULSE("Radar Pulse", "Synthesized energetic alert", "📡"),
    ZEN_BELL("Zen Bell", "Gentle acoustic resonance", "🧘"),
    DIGITAL_CLOCK("Digital Watch", "Classic electronic beeping", "⏱️"),
    MARIMBA("Marimba Melody", "Warm rhythmic tone", "🎵"),
    GENTLE_HARP("Gentle Harp", "Soft soothing pluck", "🪕"),
    CUSTOM_URI("Personal Ringtone", "Custom audio file from your device", "📂");

    companion object {
        fun fromKey(key: String?): SoundType {
            if (key == null) return SYSTEM_ALARM
            return try {
                valueOf(key)
            } catch (e: Exception) {
                SYSTEM_ALARM
            }
        }
    }
}

object SoundHelper {
    /**
     * Resolves the actual playback URI for a given SoundType and optional customUriString.
     */
    fun getSoundUri(context: Context, soundType: SoundType, customUriString: String? = null): Uri {
        if (soundType == SoundType.CUSTOM_URI && !customUriString.isNullOrBlank()) {
            return try {
                Uri.parse(customUriString)
            } catch (e: Exception) {
                getDefaultAlarmUri(context)
            }
        }

        return when (soundType) {
            SoundType.SYSTEM_ALARM -> getDefaultAlarmUri(context)
            SoundType.SYSTEM_NOTIFICATION -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: getDefaultAlarmUri(context)
            SoundType.RADAR_PULSE -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: Settings.System.DEFAULT_NOTIFICATION_URI
            SoundType.ZEN_BELL, SoundType.GENTLE_HARP -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: getDefaultAlarmUri(context)
            SoundType.DIGITAL_CLOCK, SoundType.MARIMBA -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ?: getDefaultAlarmUri(context)
            SoundType.CUSTOM_URI -> getDefaultAlarmUri(context)
        }
    }

    fun getDefaultAlarmUri(context: Context): Uri {
        return RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            ?: Settings.System.DEFAULT_ALARM_ALERT_URI
            ?: Settings.System.DEFAULT_NOTIFICATION_URI
    }
}
