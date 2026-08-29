package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Reminder
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ReminderItemCard
import com.example.ui.components.SwipeableReminderItem
import com.example.viewmodel.ReminderViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun CalendarScreen(
    viewModel: ReminderViewModel,
    onOpenCreateReminder: (Long?) -> Unit,
    onEditReminder: (Reminder) -> Unit,
    modifier: Modifier = Modifier
) {
    val allReminders by viewModel.allReminders.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val selectedDateMillis by viewModel.selectedCalendarDateMillis.collectAsState()

    var currentMonthCalendar by remember {
        mutableStateOf(Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        })
    }

    val monthYearFormat = remember { SimpleDateFormat("MMMM yyyy", Locale.getDefault()) }
    val selectedDateFormat = remember { SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault()) }

    // Reminders on the selected day
    val selectedDayReminders = remember(allReminders, selectedDateMillis) {
        val nextDay = selectedDateMillis + 86400000L
        allReminders.filter { r ->
            r.dueDateMillis != null && r.dueDateMillis in selectedDateMillis until nextDay
        }
    }

    // Map of days in month to reminder counts
    val remindersPerDay = remember(allReminders, currentMonthCalendar) {
        val map = mutableMapOf<Int, Int>()
        val cal = currentMonthCalendar.clone() as Calendar
        val month = cal.get(Calendar.MONTH)
        val year = cal.get(Calendar.YEAR)

        allReminders.forEach { r ->
            if (r.dueDateMillis != null) {
                val rCal = Calendar.getInstance().apply { timeInMillis = r.dueDateMillis }
                if (rCal.get(Calendar.MONTH) == month && rCal.get(Calendar.YEAR) == year) {
                    val day = rCal.get(Calendar.DAY_OF_MONTH)
                    map[day] = (map[day] ?: 0) + 1
                }
            }
        }
        map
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
                    Text(
                        text = "SCHEDULE & TIMELINE",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Calendar View",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Calendar Month Controller Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Month Header Navigation
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = monthYearFormat.format(currentMonthCalendar.time),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            val prev = (currentMonthCalendar.clone() as Calendar).apply {
                                                add(Calendar.MONTH, -1)
                                            }
                                            currentMonthCalendar = prev
                                        }
                                    ) {
                                        Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Month")
                                    }

                                    IconButton(
                                        onClick = {
                                            val todayCal = Calendar.getInstance().apply {
                                                set(Calendar.HOUR_OF_DAY, 0)
                                                set(Calendar.MINUTE, 0)
                                                set(Calendar.SECOND, 0)
                                                set(Calendar.MILLISECOND, 0)
                                            }
                                            viewModel.setSelectedCalendarDate(todayCal.timeInMillis)
                                            val mCal = (todayCal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, 1) }
                                            currentMonthCalendar = mCal
                                        }
                                    ) {
                                        Icon(Icons.Default.Today, contentDescription = "Today", tint = MaterialTheme.colorScheme.primary)
                                    }

                                    IconButton(
                                        onClick = {
                                            val next = (currentMonthCalendar.clone() as Calendar).apply {
                                                add(Calendar.MONTH, 1)
                                            }
                                            currentMonthCalendar = next
                                        }
                                    ) {
                                        Icon(Icons.Default.ChevronRight, contentDescription = "Next Month")
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Day of Week Headers (Sun, Mon, Tue, Wed, Thu, Fri, Sat)
                            val dayNames = listOf("S", "M", "T", "W", "T", "F", "S")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                dayNames.forEach { day ->
                                    Text(
                                        text = day,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.width(36.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Month Grid Days
                            val cal = currentMonthCalendar.clone() as Calendar
                            cal.set(Calendar.DAY_OF_MONTH, 1)
                            val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1 // 0 for Sunday
                            val maxDaysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

                            val totalSlots = ((firstDayOfWeek + maxDaysInMonth + 6) / 7) * 7

                            for (row in 0 until totalSlots / 7) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    for (col in 0 until 7) {
                                        val slotIndex = row * 7 + col
                                        val dayNumber = slotIndex - firstDayOfWeek + 1

                                        if (dayNumber in 1..maxDaysInMonth) {
                                            val dayCal = (currentMonthCalendar.clone() as Calendar).apply {
                                                set(Calendar.DAY_OF_MONTH, dayNumber)
                                                set(Calendar.HOUR_OF_DAY, 0)
                                                set(Calendar.MINUTE, 0)
                                                set(Calendar.SECOND, 0)
                                                set(Calendar.MILLISECOND, 0)
                                            }
                                            val dayMillis = dayCal.timeInMillis
                                            val isSelected = isSameDay(dayMillis, selectedDateMillis)
                                            val count = remindersPerDay[dayNumber] ?: 0
                                            val isToday = isSameDay(dayMillis, System.currentTimeMillis())

                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isSelected) MaterialTheme.colorScheme.primary
                                                        else if (isToday) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                                        else Color.Transparent
                                                    )
                                                    .clickable {
                                                        viewModel.setSelectedCalendarDate(dayMillis)
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text(
                                                        text = "$dayNumber",
                                                        fontSize = 13.sp,
                                                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                                        color = if (isSelected) Color.White else if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                    )
                                                    if (count > 0 && !isSelected) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(4.dp)
                                                                .clip(CircleShape)
                                                                .background(MaterialTheme.colorScheme.primary)
                                                        )
                                                    }
                                                }
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.size(38.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Selected Date Header with Quick Action
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedDateFormat.format(Date(selectedDateMillis)),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${selectedDayReminders.size} reminders scheduled",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        androidx.compose.material3.FilledTonalButton(
                            onClick = { onOpenCreateReminder(selectedDateMillis) },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("btn_add_for_date")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Task for Date", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Task", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Reminders on selected date
            if (selectedDayReminders.isNotEmpty()) {
                items(selectedDayReminders, key = { it.id }) { reminder ->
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
            } else {
                item {
                    EmptyStateView(
                        title = "No Tasks on this Day",
                        subtitle = "Tap + to schedule an appointment, deadline or nudge for this date.",
                        actionLabel = "Add for this Date",
                        onAction = { onOpenCreateReminder(selectedDateMillis) }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = { onOpenCreateReminder(selectedDateMillis) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp)
                .testTag("fab_add_calendar"),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            shape = RoundedCornerShape(18.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Reminder", modifier = Modifier.size(26.dp))
        }
    }
}

private fun isSameDay(time1: Long, time2: Long): Boolean {
    val cal1 = Calendar.getInstance().apply { timeInMillis = time1 }
    val cal2 = Calendar.getInstance().apply { timeInMillis = time2 }
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
            cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
}
