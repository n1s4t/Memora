package com.example.engine

import com.example.model.Priority
import com.example.model.RepeatOption
import java.util.Calendar

data class SmartSuggestion(
    val title: String,
    val description: String,
    val categoryId: String,
    val priority: Priority,
    val suggestedHour: Int,
    val suggestedMinute: Int,
    val repeatOption: RepeatOption,
    val iconEmoji: String
)

object SmartSuggestions {

    val HABIT_SUGGESTIONS = listOf(
        SmartSuggestion(
            title = "Morning Deep Work Focus",
            description = "High concentration 90-minute block for your most important task",
            categoryId = "work",
            priority = Priority.HIGH,
            suggestedHour = 9,
            suggestedMinute = 0,
            repeatOption = RepeatOption.WEEKDAYS,
            iconEmoji = "🎯"
        ),
        SmartSuggestion(
            title = "Hydration & Posture Reset",
            description = "Drink a full glass of water and stretch back and shoulders",
            categoryId = "health",
            priority = Priority.LOW,
            suggestedHour = 14,
            suggestedMinute = 0,
            repeatOption = RepeatOption.DAILY,
            iconEmoji = "💧"
        ),
        SmartSuggestion(
            title = "Evening 30-Min Workout",
            description = "Cardio, weight training or evening brisk walk",
            categoryId = "fitness",
            priority = Priority.MEDIUM,
            suggestedHour = 18,
            suggestedMinute = 30,
            repeatOption = RepeatOption.DAILY,
            iconEmoji = "🏃"
        ),
        SmartSuggestion(
            title = "Weekly Expense & Budget Review",
            description = "Check account balances and log subscription expenses",
            categoryId = "bills",
            priority = Priority.MEDIUM,
            suggestedHour = 19,
            suggestedMinute = 0,
            repeatOption = RepeatOption.WEEKLY,
            iconEmoji = "📊"
        ),
        SmartSuggestion(
            title = "Evening Digital Wind-Down",
            description = "Put away screens, dim lights and read 15 pages before sleep",
            categoryId = "personal",
            priority = Priority.LOW,
            suggestedHour = 21,
            suggestedMinute = 30,
            repeatOption = RepeatOption.DAILY,
            iconEmoji = "🌙"
        )
    )

    fun getDynamicSuggestions(): List<SmartSuggestion> {
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            currentHour < 12 -> HABIT_SUGGESTIONS.filter { it.suggestedHour < 13 }
            currentHour < 17 -> HABIT_SUGGESTIONS.filter { it.suggestedHour in 12..18 }
            else -> HABIT_SUGGESTIONS.filter { it.suggestedHour >= 18 }
        }.ifEmpty { HABIT_SUGGESTIONS }
    }
}
