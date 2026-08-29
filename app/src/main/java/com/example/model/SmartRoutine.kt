package com.example.model

import java.util.Calendar

data class SmartRoutine(
    val id: String,
    val title: String,
    val emoji: String,
    val subtitle: String,
    val description: String,
    val hour: Int,
    val minute: Int,
    val repeatOption: RepeatOption,
    val categoryId: String = "habits",
    val priority: Priority = Priority.MEDIUM
) {
    val timeFormatted: String
        get() {
            val h = if (hour == 0) 12 else if (hour > 12) hour - 12 else hour
            val m = if (minute < 10) "0$minute" else "$minute"
            val ampm = if (hour < 12) "AM" else "PM"
            return "$h:$m $ampm"
        }

    val scheduleSummary: String
        get() = when (repeatOption) {
            RepeatOption.DAILY -> "Every day at $timeFormatted"
            RepeatOption.WEEKDAYS -> "Mon–Fri at $timeFormatted"
            RepeatOption.WEEKLY -> "Weekly at $timeFormatted"
            else -> "At $timeFormatted"
        }

    companion object {
        val PREBUILT_ROUTINES = listOf(
            SmartRoutine(
                id = "routine_night_wind_down",
                title = "Night Routine",
                emoji = "🌙",
                subtitle = "Wind down & plan tomorrow",
                description = "Prepares your mind for deep rest and reviews tomorrow's focus priorities.",
                hour = 21,
                minute = 0,
                repeatOption = RepeatOption.DAILY,
                categoryId = "habits"
            ),
            SmartRoutine(
                id = "routine_morning_momentum",
                title = "Morning Momentum",
                emoji = "☀️",
                subtitle = "Set today's top 3 intentions",
                description = "Start your day with clarity by locking in your highest-impact goals.",
                hour = 8,
                minute = 30,
                repeatOption = RepeatOption.DAILY,
                categoryId = "work"
            ),
            SmartRoutine(
                id = "routine_hydration_break",
                title = "Hydration & Stretch",
                emoji = "💧",
                subtitle = "Refresh your energy",
                description = "A gentle mid-afternoon reminder to drink water and take a 2-minute posture break.",
                hour = 14,
                minute = 0,
                repeatOption = RepeatOption.DAILY,
                categoryId = "health"
            ),
            SmartRoutine(
                id = "routine_weekend_reset",
                title = "Weekend Reset",
                emoji = "🌿",
                subtitle = "Clear mental clutter",
                description = "Tidy up personal notes, plan fun activities, and reset for the upcoming week.",
                hour = 10,
                minute = 0,
                repeatOption = RepeatOption.WEEKLY,
                categoryId = "personal"
            )
        )
    }
}
