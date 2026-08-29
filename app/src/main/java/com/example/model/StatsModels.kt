package com.example.model

data class DailyCompletionStat(
    val dayLabel: String,
    val dateFormatted: String,
    val dayStartMillis: Long,
    val dayEndMillis: Long,
    val count: Int,
    val isToday: Boolean,
    val completedReminders: List<Reminder> = emptyList()
)

data class WeeklyStatsSummary(
    val dailyStats: List<DailyCompletionStat> = emptyList(),
    val totalThisWeek: Int = 0,
    val dailyAverage: Float = 0f,
    val bestDayLabel: String = "None",
    val bestDayCount: Int = 0,
    val topCategoryName: String = "None"
)

enum class CompletedDateRangeFilter(val label: String) {
    ALL("All Time"),
    LAST_7_DAYS("Last 7 Days"),
    LAST_30_DAYS("Last 30 Days")
}
