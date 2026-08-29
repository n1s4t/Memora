package com.example.data

import com.example.model.LocationTrigger
import com.example.model.Priority
import com.example.model.Reminder
import com.example.model.ReminderLocation
import com.example.model.RepeatOption
import com.example.model.SubTask
import java.util.Calendar

object SampleData {
    fun generateInitialReminders(): List<Reminder> {
        val calendar = Calendar.getInstance()
        val today = calendar.clone() as Calendar
        today.set(Calendar.HOUR_OF_DAY, 0)
        today.set(Calendar.MINUTE, 0)
        today.set(Calendar.SECOND, 0)
        today.set(Calendar.MILLISECOND, 0)
        val todayMillis = today.timeInMillis

        val tomorrow = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
        val tomorrowMillis = tomorrow.timeInMillis

        val inThreeDays = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 3) }
        val inThreeDaysMillis = inThreeDays.timeInMillis

        val inOneWeek = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 7) }
        val inOneWeekMillis = inOneWeek.timeInMillis

        val yesterday = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
        val yesterdayMillis = yesterday.timeInMillis

        val twoDaysAgo = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -2) }
        val twoDaysAgoMillis = twoDaysAgo.timeInMillis

        val threeDaysAgo = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -3) }
        val threeDaysAgoMillis = threeDaysAgo.timeInMillis

        val fourDaysAgo = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -4) }
        val fourDaysAgoMillis = fourDaysAgo.timeInMillis

        val fiveDaysAgo = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -5) }
        val fiveDaysAgoMillis = fiveDaysAgo.timeInMillis

        val sixDaysAgo = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -6) }
        val sixDaysAgoMillis = sixDaysAgo.timeInMillis

        return listOf(
            // Active Tasks
            Reminder(
                title = "Team Standup & Sprint Sync",
                notes = "Review the Q3 product roadmap and sprint deliverables with design & engineering team.",
                dueDateMillis = todayMillis,
                dueTimeMinutes = 9 * 60 + 30, // 9:30 AM
                priority = Priority.HIGH,
                categoryId = "work",
                repeatOption = RepeatOption.WEEKDAYS,
                isPinned = true,
                subtasks = listOf(
                    SubTask(title = "Share metric updates", isCompleted = true),
                    SubTask(title = "Walkthrough UI prototypes", isCompleted = false),
                    SubTask(title = "Assign bug triage backlog", isCompleted = false)
                )
            ),
            Reminder(
                title = "Grocery Restock for Dinner",
                notes = "Grab ingredients for Mediterranean pasta salad.",
                dueDateMillis = todayMillis,
                dueTimeMinutes = 17 * 60 + 15, // 5:15 PM
                priority = Priority.MEDIUM,
                categoryId = "shopping",
                location = ReminderLocation(
                    name = "Whole Foods Market",
                    address = "240 Main Street",
                    latitude = 37.7749,
                    longitude = -122.4194,
                    radiusMeters = 200f,
                    trigger = LocationTrigger.ARRIVING
                ),
                subtasks = listOf(
                    SubTask(title = "Extra virgin olive oil", isCompleted = false),
                    SubTask(title = "Cherry tomatoes & fresh basil", isCompleted = false),
                    SubTask(title = "Feta cheese & pine nuts", isCompleted = false),
                    SubTask(title = "Gluten-free penne", isCompleted = false)
                )
            ),
            Reminder(
                title = "Pay Monthly Electric & Fiber Bill",
                notes = "Log into utility portal and confirm auto-pay transaction status.",
                dueDateMillis = tomorrowMillis,
                dueTimeMinutes = 14 * 60, // 2:00 PM
                priority = Priority.URGENT,
                categoryId = "bills",
                repeatOption = RepeatOption.MONTHLY
            ),
            Reminder(
                title = "Evening 5K Trail Run & Stretching",
                notes = "Target pace under 5:30/km. Do 10 minutes foam rolling after.",
                dueDateMillis = todayMillis,
                dueTimeMinutes = 18 * 60 + 30, // 6:30 PM
                priority = Priority.MEDIUM,
                categoryId = "fitness",
                repeatOption = RepeatOption.DAILY
            ),
            Reminder(
                title = "Call Mom for Weekend Catchup",
                notes = "Check in about birthday plans and Sunday family dinner.",
                dueDateMillis = tomorrowMillis,
                dueTimeMinutes = 19 * 60, // 7:00 PM
                priority = Priority.HIGH,
                categoryId = "personal"
            ),
            Reminder(
                title = "Study System Design: Distributed Caches",
                notes = "Read Chapter 4 of Designing Data-Intensive Applications on Cache consistency.",
                dueDateMillis = inThreeDaysMillis,
                dueTimeMinutes = 10 * 60, // 10:00 AM
                priority = Priority.MEDIUM,
                categoryId = "study",
                subtasks = listOf(
                    SubTask(title = "Take notes on Redis vs Memcached", isCompleted = false),
                    SubTask(title = "Draw cache-aside vs write-through diagrams", isCompleted = false)
                )
            ),
            Reminder(
                title = "Dentist Cleaning & Checkup",
                notes = "Bring insurance card. Appointment with Dr. Hayes.",
                dueDateMillis = inOneWeekMillis,
                dueTimeMinutes = 15 * 60 + 30, // 3:30 PM
                priority = Priority.HIGH,
                categoryId = "health"
            ),

            // Completed Tasks Database (Historical entries across the past 7 days)
            // Today (2 completed)
            Reminder(
                title = "Drink 500ml Electrolyte Water",
                notes = "Stay hydrated during morning focus sprint.",
                dueDateMillis = todayMillis,
                dueTimeMinutes = 8 * 60 + 30,
                priority = Priority.LOW,
                categoryId = "health",
                repeatOption = RepeatOption.DAILY,
                isCompleted = true,
                completedAtMillis = todayMillis + 8 * 3600000L + 45 * 60000L
            ),
            Reminder(
                title = "Morning Guided Meditation (15 mins)",
                notes = "Focused breathwork & mindfulness before starting workday.",
                dueDateMillis = todayMillis,
                dueTimeMinutes = 7 * 60 + 30,
                priority = Priority.LOW,
                categoryId = "health",
                isCompleted = true,
                completedAtMillis = todayMillis + 7 * 3600000L + 50 * 60000L
            ),

            // Yesterday (3 completed)
            Reminder(
                title = "Submit Q3 Expense Report",
                notes = "Itemize receipt scans and attach project billing codes.",
                dueDateMillis = yesterdayMillis,
                dueTimeMinutes = 16 * 60,
                priority = Priority.HIGH,
                categoryId = "work",
                isCompleted = true,
                completedAtMillis = yesterdayMillis + 16 * 3600000L + 15 * 60000L,
                subtasks = listOf(
                    SubTask(title = "Scan parking receipts", isCompleted = true),
                    SubTask(title = "Attach client lunch invoice", isCompleted = true)
                )
            ),
            Reminder(
                title = "Water Balcony Garden Plants",
                notes = "Give herbs and tomato planters a deep soak.",
                dueDateMillis = yesterdayMillis,
                dueTimeMinutes = 18 * 60 + 30,
                priority = Priority.LOW,
                categoryId = "personal",
                isCompleted = true,
                completedAtMillis = yesterdayMillis + 18 * 3600000L + 40 * 60000L
            ),
            Reminder(
                title = "Review Architecture RFC Document",
                notes = "Provide feedback on event-driven sync pipeline proposal.",
                dueDateMillis = yesterdayMillis,
                dueTimeMinutes = 14 * 60,
                priority = Priority.MEDIUM,
                categoryId = "work",
                isCompleted = true,
                completedAtMillis = yesterdayMillis + 14 * 3600000L + 25 * 60000L
            ),

            // 2 Days Ago (2 completed)
            Reminder(
                title = "Order Replacement HEPA Air Filters",
                notes = "2x living room purifier filters from online store.",
                dueDateMillis = twoDaysAgoMillis,
                dueTimeMinutes = 12 * 60,
                priority = Priority.MEDIUM,
                categoryId = "shopping",
                isCompleted = true,
                completedAtMillis = twoDaysAgoMillis + 12 * 3600000L + 10 * 60000L
            ),
            Reminder(
                title = "Evening 45min Power Yoga",
                notes = "Focus on mobility and hip flexor release.",
                dueDateMillis = twoDaysAgoMillis,
                dueTimeMinutes = 19 * 60,
                priority = Priority.LOW,
                categoryId = "fitness",
                isCompleted = true,
                completedAtMillis = twoDaysAgoMillis + 19 * 3600000L + 45 * 60000L
            ),

            // 3 Days Ago (4 completed)
            Reminder(
                title = "Weekly Core & Strength Training",
                notes = "Squats, dumbbell rows, overhead presses, and 3x 1min planks.",
                dueDateMillis = threeDaysAgoMillis,
                dueTimeMinutes = 7 * 60,
                priority = Priority.MEDIUM,
                categoryId = "fitness",
                isCompleted = true,
                completedAtMillis = threeDaysAgoMillis + 7 * 3600000L + 55 * 60000L
            ),
            Reminder(
                title = "Merge Mobile Navigation Hotfix PR #412",
                notes = "Verified unit tests passing in CI pipeline.",
                dueDateMillis = threeDaysAgoMillis,
                dueTimeMinutes = 11 * 60,
                priority = Priority.HIGH,
                categoryId = "work",
                isCompleted = true,
                completedAtMillis = threeDaysAgoMillis + 11 * 3600000L + 20 * 60000L
            ),
            Reminder(
                title = "Refill Prescription Vitamins",
                notes = "Pick up Omega-3 and Vitamin D3 capsules at pharmacy.",
                dueDateMillis = threeDaysAgoMillis,
                dueTimeMinutes = 15 * 60,
                priority = Priority.MEDIUM,
                categoryId = "health",
                isCompleted = true,
                completedAtMillis = threeDaysAgoMillis + 15 * 3600000L + 10 * 60000L
            ),
            Reminder(
                title = "Organize Weekly Meal Prep Plan",
                notes = "Plan dinners for Monday through Thursday.",
                dueDateMillis = threeDaysAgoMillis,
                dueTimeMinutes = 20 * 60,
                priority = Priority.LOW,
                categoryId = "personal",
                isCompleted = true,
                completedAtMillis = threeDaysAgoMillis + 20 * 3600000L + 30 * 60000L
            ),

            // 4 Days Ago (2 completed)
            Reminder(
                title = "Renew Vehicle Registration & Insurance",
                notes = "Completed online DMV renewal and downloaded digital proof.",
                dueDateMillis = fourDaysAgoMillis,
                dueTimeMinutes = 10 * 60,
                priority = Priority.URGENT,
                categoryId = "bills",
                isCompleted = true,
                completedAtMillis = fourDaysAgoMillis + 10 * 3600000L + 35 * 60000L
            ),
            Reminder(
                title = "Read Kotlin Coroutines Flow Deep Dive",
                notes = "Studied StateFlow vs SharedFlow replay buffers.",
                dueDateMillis = fourDaysAgoMillis,
                dueTimeMinutes = 21 * 60,
                priority = Priority.LOW,
                categoryId = "study",
                isCompleted = true,
                completedAtMillis = fourDaysAgoMillis + 21 * 3600000L + 40 * 60000L
            ),

            // 5 Days Ago (3 completed)
            Reminder(
                title = "Schedule Annual Optometrist Eye Exam",
                notes = "Booked Friday afternoon slot with Dr. Mitchell.",
                dueDateMillis = fiveDaysAgoMillis,
                dueTimeMinutes = 13 * 60,
                priority = Priority.MEDIUM,
                categoryId = "health",
                isCompleted = true,
                completedAtMillis = fiveDaysAgoMillis + 13 * 3600000L + 15 * 60000L
            ),
            Reminder(
                title = "Backup Development Workspace & Keys",
                notes = "Exported encrypted vault backup to local external drive.",
                dueDateMillis = fiveDaysAgoMillis,
                dueTimeMinutes = 17 * 60,
                priority = Priority.HIGH,
                categoryId = "work",
                isCompleted = true,
                completedAtMillis = fiveDaysAgoMillis + 17 * 3600000L + 50 * 60000L
            ),
            Reminder(
                title = "Deep Clean Espresso Machine",
                notes = "Ran descaling cycle and wiped group head gasket.",
                dueDateMillis = fiveDaysAgoMillis,
                dueTimeMinutes = 19 * 60,
                priority = Priority.LOW,
                categoryId = "personal",
                isCompleted = true,
                completedAtMillis = fiveDaysAgoMillis + 19 * 3600000L + 20 * 60000L
            ),

            // 6 Days Ago (1 completed)
            Reminder(
                title = "Brainstorm Feature Ideas for Q4 Roadmap",
                notes = "Drafted Notion memo on offline voice reminders and widget shortcuts.",
                dueDateMillis = sixDaysAgoMillis,
                dueTimeMinutes = 15 * 60,
                priority = Priority.MEDIUM,
                categoryId = "ideas",
                isCompleted = true,
                completedAtMillis = sixDaysAgoMillis + 15 * 3600000L + 45 * 60000L
            )
        )
    }
}
