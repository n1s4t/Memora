package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.AccentPalette
import com.example.model.AppFontStyle
import com.example.model.AppSettings
import com.example.model.AppTextScale
import com.example.model.AppThemeMode
import com.example.model.Category
import com.example.model.Priority
import com.example.model.Reminder
import com.example.model.RepeatOption
import com.example.model.SoundType
import com.example.model.SubTask
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

class ReminderRepository(
    private val reminderDao: ReminderDao,
    private val context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("nudgeit_prefs", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings = _settings.asStateFlow()

    private val _categories = MutableStateFlow(loadCategories())
    val categories = _categories.asStateFlow()
    val customCategories = _categories.asStateFlow()

    private val _streakDays = MutableStateFlow(loadStreakDays())
    val streakDays = _streakDays.asStateFlow()

    val allReminders: Flow<List<Reminder>> = reminderDao.getAllReminders()
    val activeReminders: Flow<List<Reminder>> = reminderDao.getActiveReminders()
    val completedReminders: Flow<List<Reminder>> = reminderDao.getCompletedReminders()

    suspend fun initSeedDataIfNeeded() = withContext(Dispatchers.IO) {
        // App starts clean with no demo reminders by default
    }

    suspend fun clearAllRemindersAndResetStreak() = withContext(Dispatchers.IO) {
        reminderDao.clearAll()
        resetStreakToZero()
    }

    suspend fun resetDemoReminders() = withContext(Dispatchers.IO) {
        reminderDao.clearAll()
        reminderDao.insertAll(SampleData.generateInitialReminders())
        _streakDays.value = 0
        prefs.edit().putInt("streak_days", 0).apply()
    }

    suspend fun getReminderById(id: Long): Reminder? = withContext(Dispatchers.IO) {
        reminderDao.getReminderById(id)
    }

    fun searchReminders(query: String): Flow<List<Reminder>> = reminderDao.searchReminders(query)

    suspend fun insertReminder(reminder: Reminder): Long = withContext(Dispatchers.IO) {
        reminderDao.insertReminder(reminder)
    }

    suspend fun updateReminder(reminder: Reminder) = withContext(Dispatchers.IO) {
        reminderDao.updateReminder(reminder)
    }

    suspend fun deleteReminder(reminder: Reminder) = withContext(Dispatchers.IO) {
        reminderDao.deleteReminder(reminder)
    }

    suspend fun deleteReminderById(id: Long) = withContext(Dispatchers.IO) {
        reminderDao.deleteReminderById(id)
    }

    suspend fun clearCompleted() = withContext(Dispatchers.IO) {
        reminderDao.deleteCompletedReminders()
    }

    suspend fun toggleCompletion(reminder: Reminder) = withContext(Dispatchers.IO) {
        val newCompleted = !reminder.isCompleted
        val updated = if (newCompleted) {
            // If it's a recurring task and completed, we can either mark complete or schedule next occurrence
            if (reminder.repeatOption != RepeatOption.NONE && reminder.dueDateMillis != null) {
                // Schedule next occurrence!
                val nextDateMillis = calculateNextDueDate(reminder.dueDateMillis, reminder.repeatOption)
                // Advance to next occurrence date, reset snooze, and record completion
                reminder.copy(
                    isCompleted = false,
                    dueDateMillis = nextDateMillis,
                    snoozeCount = 0,
                    snoozedUntilMillis = null,
                    completedAtMillis = System.currentTimeMillis()
                )
            } else {
                reminder.copy(
                    isCompleted = true,
                    snoozeCount = 0,
                    snoozedUntilMillis = null,
                    completedAtMillis = System.currentTimeMillis()
                )
            }
        } else {
            reminder.copy(
                isCompleted = false,
                completedAtMillis = null
            )
        }
        reminderDao.updateReminder(updated)
    }

    suspend fun toggleSubtask(reminder: Reminder, subtaskId: String) = withContext(Dispatchers.IO) {
        val updatedSubtasks = reminder.subtasks.map {
            if (it.id == subtaskId) it.copy(isCompleted = !it.isCompleted) else it
        }
        val allDone = updatedSubtasks.isNotEmpty() && updatedSubtasks.all { it.isCompleted }
        val updatedReminder = reminder.copy(
            subtasks = updatedSubtasks,
            isCompleted = if (allDone && !reminder.isCompleted) true else reminder.isCompleted,
            completedAtMillis = if (allDone && !reminder.isCompleted) System.currentTimeMillis() else reminder.completedAtMillis
        )
        reminderDao.updateReminder(updatedReminder)
    }

    suspend fun snoozeReminder(reminder: Reminder, minutes: Int) = withContext(Dispatchers.IO) {
        val snoozeTarget = System.currentTimeMillis() + minutes * 60 * 1000L
        val updated = reminder.copy(
            snoozeCount = reminder.snoozeCount + 1,
            snoozedUntilMillis = snoozeTarget
        )
        reminderDao.updateReminder(updated)
    }

    fun calculateNextDueDate(currentDateMillis: Long, repeat: RepeatOption): Long {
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

    // Settings persistence
    private fun loadSettings(): AppSettings {
        return AppSettings(
            experienceMode = try {
                com.example.model.UserExperienceMode.valueOf(prefs.getString("experience_mode", com.example.model.UserExperienceMode.FLOW.name) ?: com.example.model.UserExperienceMode.FLOW.name)
            } catch (e: Exception) { com.example.model.UserExperienceMode.FLOW },
            themeMode = try {
                AppThemeMode.valueOf(prefs.getString("theme_mode", AppThemeMode.SYSTEM.name) ?: AppThemeMode.SYSTEM.name)
            } catch (e: Exception) { AppThemeMode.SYSTEM },
            accentPalette = try {
                AccentPalette.valueOf(prefs.getString("accent_palette", AccentPalette.INDIGO.name) ?: AccentPalette.INDIGO.name)
            } catch (e: Exception) { AccentPalette.INDIGO },
            fontStyle = try {
                AppFontStyle.valueOf(prefs.getString("font_style", AppFontStyle.MODERN_SANS.name) ?: AppFontStyle.MODERN_SANS.name)
            } catch (e: Exception) { AppFontStyle.MODERN_SANS },
            textScale = try {
                AppTextScale.valueOf(prefs.getString("text_scale", AppTextScale.DEFAULT.name) ?: AppTextScale.DEFAULT.name)
            } catch (e: Exception) { AppTextScale.DEFAULT },
            isVibrateEnabled = prefs.getBoolean("vibrate_enabled", true),
            isSoundEnabled = prefs.getBoolean("sound_enabled", true),
            defaultSoundType = try {
                SoundType.valueOf(prefs.getString("default_sound_type", SoundType.SYSTEM_ALARM.name) ?: SoundType.SYSTEM_ALARM.name)
            } catch (e: Exception) { SoundType.SYSTEM_ALARM },
            defaultCustomSoundUri = prefs.getString("default_custom_sound_uri", null),
            defaultCustomSoundName = prefs.getString("default_custom_sound_name", null),
            defaultSnoozeMinutes = prefs.getInt("snooze_minutes", 15),
            defaultReminderHour = prefs.getInt("default_hour", 9),
            defaultReminderMinute = prefs.getInt("default_minute", 0),
            showLockScreenBanner = prefs.getBoolean("lock_screen_banner", true),
            smartHabitsEnabled = prefs.getBoolean("smart_habits", true),
            hasCompletedOnboarding = prefs.getBoolean("completed_onboarding", false),
            userName = prefs.getString("user_name", "Friend") ?: "Friend",
            lastCloudBackupTime = if (prefs.contains("last_cloud_backup")) prefs.getLong("last_cloud_backup", 0L) else null,
            githubRepo = prefs.getString("github_repo", "n1s4t/memora") ?: "n1s4t/memora",
            autoCheckUpdates = prefs.getBoolean("auto_check_updates", true),
            lastUpdateCheckTime = if (prefs.contains("last_update_check")) prefs.getLong("last_update_check", 0L) else null
        )
    }

    fun updateSettings(newSettings: AppSettings) {
        prefs.edit().apply {
            putString("experience_mode", newSettings.experienceMode.name)
            putString("theme_mode", newSettings.themeMode.name)
            putString("accent_palette", newSettings.accentPalette.name)
            putString("font_style", newSettings.fontStyle.name)
            putString("text_scale", newSettings.textScale.name)
            putBoolean("vibrate_enabled", newSettings.isVibrateEnabled)
            putBoolean("sound_enabled", newSettings.isSoundEnabled)
            putString("default_sound_type", newSettings.defaultSoundType.name)
            putString("default_custom_sound_uri", newSettings.defaultCustomSoundUri)
            putString("default_custom_sound_name", newSettings.defaultCustomSoundName)
            putInt("snooze_minutes", newSettings.defaultSnoozeMinutes)
            putInt("default_hour", newSettings.defaultReminderHour)
            putInt("default_minute", newSettings.defaultReminderMinute)
            putBoolean("lock_screen_banner", newSettings.showLockScreenBanner)
            putBoolean("smart_habits", newSettings.smartHabitsEnabled)
            putBoolean("completed_onboarding", newSettings.hasCompletedOnboarding)
            putString("user_name", newSettings.userName)
            putString("github_repo", newSettings.githubRepo)
            putBoolean("auto_check_updates", newSettings.autoCheckUpdates)
            if (newSettings.lastCloudBackupTime != null) {
                putLong("last_cloud_backup", newSettings.lastCloudBackupTime)
            }
            if (newSettings.lastUpdateCheckTime != null) {
                putLong("last_update_check", newSettings.lastUpdateCheckTime)
            }
            apply()
        }
        _settings.value = newSettings
    }

    // Categories
    private fun loadCategories(): List<Category> {
        val userJson = prefs.getString("user_categories", null)
        if (!userJson.isNullOrBlank()) {
            val list = mutableListOf<Category>()
            try {
                val array = JSONArray(userJson)
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        Category(
                            id = obj.getString("id"),
                            name = obj.getString("name"),
                            colorHex = obj.getLong("colorHex"),
                            iconKey = obj.optString("iconKey", "folder")
                        )
                    )
                }
                if (list.isNotEmpty()) return list
            } catch (e: Exception) {
                // fallback
            }
        }

        // Backward compatibility check for custom_categories
        val customJson = prefs.getString("custom_categories", null)
        if (!customJson.isNullOrBlank()) {
            val customList = mutableListOf<Category>()
            try {
                val array = JSONArray(customJson)
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    customList.add(
                        Category(
                            id = obj.getString("id"),
                            name = obj.getString("name"),
                            colorHex = obj.getLong("colorHex"),
                            iconKey = obj.optString("iconKey", "folder")
                        )
                    )
                }
            } catch (e: Exception) {}
            val combined = Category.DEFAULT_CATEGORIES + customList
            saveCategories(combined)
            return combined
        }

        return Category.DEFAULT_CATEGORIES
    }

    fun addCategory(category: Category) {
        val current = _categories.value.toMutableList()
        current.removeAll { it.id == category.id }
        current.add(category)
        saveCategories(current)
    }

    fun updateCategory(category: Category) {
        val current = _categories.value.map {
            if (it.id == category.id) category else it
        }
        saveCategories(current)
    }

    suspend fun deleteCategoryAndReassign(categoryId: String, fallbackId: String = "personal") = withContext(Dispatchers.IO) {
        val current = _categories.value.filter { it.id != categoryId }
        val finalCats = if (current.isEmpty()) Category.DEFAULT_CATEGORIES else current
        saveCategories(finalCats)

        val targetId = if (finalCats.any { it.id == fallbackId }) fallbackId else finalCats.first().id
        val all = reminderDao.getAllRemindersList()
        val affected = all.filter { it.categoryId == categoryId }
        if (affected.isNotEmpty()) {
            val updated = affected.map { it.copy(categoryId = targetId) }
            reminderDao.insertAll(updated)
        }
    }

    fun resetCategoriesToDefault() {
        saveCategories(Category.DEFAULT_CATEGORIES)
    }

    private fun saveCategories(categories: List<Category>) {
        val array = JSONArray()
        categories.forEach {
            val obj = JSONObject()
            obj.put("id", it.id)
            obj.put("name", it.name)
            obj.put("colorHex", it.colorHex)
            obj.put("iconKey", it.iconKey)
            array.put(obj)
        }
        prefs.edit().putString("user_categories", array.toString()).apply()
        _categories.value = categories
    }

    fun getAllCategories(): List<Category> {
        return _categories.value
    }

    // Streak Management
    private fun loadStreakDays(): Int {
        return prefs.getInt("streak_days", 0)
    }

    fun resetStreakToZero() {
        prefs.edit().putInt("streak_days", 0).putLong("streak_reset_time", System.currentTimeMillis()).apply()
        _streakDays.value = 0
    }

    fun setStreakDays(days: Int) {
        prefs.edit().putInt("streak_days", days).apply()
        _streakDays.value = days
    }

    fun incrementStreakIfNewDay() {
        val lastStreakDay = prefs.getInt("last_streak_day_of_year", -1)
        val currentDay = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)
        if (lastStreakDay != currentDay) {
            val newStreak = _streakDays.value + 1
            prefs.edit()
                .putInt("streak_days", newStreak)
                .putInt("last_streak_day_of_year", currentDay)
                .apply()
            _streakDays.value = newStreak
        }
    }

    // Reset All Reminders as New
    suspend fun resetAllRemindersAsNew() = withContext(Dispatchers.IO) {
        val all = reminderDao.getAllRemindersList()
        val updated = all.map { r ->
            r.copy(
                isCompleted = false,
                completedAtMillis = null,
                snoozeCount = 0,
                snoozedUntilMillis = null,
                subtasks = r.subtasks.map { it.copy(isCompleted = false) }
            )
        }
        reminderDao.insertAll(updated)
    }

    // Backup & restore
    suspend fun exportCompleteBackup(reminders: List<Reminder>): String = withContext(Dispatchers.IO) {
        val root = JSONObject()
        root.put("version", 1)
        root.put("timestamp", System.currentTimeMillis())
        root.put("appName", "Memora")

        // 1. Reminders
        val remindersArray = JSONArray()
        reminders.forEach { r ->
            val obj = JSONObject()
            obj.put("title", r.title)
            obj.put("notes", r.notes)
            obj.put("dueDateMillis", r.dueDateMillis ?: JSONObject.NULL)
            obj.put("dueTimeMinutes", r.dueTimeMinutes ?: JSONObject.NULL)
            obj.put("priority", r.priority.name)
            obj.put("categoryId", r.categoryId)
            obj.put("repeatOption", r.repeatOption.name)
            obj.put("isCompleted", r.isCompleted)
            obj.put("completedAtMillis", r.completedAtMillis ?: JSONObject.NULL)
            obj.put("isPinned", r.isPinned)
            obj.put("snoozeCount", r.snoozeCount)
            obj.put("createdAtMillis", r.createdAtMillis)
            
            // Subtasks
            val subArray = JSONArray()
            r.subtasks.forEach { s ->
                val sObj = JSONObject()
                sObj.put("id", s.id)
                sObj.put("title", s.title)
                sObj.put("isCompleted", s.isCompleted)
                subArray.put(sObj)
            }
            obj.put("subtasks", subArray)

            // Location
            r.location?.let { loc ->
                val locObj = JSONObject()
                locObj.put("name", loc.name)
                locObj.put("address", loc.address)
                locObj.put("latitude", loc.latitude)
                locObj.put("longitude", loc.longitude)
                locObj.put("radiusMeters", loc.radiusMeters.toDouble())
                locObj.put("trigger", loc.trigger.name)
                obj.put("location", locObj)
            }

            remindersArray.put(obj)
        }
        root.put("reminders", remindersArray)

        // 2. Categories
        val catArray = JSONArray()
        _categories.value.forEach { c ->
            val cObj = JSONObject()
            cObj.put("id", c.id)
            cObj.put("name", c.name)
            cObj.put("colorHex", c.colorHex)
            cObj.put("iconKey", c.iconKey)
            catArray.put(cObj)
        }
        root.put("categories", catArray)

        // 3. Settings
        val currentSettings = _settings.value
        val settingsObj = JSONObject()
        settingsObj.put("themeMode", currentSettings.themeMode.name)
        settingsObj.put("accentPalette", currentSettings.accentPalette.name)
        settingsObj.put("fontStyle", currentSettings.fontStyle.name)
        settingsObj.put("textScale", currentSettings.textScale.name)
        settingsObj.put("isVibrateEnabled", currentSettings.isVibrateEnabled)
        settingsObj.put("isSoundEnabled", currentSettings.isSoundEnabled)
        settingsObj.put("defaultSnoozeMinutes", currentSettings.defaultSnoozeMinutes)
        settingsObj.put("defaultReminderHour", currentSettings.defaultReminderHour)
        settingsObj.put("defaultReminderMinute", currentSettings.defaultReminderMinute)
        settingsObj.put("showLockScreenBanner", currentSettings.showLockScreenBanner)
        settingsObj.put("smartHabitsEnabled", currentSettings.smartHabitsEnabled)
        root.put("settings", settingsObj)

        root.toString(2)
    }

    suspend fun parseBackupJson(jsonStr: String): ParsedBackupData? = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject(jsonStr)
            val remindersList = mutableListOf<Reminder>()
            val categoriesList = mutableListOf<Category>()

            if (root.has("reminders")) {
                val array = root.getJSONArray("reminders")
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val subArray = obj.optJSONArray("subtasks")
                    val subList = mutableListOf<SubTask>()
                    if (subArray != null) {
                        for (j in 0 until subArray.length()) {
                            val sObj = subArray.getJSONObject(j)
                            subList.add(
                                SubTask(
                                    id = sObj.optString("id", java.util.UUID.randomUUID().toString()),
                                    title = sObj.optString("title", ""),
                                    isCompleted = sObj.optBoolean("isCompleted", false)
                                )
                            )
                        }
                    }

                    val locObj = obj.optJSONObject("location")
                    val location = if (locObj != null) {
                        com.example.model.ReminderLocation(
                            name = locObj.optString("name", ""),
                            address = locObj.optString("address", ""),
                            latitude = locObj.optDouble("latitude", 0.0),
                            longitude = locObj.optDouble("longitude", 0.0),
                            radiusMeters = locObj.optDouble("radiusMeters", 150.0).toFloat(),
                            trigger = try {
                                com.example.model.LocationTrigger.valueOf(locObj.optString("trigger", "ARRIVING"))
                            } catch (e: Exception) { com.example.model.LocationTrigger.ARRIVING }
                        )
                    } else null

                    remindersList.add(
                        Reminder(
                            title = obj.getString("title"),
                            notes = obj.optString("notes", ""),
                            dueDateMillis = if (obj.isNull("dueDateMillis")) null else obj.optLong("dueDateMillis"),
                            dueTimeMinutes = if (obj.isNull("dueTimeMinutes")) null else obj.optInt("dueTimeMinutes"),
                            priority = try { Priority.valueOf(obj.optString("priority", "MEDIUM")) } catch (e: Exception) { Priority.MEDIUM },
                            categoryId = obj.optString("categoryId", "personal"),
                            repeatOption = try { RepeatOption.valueOf(obj.optString("repeatOption", "NONE")) } catch (e: Exception) { RepeatOption.NONE },
                            isCompleted = obj.optBoolean("isCompleted", false),
                            completedAtMillis = if (obj.isNull("completedAtMillis")) null else obj.optLong("completedAtMillis"),
                            isPinned = obj.optBoolean("isPinned", false),
                            snoozeCount = obj.optInt("snoozeCount", 0),
                            createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis()),
                            subtasks = subList,
                            location = location
                        )
                    )
                }
            }

            if (root.has("categories")) {
                val catArray = root.getJSONArray("categories")
                for (i in 0 until catArray.length()) {
                    val obj = catArray.getJSONObject(i)
                    categoriesList.add(
                        Category(
                            id = obj.getString("id"),
                            name = obj.getString("name"),
                            colorHex = obj.getLong("colorHex"),
                            iconKey = obj.optString("iconKey", "folder")
                        )
                    )
                }
            }

            var parsedSettings: AppSettings? = null
            if (root.has("settings")) {
                val sObj = root.getJSONObject("settings")
                parsedSettings = AppSettings(
                    themeMode = try { AppThemeMode.valueOf(sObj.optString("themeMode", AppThemeMode.SYSTEM.name)) } catch (e: Exception) { AppThemeMode.SYSTEM },
                    accentPalette = try { AccentPalette.valueOf(sObj.optString("accentPalette", AccentPalette.INDIGO.name)) } catch (e: Exception) { AccentPalette.INDIGO },
                    fontStyle = try { AppFontStyle.valueOf(sObj.optString("fontStyle", AppFontStyle.MODERN_SANS.name)) } catch (e: Exception) { AppFontStyle.MODERN_SANS },
                    textScale = try { AppTextScale.valueOf(sObj.optString("textScale", AppTextScale.DEFAULT.name)) } catch (e: Exception) { AppTextScale.DEFAULT },
                    isVibrateEnabled = sObj.optBoolean("isVibrateEnabled", true),
                    isSoundEnabled = sObj.optBoolean("isSoundEnabled", true),
                    defaultSnoozeMinutes = sObj.optInt("defaultSnoozeMinutes", 15),
                    defaultReminderHour = sObj.optInt("defaultReminderHour", 9),
                    defaultReminderMinute = sObj.optInt("defaultReminderMinute", 0),
                    showLockScreenBanner = sObj.optBoolean("showLockScreenBanner", true),
                    smartHabitsEnabled = sObj.optBoolean("smartHabitsEnabled", true)
                )
            }

            ParsedBackupData(
                reminders = remindersList,
                categories = categoriesList,
                settings = parsedSettings,
                timestamp = root.optLong("timestamp", System.currentTimeMillis())
            )
        } catch (e: Exception) {
            null
        }
    }

    suspend fun restoreBackup(
        backupData: ParsedBackupData,
        overwrite: Boolean
    ): BackupRestoreSummary = withContext(Dispatchers.IO) {
        if (overwrite) {
            // Overwrite all reminders
            reminderDao.clearAll()
            if (backupData.reminders.isNotEmpty()) {
                reminderDao.insertAll(backupData.reminders)
            }
            // Overwrite categories
            saveCategories(backupData.categories)
            // Apply settings if present
            backupData.settings?.let { updateSettings(it) }

            BackupRestoreSummary(
                remindersRestored = backupData.reminders.size,
                categoriesRestored = backupData.categories.size,
                isOverwritten = true
            )
        } else {
            // Merge with existing
            if (backupData.reminders.isNotEmpty()) {
                reminderDao.insertAll(backupData.reminders)
            }

            // Merge categories without duplicating IDs
            val currentCats = _categories.value.toMutableList()
            var addedCats = 0
            backupData.categories.forEach { importedCat ->
                if (currentCats.none { it.id == importedCat.id }) {
                    currentCats.add(importedCat)
                    addedCats++
                }
            }
            if (addedCats > 0) {
                saveCategories(currentCats)
            }

            BackupRestoreSummary(
                remindersRestored = backupData.reminders.size,
                categoriesRestored = addedCats,
                isOverwritten = false
            )
        }
    }

    suspend fun resetToSampleData() = withContext(Dispatchers.IO) {
        reminderDao.clearAll()
        reminderDao.insertAll(SampleData.generateInitialReminders())
    }
}

data class ParsedBackupData(
    val reminders: List<Reminder>,
    val categories: List<Category>,
    val settings: AppSettings?,
    val timestamp: Long
)

data class BackupRestoreSummary(
    val remindersRestored: Int,
    val categoriesRestored: Int,
    val isOverwritten: Boolean
)
