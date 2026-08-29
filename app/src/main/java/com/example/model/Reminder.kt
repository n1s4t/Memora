package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import org.json.JSONArray
import org.json.JSONObject

enum class Priority(
    val label: String,
    val level: Int,
    val subtitle: String,
    val emoji: String,
    val hexColor: Long,
    val matrixQuadrant: String
) {
    LOW(
        label = "Gentle",
        level = 1,
        subtitle = "Whenever / Backlog",
        emoji = "🌱",
        hexColor = 0xFF10B981,
        matrixQuadrant = "Neither Urgent nor Critical"
    ),
    MEDIUM(
        label = "In Flow",
        level = 2,
        subtitle = "Standard Pace",
        emoji = "🔵",
        hexColor = 0xFF3B82F6,
        matrixQuadrant = "Important, Scheduled"
    ),
    HIGH(
        label = "Focus",
        level = 3,
        subtitle = "Core Objectives",
        emoji = "🟠",
        hexColor = 0xFFF97316,
        matrixQuadrant = "High Value, Prioritize"
    ),
    URGENT(
        label = "Critical",
        level = 4,
        subtitle = "Do First • ASAP",
        emoji = "🔴",
        hexColor = 0xFFEF4444,
        matrixQuadrant = "Urgent & Critical"
    )
}

enum class RepeatOption(val label: String) {
    NONE("Never"),
    DAILY("Every Day"),
    WEEKDAYS("Weekdays (Mon-Fri)"),
    WEEKLY("Every Week"),
    MONTHLY("Every Month"),
    YEARLY("Every Year")
}

enum class LocationTrigger(val label: String) {
    ARRIVING("When Arriving"),
    LEAVING("When Leaving")
}

data class ReminderLocation(
    val name: String = "",
    val address: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val radiusMeters: Float = 150f,
    val trigger: LocationTrigger = LocationTrigger.ARRIVING
)

data class SubTask(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val isCompleted: Boolean = false
)

@Entity(tableName = "reminders")
data class Reminder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val notes: String = "",
    val dueDateMillis: Long? = null,
    val dueTimeMinutes: Int? = null, // Minutes from midnight (e.g. 9*60 = 540 for 9:00 AM)
    val priority: Priority = Priority.MEDIUM,
    val categoryId: String = "personal",
    val repeatOption: RepeatOption = RepeatOption.NONE,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null,
    val subtasks: List<SubTask> = emptyList(),
    val location: ReminderLocation? = null,
    val isPinned: Boolean = false,
    val soundType: SoundType = SoundType.SYSTEM_ALARM,
    val customSoundUri: String? = null,
    val customSoundName: String? = null,
    val snoozeCount: Int = 0,
    val snoozedUntilMillis: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)

class ReminderConverters {
    @TypeConverter
    fun fromSoundType(soundType: SoundType): String = soundType.name

    @TypeConverter
    fun toSoundType(value: String?): SoundType = SoundType.fromKey(value)
    @TypeConverter
    fun fromPriority(priority: Priority): String = priority.name

    @TypeConverter
    fun toPriority(value: String): Priority = try {
        Priority.valueOf(value)
    } catch (e: Exception) {
        Priority.MEDIUM
    }

    @TypeConverter
    fun fromRepeatOption(repeatOption: RepeatOption): String = repeatOption.name

    @TypeConverter
    fun toRepeatOption(value: String): RepeatOption = try {
        RepeatOption.valueOf(value)
    } catch (e: Exception) {
        RepeatOption.NONE
    }

    @TypeConverter
    fun fromSubtasks(subtasks: List<SubTask>): String {
        val array = JSONArray()
        subtasks.forEach { sub ->
            val obj = JSONObject()
            obj.put("id", sub.id)
            obj.put("title", sub.title)
            obj.put("isCompleted", sub.isCompleted)
            array.put(obj)
        }
        return array.toString()
    }

    @TypeConverter
    fun toSubtasks(value: String?): List<SubTask> {
        if (value.isNullOrBlank()) return emptyList()
        val list = mutableListOf<SubTask>()
        try {
            val array = JSONArray(value)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    SubTask(
                        id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                        title = obj.optString("title", ""),
                        isCompleted = obj.optBoolean("isCompleted", false)
                    )
                )
            }
        } catch (e: Exception) {
            // fallback
        }
        return list
    }

    @TypeConverter
    fun fromLocation(location: ReminderLocation?): String? {
        if (location == null) return null
        val obj = JSONObject()
        obj.put("name", location.name)
        obj.put("address", location.address)
        obj.put("latitude", location.latitude)
        obj.put("longitude", location.longitude)
        obj.put("radiusMeters", location.radiusMeters.toDouble())
        obj.put("trigger", location.trigger.name)
        return obj.toString()
    }

    @TypeConverter
    fun toLocation(value: String?): ReminderLocation? {
        if (value.isNullOrBlank()) return null
        return try {
            val obj = JSONObject(value)
            ReminderLocation(
                name = obj.optString("name", ""),
                address = obj.optString("address", ""),
                latitude = obj.optDouble("latitude", 0.0),
                longitude = obj.optDouble("longitude", 0.0),
                radiusMeters = obj.optDouble("radiusMeters", 150.0).toFloat(),
                trigger = try {
                    LocationTrigger.valueOf(obj.optString("trigger", "ARRIVING"))
                } catch (e: Exception) {
                    LocationTrigger.ARRIVING
                }
            )
        } catch (e: Exception) {
            null
        }
    }
}
