package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Priority
import com.example.model.Reminder
import com.example.model.UserExperienceMode
import com.example.notification.NotificationHelper
import com.example.ui.components.EmptyStateView
import com.example.ui.components.NextReminderHeroCard
import com.example.ui.components.NotificationPermissionDialog
import com.example.ui.components.SmartRoutinesSection
import com.example.ui.components.SnoozeDialog
import com.example.ui.components.SwipeableReminderItem
import com.example.viewmodel.FilterPriority
import com.example.viewmodel.ReminderViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun TodayScreen(
    viewModel: ReminderViewModel,
    onOpenCreateReminder: () -> Unit,
    onEditReminder: (Reminder) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val allReminders by viewModel.allReminders.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val priorityFilter by viewModel.selectedPriorityFilter.collectAsState()
    val categoryFilter by viewModel.selectedCategoryFilter.collectAsState()

    var reminderToSnooze by remember { mutableStateOf<Reminder?>(null) }
    var showRoutines by remember { mutableStateOf(false) }
    var showFilterRow by remember { mutableStateOf(false) }
    var showStreakDialog by remember { mutableStateOf(false) }

    var hasNotificationPermission by remember {
        mutableStateOf(NotificationHelper.hasNotificationPermission(context))
    }
    var showNotifPermissionDialog by remember { mutableStateOf(false) }

    val todayStart = ReminderViewModel.getStartOfDay(System.currentTimeMillis())
    val tomorrowStart = Calendar.getInstance().apply {
        timeInMillis = todayStart
        add(Calendar.DAY_OF_YEAR, 1)
    }.timeInMillis

    // Filter reminders for Today or Search results
    val todayReminders = remember(allReminders, searchQuery, priorityFilter, categoryFilter, todayStart) {
        allReminders.filter { r ->
            val matchesSearch = if (searchQuery.isBlank()) true else {
                r.title.contains(searchQuery, ignoreCase = true) || r.notes.contains(searchQuery, ignoreCase = true)
            }
            val matchesPriority = when (priorityFilter) {
                FilterPriority.ALL -> true
                FilterPriority.LOW -> r.priority == Priority.LOW
                FilterPriority.MEDIUM -> r.priority == Priority.MEDIUM
                FilterPriority.HIGH -> r.priority == Priority.HIGH
                FilterPriority.URGENT -> r.priority == Priority.URGENT
            }
            val matchesCategory = categoryFilter == null || r.categoryId == categoryFilter

            if (searchQuery.isNotBlank()) {
                matchesSearch && matchesPriority && matchesCategory
            } else {
                val isDueToday = r.dueDateMillis != null && r.dueDateMillis in todayStart until tomorrowStart
                val isOverdue = !r.isCompleted && r.dueDateMillis != null && r.dueDateMillis < todayStart
                val isUnscheduled = r.dueDateMillis == null && !r.isCompleted
                val wasCompletedToday = r.completedAtMillis?.let { it in todayStart until tomorrowStart } == true
                (isDueToday || isOverdue || isUnscheduled || wasCompletedToday || r.isPinned) &&
                    matchesPriority && matchesCategory
            }
        }
    }

    val overdueReminders = todayReminders.filter { !it.isCompleted && it.dueDateMillis != null && it.dueDateMillis < todayStart }
    val activeTodayReminders = todayReminders.filter { !it.isCompleted && (it.dueDateMillis == null || it.dueDateMillis >= todayStart) }
    val completedTodayReminders = todayReminders.filter { it.isCompleted }

    val nextUpcomingReminder = if (searchQuery.isBlank()) {
        activeTodayReminders
            .filter { it.dueDateMillis?.let { date -> date in todayStart until tomorrowStart } == true }
            .minByOrNull { it.dueTimeMinutes ?: 9 * 60 }
    } else null

    val dateFormatted = remember {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date())
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 96.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Today", style = MaterialTheme.typography.headlineLarge)
                            Text(
                                dateFormatted,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (stats.currentStreakDays > 0) {
                            IconButton(
                                onClick = { showStreakDialog = true },
                                modifier = Modifier.testTag("badge_daily_streak")
                            ) {
                                Icon(
                                    Icons.Default.LocalFireDepartment,
                                    contentDescription = "Streak: ${stats.currentStreakDays} days",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    if (!hasNotificationPermission && allReminders.any { !it.isCompleted && it.dueDateMillis != null }) {
                        TextButton(onClick = { showNotifPermissionDialog = true }) {
                            Text("Turn on reminder alerts")
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (stats.totalCount > 0) {
                        Text(
                            "${stats.completedCount} of ${stats.totalCount} completed",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    nextUpcomingReminder?.let { reminder ->
                        NextReminderHeroCard(
                            nextReminder = reminder,
                            category = categories.find { it.id == reminder.categoryId },
                            onComplete = viewModel::toggleCompletion,
                            onEdit = onEditReminder
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    // Search & Filter Bar (Only show advanced filter dropdown in Flow/Orbit mode)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.setSearchQuery(it) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("search_bar"),
                            placeholder = { Text("Search reminders", fontSize = 14.sp) },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            },
                            trailingIcon = {
                                if (searchQuery.isNotBlank()) {
                                    IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            singleLine = true
                        )

                        if (settings.experienceMode != UserExperienceMode.BREEZE) {
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = { showFilterRow = !showFilterRow },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (showFilterRow || priorityFilter != FilterPriority.ALL || categoryFilter != null) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else MaterialTheme.colorScheme.surfaceVariant
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FilterList,
                                    contentDescription = "Filters",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    // Expanded filter chips (Flow / Orbit mode)
                    AnimatedVisibility(visible = showFilterRow && settings.experienceMode != UserExperienceMode.BREEZE) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                        ) {
                            Text("Filter by Priority:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterPriority.values().forEach { prio ->
                                    val label = when (prio) {
                                        FilterPriority.ALL -> "All"
                                        FilterPriority.LOW -> "Low"
                                        FilterPriority.MEDIUM -> "Normal"
                                        FilterPriority.HIGH -> "High"
                                        FilterPriority.URGENT -> "Urgent"
                                    }
                                    FilterChip(
                                        selected = priorityFilter == prio,
                                        onClick = { viewModel.setPriorityFilter(prio) },
                                        label = { Text(label, fontSize = 11.sp) }
                                    )
                                }
                            }

                            if (categoryFilter != null || priorityFilter != FilterPriority.ALL) {
                                TextButton(
                                    onClick = {
                                        viewModel.setPriorityFilter(FilterPriority.ALL)
                                        viewModel.setCategoryFilter(null)
                                    }
                                ) {
                                    Text("Reset Filters", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }

            if (todayReminders.isEmpty()) {
                item {
                    val isFiltering = searchQuery.isNotBlank() ||
                        priorityFilter != FilterPriority.ALL || categoryFilter != null
                    EmptyStateView(
                        title = if (isFiltering) "No matching reminders" else "Nothing on your list today",
                        subtitle = if (isFiltering) "Try a different search or clear your filters."
                            else "Add something you want to remember.",
                        actionLabel = if (isFiltering) "Clear filters" else null,
                        onAction = if (isFiltering) {
                            {
                                viewModel.setSearchQuery("")
                                viewModel.setPriorityFilter(FilterPriority.ALL)
                                viewModel.setCategoryFilter(null)
                            }
                        } else null,
                        isSearchResult = isFiltering
                    )
                }
            }

            // Overdue Tasks Section (if any)
            if (overdueReminders.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Overdue",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Overdue (${overdueReminders.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                items(overdueReminders, key = { it.id }) { reminder ->
                    val category = categories.find { it.id == reminder.categoryId }
                    SwipeableReminderItem(
                        reminder = reminder,
                        category = category,
                        onToggleComplete = { viewModel.toggleCompletion(reminder) },
                        onToggleSubtask = { subId -> viewModel.toggleSubtask(reminder, subId) },
                        onEdit = { onEditReminder(reminder) },
                        onDelete = { viewModel.deleteReminder(reminder) },
                        onSnooze = { mins -> viewModel.snoozeReminder(reminder, mins) },
                        onTestNotification = { viewModel.testTriggerNotification(reminder) }
                    )
                }
            }

            // Active Tasks Section
            if (activeTodayReminders.isNotEmpty()) {
                item {
                    Text(
                        text = if (searchQuery.isNotBlank()) "Search Results (${activeTodayReminders.size})" else "Reminders (${activeTodayReminders.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }

                items(activeTodayReminders, key = { it.id }) { reminder ->
                    val category = categories.find { it.id == reminder.categoryId }
                    SwipeableReminderItem(
                        reminder = reminder,
                        category = category,
                        onToggleComplete = { viewModel.toggleCompletion(reminder) },
                        onToggleSubtask = { subId -> viewModel.toggleSubtask(reminder, subId) },
                        onEdit = { onEditReminder(reminder) },
                        onDelete = { viewModel.deleteReminder(reminder) },
                        onSnooze = { mins -> viewModel.snoozeReminder(reminder, mins) },
                        onTestNotification = { viewModel.testTriggerNotification(reminder) }
                    )
                }
            }

            // Completed Tasks Section
            if (completedTodayReminders.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Completed (${completedTodayReminders.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                items(completedTodayReminders, key = { it.id }) { reminder ->
                    val category = categories.find { it.id == reminder.categoryId }
                    SwipeableReminderItem(
                        reminder = reminder,
                        category = category,
                        onToggleComplete = { viewModel.toggleCompletion(reminder) },
                        onToggleSubtask = { subId -> viewModel.toggleSubtask(reminder, subId) },
                        onEdit = { onEditReminder(reminder) },
                        onDelete = { viewModel.deleteReminder(reminder) },
                        onSnooze = { mins -> viewModel.snoozeReminder(reminder, mins) },
                        onTestNotification = { viewModel.testTriggerNotification(reminder) }
                    )
                }
            }

            if (searchQuery.isBlank() && settings.smartHabitsEnabled) {
                item {
                    TextButton(
                        onClick = { showRoutines = !showRoutines },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Text(if (showRoutines) "Hide routines" else "Browse routines")
                    }
                    if (showRoutines) {
                        SmartRoutinesSection(
                            isRoutineActive = viewModel::isRoutineActive,
                            onEnableRoutine = viewModel::enableSmartRoutine,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = onOpenCreateReminder,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp)
                .testTag("fab_add_reminder")
                .semantics { contentDescription = "Add reminder" },
            icon = { Icon(Icons.Default.Add, contentDescription = null) },
            text = { Text("Add reminder") },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    }

    // Snooze dialog
    reminderToSnooze?.let { reminder ->
        SnoozeDialog(
            reminder = reminder,
            onDismiss = { reminderToSnooze = null },
            onSnoozeSelected = { minutes ->
                viewModel.snoozeReminder(reminder, minutes)
                reminderToSnooze = null
            }
        )
    }

    // Streak Reset Dialog
    if (showStreakDialog) {
        AlertDialog(
            onDismissRequest = { showStreakDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocalFireDepartment, null, tint = Color(0xFFEA580C))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Daily Streak", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Text(
                        text = "You're currently on a ${stats.currentStreakDays}-day streak of completing tasks!",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "You can reset your streak count back to 0 at any time.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetStreakToZero()
                        showStreakDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C))
                ) {
                    Text("Reset Streak to 0")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStreakDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    // Friendly Notification Permission Dialog
    if (showNotifPermissionDialog && !hasNotificationPermission) {
        NotificationPermissionDialog(
            onDismiss = { showNotifPermissionDialog = false },
            onPermissionResult = { isGranted ->
                hasNotificationPermission = isGranted
            },
            accentColor = MaterialTheme.colorScheme.primary
        )
    }
}
