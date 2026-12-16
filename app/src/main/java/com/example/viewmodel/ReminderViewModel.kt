package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.ReminderRepository
import com.example.engine.NaturalLanguageParser
import com.example.engine.ParsedReminder
import com.example.engine.SmartSuggestion
import com.example.engine.SmartSuggestions
import com.example.model.AppSettings
import com.example.model.Category
import com.example.model.CompletedDateRangeFilter
import com.example.model.DailyCompletionStat
import com.example.model.Priority
import com.example.model.Reminder
import com.example.model.RepeatOption
import com.example.model.WeeklyStatsSummary
import com.example.notification.AlarmScheduler
import com.example.notification.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

enum class FilterPriority { ALL, LOW, MEDIUM, HIGH, URGENT }
enum class FilterStatus { ALL, ACTIVE, COMPLETED }

data class ReminderStats(
    val totalCount: Int = 0,
    val completedCount: Int = 0,
    val activeCount: Int = 0,
    val overdueCount: Int = 0,
    val todayCount: Int = 0,
    val completionRate: Float = 0f,
    val currentStreakDays: Int = 4,
    val highPriorityCompleted: Int = 0
)

class ReminderViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ReminderRepository
    val settings: StateFlow<AppSettings>
    val customCategories: StateFlow<List<Category>>

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow<String?>(null)
    val selectedCategoryFilter = _selectedCategoryFilter.asStateFlow()

    private val _selectedPriorityFilter = MutableStateFlow(FilterPriority.ALL)
    val selectedPriorityFilter = _selectedPriorityFilter.asStateFlow()

    private val _selectedStatusFilter = MutableStateFlow(FilterStatus.ALL)
    val selectedStatusFilter = _selectedStatusFilter.asStateFlow()

    private val _selectedCalendarDateMillis = MutableStateFlow(getStartOfDay(System.currentTimeMillis()))
    val selectedCalendarDateMillis = _selectedCalendarDateMillis.asStateFlow()

    // Completed Tasks Database Search & Filter
    private val _completedSearchQuery = MutableStateFlow("")
    val completedSearchQuery = _completedSearchQuery.asStateFlow()

    private val _completedCategoryFilter = MutableStateFlow<String?>(null)
    val completedCategoryFilter = _completedCategoryFilter.asStateFlow()

    private val _completedDateRangeFilter = MutableStateFlow(CompletedDateRangeFilter.ALL)
    val completedDateRangeFilter = _completedDateRangeFilter.asStateFlow()

    val allReminders: StateFlow<List<Reminder>>

    // Last deleted reminder for undo support
    private val _recentlyDeletedReminder = MutableStateFlow<Reminder?>(null)
    val recentlyDeletedReminder = _recentlyDeletedReminder.asStateFlow()

    // GitHub Release Update State
    private val _updateCheckState = MutableStateFlow<com.example.model.UpdateCheckState>(com.example.model.UpdateCheckState.Idle)
    val updateCheckState = _updateCheckState.asStateFlow()

    private val _pendingUpdateDialog = MutableStateFlow<com.example.model.GitHubReleaseInfo?>(null)
    val pendingUpdateDialog = _pendingUpdateDialog.asStateFlow()

    init {
        val db = AppDatabase.getInstance(application)
        repository = ReminderRepository(db.reminderDao(), application)
        settings = repository.settings
        customCategories = repository.customCategories

        allReminders = repository.allReminders.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        viewModelScope.launch {
            NotificationHelper.createNotificationChannels(application)
            AlarmScheduler.rescheduleAll(application)
            if (settings.value.autoCheckUpdates) {
                checkForUpdates(isManual = false)
            }
        }
    }

    val categories: StateFlow<List<Category>> = repository.categories

    val stats: StateFlow<ReminderStats> = combine(allReminders, repository.streakDays) { reminders, streakDays ->
        val total = reminders.size
        val completed = reminders.count { it.isCompleted }
        val active = total - completed
        val todayStart = getStartOfDay(System.currentTimeMillis())
        val todayEnd = todayStart + 86400000L - 1

        val overdue = reminders.count {
            !it.isCompleted && it.dueDateMillis != null && it.dueDateMillis < todayStart
        }
        val today = reminders.count {
            it.dueDateMillis != null && it.dueDateMillis in todayStart..todayEnd
        }
        val highPriorityDone = reminders.count {
            it.isCompleted && (it.priority == Priority.HIGH || it.priority == Priority.URGENT)
        }
        val rate = if (total > 0) (completed.toFloat() / total.toFloat()) else 0f

        ReminderStats(
            totalCount = total,
            completedCount = completed,
            activeCount = active,
            overdueCount = overdue,
            todayCount = today,
            completionRate = rate,
            currentStreakDays = streakDays,
            highPriorityCompleted = highPriorityDone
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ReminderStats()
    )

    // Weekly Completion Summary for Bar Chart visualization
    val weeklyCompletionSummary: StateFlow<WeeklyStatsSummary> = combine(allReminders, categories) { reminders, cats ->
        val now = System.currentTimeMillis()
        val todayStart = getStartOfDay(now)
        val categoryMap = cats.associateBy { it.id }

        // Compute 7 days from 6 days ago up to today
        val dailyList = (6 downTo 0).map { offset ->
            val dayStart = todayStart - (offset * 86400000L)
            val dayEnd = dayStart + 86400000L - 1
            val cal = Calendar.getInstance().apply { timeInMillis = dayStart }
            val dayLabel = when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.SUNDAY -> "Sun"
                Calendar.MONDAY -> "Mon"
                Calendar.TUESDAY -> "Tue"
                Calendar.WEDNESDAY -> "Wed"
                Calendar.THURSDAY -> "Thu"
                Calendar.FRIDAY -> "Fri"
                Calendar.SATURDAY -> "Sat"
                else -> "Day"
            }
            val month = cal.get(Calendar.MONTH) + 1
            val dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
            val dateFormatted = "$month/$dayOfMonth"

            val dayCompleted = reminders.filter { r ->
                r.isCompleted && ((r.completedAtMillis ?: r.dueDateMillis ?: r.createdAtMillis) in dayStart..dayEnd)
            }

            DailyCompletionStat(
                dayLabel = if (offset == 0) "Today" else dayLabel,
                dateFormatted = dateFormatted,
                dayStartMillis = dayStart,
                dayEndMillis = dayEnd,
                count = dayCompleted.size,
                isToday = offset == 0,
                completedReminders = dayCompleted
            )
        }

        val totalThisWeek = dailyList.sumOf { it.count }
        val dailyAverage = totalThisWeek / 7f
        val bestDay = dailyList.maxByOrNull { it.count }
        val bestDayLabel = bestDay?.let { if (it.isToday) "Today" else it.dayLabel } ?: "None"
        val bestDayCount = bestDay?.count ?: 0

        // Find top completed category this week
        val weekCompletedReminders = dailyList.flatMap { it.completedReminders }
        val topCatId = weekCompletedReminders
            .groupBy { it.categoryId }
            .maxByOrNull { it.value.size }
            ?.key
        val topCategoryName = topCatId?.let { categoryMap[it]?.name } ?: "General"

        WeeklyStatsSummary(
            dailyStats = dailyList,
            totalThisWeek = totalThisWeek,
            dailyAverage = dailyAverage,
            bestDayLabel = bestDayLabel,
            bestDayCount = bestDayCount,
            topCategoryName = topCategoryName
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WeeklyStatsSummary()
    )

    // All Completed Reminders (historical database list)
    val completedReminders: StateFlow<List<Reminder>> = allReminders.map { reminders ->
        reminders.filter { it.isCompleted }
            .sortedByDescending { it.completedAtMillis ?: it.dueDateMillis ?: it.createdAtMillis }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Filtered & Searched Completed Database StateFlow
    val filteredCompletedReminders: StateFlow<List<Reminder>> = combine(
        completedReminders,
        _completedSearchQuery,
        _completedCategoryFilter,
        _completedDateRangeFilter
    ) { completed, query, catFilter, dateFilter ->
        val now = System.currentTimeMillis()
        val todayStart = getStartOfDay(now)
        val sevenDaysAgo = todayStart - (6 * 86400000L)
        val thirtyDaysAgo = todayStart - (29 * 86400000L)

        completed.filter { reminder ->
            val matchesQuery = if (query.isBlank()) true else {
                reminder.title.contains(query, ignoreCase = true) ||
                reminder.notes.contains(query, ignoreCase = true) ||
                reminder.subtasks.any { it.title.contains(query, ignoreCase = true) }
            }

            val matchesCategory = if (catFilter == null) true else reminder.categoryId == catFilter

            val completionTime = reminder.completedAtMillis ?: reminder.dueDateMillis ?: reminder.createdAtMillis
            val matchesDateRange = when (dateFilter) {
                CompletedDateRangeFilter.ALL -> true
                CompletedDateRangeFilter.LAST_7_DAYS -> completionTime >= sevenDaysAgo
                CompletedDateRangeFilter.LAST_30_DAYS -> completionTime >= thirtyDaysAgo
            }

            matchesQuery && matchesCategory && matchesDateRange
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategoryFilter(categoryId: String?) {
        _selectedCategoryFilter.value = categoryId
    }

    fun setPriorityFilter(priority: FilterPriority) {
        _selectedPriorityFilter.value = priority
    }

    fun setStatusFilter(status: FilterStatus) {
        _selectedStatusFilter.value = status
    }

    fun setSelectedCalendarDate(dateMillis: Long) {
        _selectedCalendarDateMillis.value = getStartOfDay(dateMillis)
    }

    fun parseNaturalLanguage(text: String): ParsedReminder {
        return NaturalLanguageParser.parse(text)
    }

    fun addReminder(reminder: Reminder) {
        viewModelScope.launch {
            val id = repository.insertReminder(reminder)
            val inserted = reminder.copy(id = id)
            AlarmScheduler.scheduleReminderAlarm(getApplication(), inserted)
        }
    }

    fun addFromSmartSuggestion(suggestion: SmartSuggestion) {
        val todayStart = getStartOfDay(System.currentTimeMillis())
        val reminder = Reminder(
            title = suggestion.title,
            notes = suggestion.description,
            dueDateMillis = todayStart,
            dueTimeMinutes = suggestion.suggestedHour * 60 + suggestion.suggestedMinute,
            priority = suggestion.priority,
            categoryId = suggestion.categoryId,
            repeatOption = suggestion.repeatOption
        )
        addReminder(reminder)
    }

    fun updateReminder(reminder: Reminder) {
        viewModelScope.launch {
            repository.updateReminder(reminder)
            AlarmScheduler.cancelReminderAlarm(getApplication(), reminder.id)
            AlarmScheduler.scheduleReminderAlarm(getApplication(), reminder)
        }
    }

    fun deleteReminder(reminder: Reminder) {
        viewModelScope.launch {
            _recentlyDeletedReminder.value = reminder
            repository.deleteReminder(reminder)
            AlarmScheduler.cancelReminderAlarm(getApplication(), reminder.id)
        }
    }

    fun undoDelete() {
        val deleted = _recentlyDeletedReminder.value ?: return
        viewModelScope.launch {
            val restoredId = repository.insertReminder(deleted)
            AlarmScheduler.scheduleReminderAlarm(getApplication(), deleted.copy(id = restoredId))
            if (_recentlyDeletedReminder.value == deleted) {
                _recentlyDeletedReminder.value = null
            }
        }
    }

    fun clearRecentlyDeleted() {
        _recentlyDeletedReminder.value = null
    }

    fun toggleCompletion(reminder: Reminder) {
        viewModelScope.launch {
            val willBeCompleted = !reminder.isCompleted
            repository.toggleCompletion(reminder)
            if (willBeCompleted) {
                if (reminder.repeatOption != RepeatOption.NONE) {
                    // Recurring reminder: schedule next occurrence alarm immediately
                    val updated = repository.getReminderById(reminder.id)
                    if (updated != null) {
                        AlarmScheduler.scheduleReminderAlarm(getApplication(), updated)
                    }
                } else {
                    AlarmScheduler.cancelReminderAlarm(getApplication(), reminder.id)
                }
            } else {
                val updated = repository.getReminderById(reminder.id)
                if (updated != null && updated.dueDateMillis != null) {
                    AlarmScheduler.scheduleReminderAlarm(getApplication(), updated)
                }
            }
        }
    }

    fun toggleSubtask(reminder: Reminder, subtaskId: String) {
        viewModelScope.launch {
            repository.toggleSubtask(reminder, subtaskId)
        }
    }

    fun snoozeReminder(reminder: Reminder, minutes: Int) {
        viewModelScope.launch {
            repository.snoozeReminder(reminder, minutes)
            AlarmScheduler.scheduleSnoozeAlarm(
                context = getApplication(),
                reminderId = reminder.id,
                snoozeMinutes = minutes,
                title = reminder.title,
                notes = reminder.notes,
                isUrgent = reminder.priority == Priority.URGENT || reminder.priority == Priority.HIGH,
                repeatOptionStr = reminder.repeatOption.name,
                soundTypeStr = reminder.soundType.name,
                customSoundUri = reminder.customSoundUri
            )
        }
    }

    fun triggerTestAlarm() {
        NotificationHelper.showReminderNotification(
            context = getApplication(),
            reminderId = 999999L,
            title = "Memora Alarm Test",
            notes = "Tap 'Yes, Got Reminded' or 'Snooze' to verify alarm notifications!",
            isUrgent = true,
            repeatOptionStr = "DAILY"
        )
    }

    fun setCompletedSearchQuery(query: String) {
        _completedSearchQuery.value = query
    }

    fun setCompletedCategoryFilter(categoryId: String?) {
        _completedCategoryFilter.value = categoryId
    }

    fun setCompletedDateRangeFilter(filter: CompletedDateRangeFilter) {
        _completedDateRangeFilter.value = filter
    }

    fun uncompleteReminder(reminder: Reminder) {
        viewModelScope.launch {
            val uncompleted = reminder.copy(
                isCompleted = false,
                completedAtMillis = null,
                subtasks = reminder.subtasks.map { it.copy(isCompleted = false) }
            )
            repository.updateReminder(uncompleted)
            if (uncompleted.dueDateMillis != null) {
                AlarmScheduler.scheduleReminderAlarm(getApplication(), uncompleted)
            }
        }
    }

    fun deleteCompletedPermanently(reminder: Reminder) {
        viewModelScope.launch {
            _recentlyDeletedReminder.value = reminder
            repository.deleteReminder(reminder)
        }
    }

    fun clearCompleted() {
        viewModelScope.launch {
            repository.clearCompleted()
        }
    }

    fun addCategory(name: String, colorHex: Long, iconKey: String) {
        val id = name.lowercase().replace(" ", "_") + "_" + System.currentTimeMillis() % 10000
        val category = Category(id = id, name = name, colorHex = colorHex, iconKey = iconKey)
        repository.addCategory(category)
    }

    fun updateCategory(category: Category) {
        repository.updateCategory(category)
    }

    fun deleteCategory(categoryId: String, fallbackCategoryId: String = "personal") {
        viewModelScope.launch {
            repository.deleteCategoryAndReassign(categoryId, fallbackCategoryId)
        }
    }

    fun resetCategoriesToDefault() {
        repository.resetCategoriesToDefault()
    }

    fun resetStreakToZero() {
        repository.resetStreakToZero()
    }

    fun setStreakDays(days: Int) {
        repository.setStreakDays(days)
    }

    fun resetDemoReminders() {
        viewModelScope.launch {
            repository.resetDemoReminders()
            allReminders.value.filter { !it.isCompleted && it.dueDateMillis != null }.forEach {
                AlarmScheduler.scheduleReminderAlarm(getApplication(), it)
            }
        }
    }

    fun resetAllRemindersAsNew() {
        viewModelScope.launch {
            repository.resetAllRemindersAsNew()
            // Reschedule active alarms
            allReminders.value.filter { it.dueDateMillis != null }.forEach {
                AlarmScheduler.scheduleReminderAlarm(getApplication(), it.copy(isCompleted = false))
            }
        }
    }

    fun setExperienceMode(mode: com.example.model.UserExperienceMode) {
        updateSettings(settings.value.copy(experienceMode = mode))
    }

    fun setUserName(name: String) {
        updateSettings(settings.value.copy(userName = name.ifBlank { "Friend" }))
    }

    fun enableSmartRoutine(routine: com.example.model.SmartRoutine) {
        val todayStart = getStartOfDay(System.currentTimeMillis())
        val reminder = Reminder(
            title = "${routine.emoji} ${routine.title}",
            notes = routine.description,
            dueDateMillis = todayStart,
            dueTimeMinutes = routine.hour * 60 + routine.minute,
            priority = routine.priority,
            categoryId = routine.categoryId,
            repeatOption = routine.repeatOption,
            isPinned = true
        )
        addReminder(reminder)
    }

    fun isRoutineActive(routine: com.example.model.SmartRoutine): Boolean {
        return allReminders.value.any {
            it.title.contains(routine.title, ignoreCase = true) && !it.isCompleted
        }
    }

    fun updateSettings(newSettings: AppSettings) {
        repository.updateSettings(newSettings)
    }

    fun testTriggerNotification(reminder: Reminder) {
        NotificationHelper.showReminderNotification(
            context = getApplication(),
            reminderId = reminder.id,
            title = reminder.title,
            notes = reminder.notes,
            isUrgent = reminder.priority == Priority.HIGH || reminder.priority == Priority.URGENT,
            repeatOptionStr = reminder.repeatOption.name
        )
    }

    fun exportBackup(onExportReady: (String) -> Unit) {
        viewModelScope.launch {
            val json = repository.exportCompleteBackup(allReminders.value)
            onExportReady(json)
        }
    }

    suspend fun parseBackup(jsonString: String): com.example.data.ParsedBackupData? {
        return repository.parseBackupJson(jsonString)
    }

    fun restoreBackup(
        backupData: com.example.data.ParsedBackupData,
        overwrite: Boolean,
        onComplete: (com.example.data.BackupRestoreSummary) -> Unit
    ) {
        viewModelScope.launch {
            val summary = repository.restoreBackup(backupData, overwrite)
            // Re-schedule alarms for any active reminders
            allReminders.value.filter { !it.isCompleted && it.dueDateMillis != null }.forEach {
                AlarmScheduler.scheduleReminderAlarm(getApplication(), it)
            }
            onComplete(summary)
        }
    }

    fun clearAllDataAndResetStreak() {
        viewModelScope.launch {
            repository.clearAllRemindersAndResetStreak()
        }
    }

    fun resetToSampleData() {
        viewModelScope.launch {
            repository.resetToSampleData()
        }
    }

    // GitHub Update Methods
    fun checkForUpdates(isManual: Boolean = false) {
        viewModelScope.launch {
            if (isManual) {
                _updateCheckState.value = com.example.model.UpdateCheckState.Checking
            }

            val currentVersion = com.example.BuildConfig.VERSION_NAME
            val repo = settings.value.githubRepo.ifBlank { "n1s4t/memora" }

            val result = com.example.network.GitHubUpdateChecker.checkLatestRelease(repo, currentVersion)
            result.onSuccess { releaseInfo ->
                val now = System.currentTimeMillis()
                repository.updateSettings(settings.value.copy(lastUpdateCheckTime = now))

                if (releaseInfo != null) {
                    if (releaseInfo.isNewer) {
                        _updateCheckState.value = com.example.model.UpdateCheckState.UpdateAvailable(releaseInfo)
                        _pendingUpdateDialog.value = releaseInfo
                    } else {
                        _updateCheckState.value = com.example.model.UpdateCheckState.UpToDate(currentVersion, now)
                    }
                } else {
                    _updateCheckState.value = com.example.model.UpdateCheckState.UpToDate(currentVersion, now)
                }
            }.onFailure { error ->
                if (isManual) {
                    _updateCheckState.value = com.example.model.UpdateCheckState.Error(error.message ?: "Failed to check for updates")
                }
            }
        }
    }

    fun showUpdateDialog(releaseInfo: com.example.model.GitHubReleaseInfo) {
        _pendingUpdateDialog.value = releaseInfo
    }

    fun dismissUpdateDialog() {
        _pendingUpdateDialog.value = null
    }

    fun updateGitHubRepo(newRepo: String) {
        repository.updateSettings(settings.value.copy(githubRepo = newRepo.trim()))
    }

    companion object {
        fun getStartOfDay(timestamp: Long): Long {
            val cal = Calendar.getInstance().apply {
                timeInMillis = timestamp
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            return cal.timeInMillis
        }
    }
}
