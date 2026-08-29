package com.example.engine

import com.example.model.Priority
import com.example.model.RepeatOption
import java.util.Calendar
import java.util.Locale
import java.util.regex.Pattern

data class ParsedReminder(
    val title: String,
    val dueDateMillis: Long? = null,
    val dueTimeMinutes: Int? = null,
    val priority: Priority = Priority.MEDIUM,
    val categoryId: String = "personal",
    val repeatOption: RepeatOption = RepeatOption.NONE,
    val matchedDateLabel: String? = null,
    val matchedTimeLabel: String? = null
)

object NaturalLanguageParser {

    fun parse(input: String): ParsedReminder {
        var text = input.trim()
        if (text.isEmpty()) {
            return ParsedReminder(title = "")
        }

        // Clean common prefixes
        text = text.replaceFirst(Regex("^(remind me to|remember to|don't forget to|nudge me to|reminder to|please remind me to)\\s+", RegexOption.IGNORE_CASE), "")

        var priority = Priority.MEDIUM
        var categoryId = "personal"
        var repeatOption = RepeatOption.NONE
        var dueDateMillis: Long? = null
        var dueTimeMinutes: Int? = null
        var matchedDateLabel: String? = null
        var matchedTimeLabel: String? = null

        // 1. Priority extraction (!critical, !urgent, !high, !focus, !medium, !low, !gentle or phrases like ASAP, do first, whenever)
        if (text.contains("!critical", ignoreCase = true) || text.contains("!urgent", ignoreCase = true) ||
            text.contains("priority: urgent", ignoreCase = true) || text.contains("priority: critical", ignoreCase = true) ||
            Regex("\\b(asap|emergency|do first|critical)\\b", RegexOption.IGNORE_CASE).containsMatchIn(text)
        ) {
            priority = Priority.URGENT
            text = text.replace(Regex("(!critical|!urgent|priority:\\s*(urgent|critical)|\\b(asap|emergency|do first|critical)\\b)", RegexOption.IGNORE_CASE), "").trim()
        } else if (text.contains("!high", ignoreCase = true) || text.contains("!focus", ignoreCase = true) ||
            text.contains("high priority", ignoreCase = true) || text.contains("urgent", ignoreCase = true) ||
            Regex("\\b(high priority|top priority|important|must do)\\b", RegexOption.IGNORE_CASE).containsMatchIn(text)
        ) {
            priority = Priority.HIGH
            text = text.replace(Regex("(!high|!focus|high priority|top priority|important|must do|urgent)", RegexOption.IGNORE_CASE), "").trim()
        } else if (text.contains("!gentle", ignoreCase = true) || text.contains("!low", ignoreCase = true) ||
            text.contains("low priority", ignoreCase = true) || text.contains("!someday", ignoreCase = true) ||
            Regex("\\b(whenever|backlog|when free|low priority|someday)\\b", RegexOption.IGNORE_CASE).containsMatchIn(text)
        ) {
            priority = Priority.LOW
            text = text.replace(Regex("(!gentle|!low|!someday|whenever|backlog|when free|low priority|someday)", RegexOption.IGNORE_CASE), "").trim()
        } else if (text.contains("!medium", ignoreCase = true) || text.contains("!flow", ignoreCase = true)) {
            priority = Priority.MEDIUM
            text = text.replace(Regex("(!medium|!flow)", RegexOption.IGNORE_CASE), "").trim()
        }

        // 2. Category tags (#work, #health, #shopping, #bills, #fitness, #study, #ideas)
        val tagPattern = Pattern.compile("#([a-zA-Z0-9_-]+)")
        val tagMatcher = tagPattern.matcher(text)
        if (tagMatcher.find()) {
            val tag = tagMatcher.group(1)?.lowercase(Locale.getDefault()) ?: ""
            when {
                tag.contains("work") || tag.contains("office") -> categoryId = "work"
                tag.contains("health") || tag.contains("med") || tag.contains("doctor") -> categoryId = "health"
                tag.contains("shop") || tag.contains("buy") || tag.contains("grocer") -> categoryId = "shopping"
                tag.contains("bill") || tag.contains("finance") || tag.contains("pay") -> categoryId = "bills"
                tag.contains("fit") || tag.contains("gym") || tag.contains("run") -> categoryId = "fitness"
                tag.contains("study") || tag.contains("read") || tag.contains("learn") -> categoryId = "study"
                tag.contains("idea") -> categoryId = "ideas"
                else -> categoryId = tag
            }
            text = text.replace(tagMatcher.group(0) ?: "", "").trim()
        } else {
            // Infer from title keywords
            val lower = text.lowercase(Locale.getDefault())
            when {
                lower.contains("doctor") || lower.contains("dentist") || lower.contains("medicine") || lower.contains("water") || lower.contains("workout") || lower.contains("stretch") -> categoryId = "health"
                lower.contains("meeting") || lower.contains("sprint") || lower.contains("roadmap") || lower.contains("client") || lower.contains("sync") || lower.contains("boss") || lower.contains("report") -> categoryId = "work"
                lower.contains("grocery") || lower.contains("buy") || lower.contains("shopping") || lower.contains("market") || lower.contains("target") || lower.contains("amazon") -> categoryId = "shopping"
                lower.contains("bill") || lower.contains("rent") || lower.contains("pay") || lower.contains("electric") || lower.contains("subscription") || lower.contains("credit card") -> categoryId = "bills"
                lower.contains("gym") || lower.contains("run") || lower.contains("exercise") || lower.contains("jog") || lower.contains("cardio") -> categoryId = "fitness"
                lower.contains("study") || lower.contains("exam") || lower.contains("homework") || lower.contains("chapter") || lower.contains("course") -> categoryId = "study"
            }
        }

        // 3. Recurrence extraction
        if (Regex("\\b(every day|daily)\\b", RegexOption.IGNORE_CASE).containsMatchIn(text)) {
            repeatOption = RepeatOption.DAILY
            text = text.replace(Regex("\\b(every day|daily)\\b", RegexOption.IGNORE_CASE), "").trim()
        } else if (Regex("\\b(every weekday|on weekdays|weekdays)\\b", RegexOption.IGNORE_CASE).containsMatchIn(text)) {
            repeatOption = RepeatOption.WEEKDAYS
            text = text.replace(Regex("\\b(every weekday|on weekdays|weekdays)\\b", RegexOption.IGNORE_CASE), "").trim()
        } else if (Regex("\\b(every week|weekly)\\b", RegexOption.IGNORE_CASE).containsMatchIn(text)) {
            repeatOption = RepeatOption.WEEKLY
            text = text.replace(Regex("\\b(every week|weekly)\\b", RegexOption.IGNORE_CASE), "").trim()
        } else if (Regex("\\b(every month|monthly)\\b", RegexOption.IGNORE_CASE).containsMatchIn(text)) {
            repeatOption = RepeatOption.MONTHLY
            text = text.replace(Regex("\\b(every month|monthly)\\b", RegexOption.IGNORE_CASE), "").trim()
        }

        val cal = Calendar.getInstance()
        val todayBase = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // 4. Relative time "in X hours", "in X mins"
        val inTimePattern = Pattern.compile("\\bin\\s+(\\d+)\\s*(hours?|hrs?|mins?|minutes?)\\b", Pattern.CASE_INSENSITIVE)
        val inTimeMatcher = inTimePattern.matcher(text)
        if (inTimeMatcher.find()) {
            val amount = inTimeMatcher.group(1)?.toIntOrNull() ?: 1
            val unit = inTimeMatcher.group(2)?.lowercase(Locale.getDefault()) ?: "hours"
            val targetCal = Calendar.getInstance()
            if (unit.startsWith("min")) {
                targetCal.add(Calendar.MINUTE, amount)
            } else {
                targetCal.add(Calendar.HOUR_OF_DAY, amount)
            }
            val targetDay = targetCal.clone() as Calendar
            targetDay.set(Calendar.HOUR_OF_DAY, 0)
            targetDay.set(Calendar.MINUTE, 0)
            targetDay.set(Calendar.SECOND, 0)
            targetDay.set(Calendar.MILLISECOND, 0)
            dueDateMillis = targetDay.timeInMillis
            dueTimeMinutes = targetCal.get(Calendar.HOUR_OF_DAY) * 60 + targetCal.get(Calendar.MINUTE)
            matchedTimeLabel = "In $amount $unit"
            text = text.replace(inTimeMatcher.group(0) ?: "", "").trim()
        }

        // 5. Date expressions: "today", "tonight", "tomorrow", "day after tomorrow", "next monday", etc.
        if (dueDateMillis == null) {
            if (Regex("\\b(day after tomorrow)\\b", RegexOption.IGNORE_CASE).containsMatchIn(text)) {
                val d = (todayBase.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 2) }
                dueDateMillis = d.timeInMillis
                matchedDateLabel = "Day after tomorrow"
                text = text.replace(Regex("\\b(day after tomorrow)\\b", RegexOption.IGNORE_CASE), "").trim()
            } else if (Regex("\\b(tomorrow)\\b", RegexOption.IGNORE_CASE).containsMatchIn(text)) {
                val d = (todayBase.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
                dueDateMillis = d.timeInMillis
                matchedDateLabel = "Tomorrow"
                text = text.replace(Regex("\\b(tomorrow)\\b", RegexOption.IGNORE_CASE), "").trim()
            } else if (Regex("\\b(tonight)\\b", RegexOption.IGNORE_CASE).containsMatchIn(text)) {
                dueDateMillis = todayBase.timeInMillis
                if (dueTimeMinutes == null) dueTimeMinutes = 20 * 60 // 8:00 PM
                matchedDateLabel = "Tonight"
                matchedTimeLabel = "8:00 PM"
                text = text.replace(Regex("\\b(tonight)\\b", RegexOption.IGNORE_CASE), "").trim()
            } else if (Regex("\\b(today)\\b", RegexOption.IGNORE_CASE).containsMatchIn(text)) {
                dueDateMillis = todayBase.timeInMillis
                matchedDateLabel = "Today"
                text = text.replace(Regex("\\b(today)\\b", RegexOption.IGNORE_CASE), "").trim()
            } else {
                // Day of week e.g. "on friday", "next monday", "this saturday"
                val dayOfWeekPattern = Pattern.compile("\\b(this|next|on)?\\s*(monday|tuesday|wednesday|thursday|friday|saturday|sunday)\\b", Pattern.CASE_INSENSITIVE)
                val dayMatcher = dayOfWeekPattern.matcher(text)
                if (dayMatcher.find()) {
                    val dayName = dayMatcher.group(2)?.lowercase(Locale.getDefault()) ?: ""
                    val targetDayOfWeek = when (dayName) {
                        "monday" -> Calendar.MONDAY
                        "tuesday" -> Calendar.TUESDAY
                        "wednesday" -> Calendar.WEDNESDAY
                        "thursday" -> Calendar.THURSDAY
                        "friday" -> Calendar.FRIDAY
                        "saturday" -> Calendar.SATURDAY
                        "sunday" -> Calendar.SUNDAY
                        else -> Calendar.MONDAY
                    }
                    val targetCal = todayBase.clone() as Calendar
                    var diff = targetDayOfWeek - targetCal.get(Calendar.DAY_OF_WEEK)
                    if (diff <= 0) diff += 7
                    if (dayMatcher.group(1)?.equals("next", ignoreCase = true) == true && diff < 7) {
                        diff += 7
                    }
                    targetCal.add(Calendar.DAY_OF_YEAR, diff)
                    dueDateMillis = targetCal.timeInMillis
                    matchedDateLabel = dayName.replaceFirstChar { it.uppercase() }
                    text = text.replace(dayMatcher.group(0) ?: "", "").trim()
                }
            }
        }

        // 6. Time expressions: "at 6pm", "at 6:30 pm", "at 18:00", "at noon", "at midnight", "6pm", "9:00 AM"
        if (dueTimeMinutes == null) {
            val timePattern = Pattern.compile("\\b(?:at\\s+)?(\\d{1,2})(?::(\\d{2}))?\\s*(am|pm|a\\.m\\.|p\\.m\\.)\\b", Pattern.CASE_INSENSITIVE)
            val timeMatcher = timePattern.matcher(text)
            if (timeMatcher.find()) {
                var hour = timeMatcher.group(1)?.toIntOrNull() ?: 9
                val min = timeMatcher.group(2)?.toIntOrNull() ?: 0
                val ampm = timeMatcher.group(3)?.lowercase(Locale.getDefault()) ?: "pm"
                if (ampm.contains("p") && hour < 12) hour += 12
                if (ampm.contains("a") && hour == 12) hour = 0
                dueTimeMinutes = hour * 60 + min
                matchedTimeLabel = String.format(Locale.getDefault(), "%02d:%02d", hour, min)
                text = text.replace(timeMatcher.group(0) ?: "", "").trim()
            } else if (Regex("\\b(at noon|noon)\\b", RegexOption.IGNORE_CASE).containsMatchIn(text)) {
                dueTimeMinutes = 12 * 60
                matchedTimeLabel = "12:00 PM"
                text = text.replace(Regex("\\b(at noon|noon)\\b", RegexOption.IGNORE_CASE), "").trim()
            } else if (Regex("\\b(at midnight|midnight)\\b", RegexOption.IGNORE_CASE).containsMatchIn(text)) {
                dueTimeMinutes = 0
                matchedTimeLabel = "12:00 AM"
                text = text.replace(Regex("\\b(at midnight|midnight)\\b", RegexOption.IGNORE_CASE), "").trim()
            } else if (Regex("\\b(in the morning|morning)\\b", RegexOption.IGNORE_CASE).containsMatchIn(text)) {
                dueTimeMinutes = 9 * 60
                matchedTimeLabel = "9:00 AM"
                text = text.replace(Regex("\\b(in the morning|morning)\\b", RegexOption.IGNORE_CASE), "").trim()
            } else if (Regex("\\b(in the afternoon|afternoon)\\b", RegexOption.IGNORE_CASE).containsMatchIn(text)) {
                dueTimeMinutes = 14 * 60
                matchedTimeLabel = "2:00 PM"
                text = text.replace(Regex("\\b(in the afternoon|afternoon)\\b", RegexOption.IGNORE_CASE), "").trim()
            } else if (Regex("\\b(in the evening|evening)\\b", RegexOption.IGNORE_CASE).containsMatchIn(text)) {
                dueTimeMinutes = 18 * 60 + 30
                matchedTimeLabel = "6:30 PM"
                text = text.replace(Regex("\\b(in the evening|evening)\\b", RegexOption.IGNORE_CASE), "").trim()
            }
        }

        // Clean up remaining dangling prepositions like "at", "on", "at ", "on "
        var cleanedTitle = text
            .replace(Regex("\\s+at$", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\s+on$", RegexOption.IGNORE_CASE), "")
            .replace(Regex("^at\\s+", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\s{2,}", RegexOption.IGNORE_CASE), " ")
            .trim()

        if (cleanedTitle.isEmpty()) {
            cleanedTitle = input.trim()
        }

        // Capitalize first letter of title
        cleanedTitle = cleanedTitle.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }

        // If time was parsed but no date specified, default date to today
        if (dueTimeMinutes != null && dueDateMillis == null) {
            dueDateMillis = todayBase.timeInMillis
            if (matchedDateLabel == null) matchedDateLabel = "Today"
        }

        return ParsedReminder(
            title = cleanedTitle,
            dueDateMillis = dueDateMillis,
            dueTimeMinutes = dueTimeMinutes,
            priority = priority,
            categoryId = categoryId,
            repeatOption = repeatOption,
            matchedDateLabel = matchedDateLabel,
            matchedTimeLabel = matchedTimeLabel
        )
    }
}
