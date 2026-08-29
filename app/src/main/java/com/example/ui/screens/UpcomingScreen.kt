package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Reminder
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ReminderItemCard
import com.example.ui.components.SwipeableReminderItem
import com.example.viewmodel.ReminderViewModel
import java.util.Calendar

@Composable
fun UpcomingScreen(
    viewModel: ReminderViewModel,
    onOpenCreateReminder: () -> Unit,
    onEditReminder: (Reminder) -> Unit,
    modifier: Modifier = Modifier
) {
    val allReminders by viewModel.allReminders.collectAsState()
    val categories by viewModel.categories.collectAsState()

    val todayStart = ReminderViewModel.getStartOfDay(System.currentTimeMillis())
    val tomorrowStart = todayStart + 86400000L
    val endOfWeek = todayStart + 7 * 86400000L
    val endOfNextWeek = todayStart + 14 * 86400000L

    val upcomingReminders = remember(allReminders) {
        allReminders.filter { !it.isCompleted && it.dueDateMillis != null && it.dueDateMillis >= tomorrowStart }
    }

    val tomorrowList = upcomingReminders.filter { (it.dueDateMillis ?: 0L) in tomorrowStart until (tomorrowStart + 86400000L) }
    val thisWeekList = upcomingReminders.filter { (it.dueDateMillis ?: 0L) in (tomorrowStart + 86400000L) until endOfWeek }
    val nextWeekList = upcomingReminders.filter { (it.dueDateMillis ?: 0L) in endOfWeek until endOfNextWeek }
    val laterList = upcomingReminders.filter { (it.dueDateMillis ?: 0L) >= endOfNextWeek }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 96.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Text(
                        text = "PLAN AHEAD",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Upcoming Reminders",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${upcomingReminders.size} scheduled in the pipeline",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Tomorrow
            if (tomorrowList.isNotEmpty()) {
                item {
                    SectionHeader("Tomorrow", tomorrowList.size)
                }
                items(tomorrowList, key = { it.id }) { reminder ->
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

            // This Week
            if (thisWeekList.isNotEmpty()) {
                item {
                    SectionHeader("This Week", thisWeekList.size)
                }
                items(thisWeekList, key = { it.id }) { reminder ->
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

            // Next Week
            if (nextWeekList.isNotEmpty()) {
                item {
                    SectionHeader("Next Week", nextWeekList.size)
                }
                items(nextWeekList, key = { it.id }) { reminder ->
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

            // Later
            if (laterList.isNotEmpty()) {
                item {
                    SectionHeader("Later & Future", laterList.size)
                }
                items(laterList, key = { it.id }) { reminder ->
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

            if (upcomingReminders.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "No Upcoming Reminders",
                        subtitle = "Schedule future appointments, deadlines, and nudges by tapping the + button.",
                        actionLabel = "Plan a Reminder",
                        onAction = onOpenCreateReminder
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = onOpenCreateReminder,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp)
                .testTag("fab_add_upcoming"),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            shape = RoundedCornerShape(18.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Reminder", modifier = Modifier.size(26.dp))
        }
    }
}

@Composable
private fun SectionHeader(title: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}
