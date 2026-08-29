package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Category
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
    var showFilterRow by remember { mutableStateOf(false) }
    var showStreakDialog by remember { mutableStateOf(false) }

    var hasNotificationPermission by remember {
        mutableStateOf(NotificationHelper.hasNotificationPermission(context))
    }
    var showNotifPermissionDialog by remember { mutableStateOf(false) }

    val todayStart = ReminderViewModel.getStartOfDay(System.currentTimeMillis())
    val todayEnd = todayStart + 86400000L - 1

    // Filter reminders for Today or Search results
    val todayReminders = remember(allReminders, searchQuery, priorityFilter, categoryFilter) {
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
                val isDueToday = r.dueDateMillis != null && r.dueDateMillis in todayStart..todayEnd
                val isOverdue = !r.isCompleted && r.dueDateMillis != null && r.dueDateMillis < todayStart
                (isDueToday || isOverdue || r.isPinned) && matchesPriority && matchesCategory
            }
        }
    }

    val overdueReminders = todayReminders.filter { !it.isCompleted && it.dueDateMillis != null && it.dueDateMillis < todayStart }
    val activeTodayReminders = todayReminders.filter { !it.isCompleted && (it.dueDateMillis == null || it.dueDateMillis >= todayStart) }
    val completedTodayReminders = todayReminders.filter { it.isCompleted }

    // Find the next upcoming reminder for the Hero Card
    val nextUpcomingReminder = remember(activeTodayReminders) {
        activeTodayReminders
            .filter { !it.isCompleted }
            .minByOrNull { it.dueTimeMinutes ?: 1440 }
    }

    val greetingText = remember(settings.userName) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val greeting = when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
        val name = if (settings.userName.isNotBlank() && settings.userName != "Friend") settings.userName else ""
        if (name.isNotBlank()) "$greeting, $name 👋" else "$greeting 👋"
    }

    val dateFormatted = remember {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date())
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 96.dp)
        ) {
            // Header Section: Friendly Greeting & Mode Badge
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
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        ) {
                            Text(
                                text = dateFormatted.uppercase(Locale.getDefault()),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = greetingText,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Experience Mode & Streak badges (Always visible, non-clipped)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                modifier = Modifier.padding(end = 6.dp)
                            ) {
                                Text(
                                    text = "${settings.experienceMode.emoji} ${settings.experienceMode.title}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFF97316).copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, Color(0xFFF97316).copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { showStreakDialog = true }
                                    .testTag("badge_daily_streak")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalFireDepartment,
                                        contentDescription = "Streak",
                                        tint = Color(0xFFEA580C),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${stats.currentStreakDays}d",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFEA580C)
                                    )
                                }
                            }
                        }
                    }

                    // Notification Permission Warning Banner (if disabled on API 33+)
                    if (!hasNotificationPermission) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { showNotifPermissionDialog = true }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.NotificationsOff,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Notifications disabled. Enable to receive reminder alerts.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = { showNotifPermissionDialog = true },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Text("Enable", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Progress Overview Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Circular Progress Ring
                            val animatedProgress by animateFloatAsState(
                                targetValue = stats.completionRate,
                                label = "progress_anim"
                            )
                            val primary = MaterialTheme.colorScheme.primary
                            val track = MaterialTheme.colorScheme.surfaceVariant

                            Box(
                                modifier = Modifier.size(54.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(50.dp)) {
                                    drawCircle(
                                        color = track,
                                        style = Stroke(width = 5.dp.toPx())
                                    )
                                    drawArc(
                                        color = primary,
                                        startAngle = -90f,
                                        sweepAngle = 360f * animatedProgress,
                                        useCenter = false,
                                        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }
                                Text(
                                    text = "${(stats.completionRate * 100).toInt()}%",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (stats.completedCount == stats.totalCount && stats.totalCount > 0) {
                                        "All tasks completed! 🎉"
                                    } else {
                                        "${stats.completedCount} of ${stats.totalCount} completed"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (stats.overdueCount > 0) "${stats.overdueCount} overdue • ${stats.activeCount} remaining" else "${stats.activeCount} active tasks remaining",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (stats.overdueCount > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Next Reminder Hero Card
                    val heroCategory = categories.find { it.id == nextUpcomingReminder?.categoryId }
                    NextReminderHeroCard(
                        nextReminder = nextUpcomingReminder,
                        category = heroCategory,
                        onComplete = { viewModel.toggleCompletion(it) },
                        onEdit = { onEditReminder(it) },
                        onQuickAdd = onOpenCreateReminder
                    )

                    Spacer(modifier = Modifier.height(14.dp))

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
                            placeholder = { Text("Search reminders...", fontSize = 14.sp) },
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
                                        FilterPriority.LOW -> "🌱 Gentle"
                                        FilterPriority.MEDIUM -> "🔵 Flow"
                                        FilterPriority.HIGH -> "🟠 Focus"
                                        FilterPriority.URGENT -> "🔴 Critical"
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

            // Smart Routines Section (Night Routine, Morning Momentum, Hydration)
            if (searchQuery.isBlank() && settings.smartHabitsEnabled) {
                item {
                    SmartRoutinesSection(
                        isRoutineActive = { viewModel.isRoutineActive(it) },
                        onEnableRoutine = { viewModel.enableSmartRoutine(it) },
                        modifier = Modifier.padding(bottom = 12.dp)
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
                        text = if (searchQuery.isNotBlank()) "Search Results (${activeTodayReminders.size})" else "Active Today (${activeTodayReminders.size})",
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

            // Empty State
            if (todayReminders.isEmpty()) {
                item {
                    EmptyStateView(
                        title = if (searchQuery.isNotBlank()) "No Matching Reminders" else "No memories yet 🌱",
                        subtitle = if (searchQuery.isNotBlank()) "Try searching for a different keyword or tag." else "Start with one small reminder to brighten your day.",
                        actionLabel = "Create Reminder",
                        onAction = onOpenCreateReminder,
                        isSearchResult = searchQuery.isNotBlank()
                    )
                }
            }
        }

        // Floating Action Button for Quick Add
        FloatingActionButton(
            onClick = onOpenCreateReminder,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp)
                .testTag("fab_add_reminder"),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            shape = RoundedCornerShape(18.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Reminder",
                modifier = Modifier.size(26.dp)
            )
        }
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
            accentColor = Color(settings.accentPalette.primaryHex)
        )
    }
}
