package com.example.model

enum class AppThemeMode(val title: String) {
    SYSTEM("System Default"),
    LIGHT("Light Mode"),
    DARK("Dark Mode")
}

enum class AccentPalette(val displayName: String, val primaryHex: Long, val secondaryHex: Long) {
    INDIGO("Indigo Violet", 0xFF6366F1, 0xFF8B5CF6),
    EMERALD("Emerald Mint", 0xFF059669, 0xFF10B981),
    OCEAN("Ocean Blue", 0xFF0284C7, 0xFF06B6D4),
    SUNSET("Sunset Coral", 0xFFE11D48, 0xFFF97316),
    AMBER("Golden Amber", 0xFFD97706, 0xFFF59E0B),
    PURPLE("Royal Purple", 0xFF7C3AED, 0xFFA855F7)
}

enum class AppFontStyle(val displayName: String, val description: String) {
    MODERN_SANS("Modern Sans", "Clean, high readability"),
    ROUNDED("Rounded Soft", "Friendly & approachable"),
    GEOMETRIC("Geometric Tech", "Sharp, structured modern look"),
    SERIF("Editorial Serif", "Refined & classic typography")
}

enum class AppTextScale(val displayName: String, val scaleFactor: Float) {
    SMALL("Small", 0.9f),
    DEFAULT("Default", 1.0f),
    LARGE("Large", 1.15f),
    EXTRA_LARGE("Extra Large", 1.3f)
}

enum class UserExperienceMode(
    val title: String,
    val emoji: String,
    val subtitle: String,
    val description: String,
    val badgeLabel: String,
    val unlockedHighlights: List<String>
) {
    BREEZE(
        title = "Breeze",
        emoji = "🌱",
        subtitle = "Keep things simple",
        description = "Lightweight and clean. Fast task creation, basic reminders, and essential themes without complexity.",
        badgeLabel = "Simple & Focused",
        unlockedHighlights = listOf(
            "Quick add and edit reminders",
            "Gentle, reliable notifications",
            "Essential categories & soft themes",
            "Zero distraction layout"
        )
    ),
    FLOW(
        title = "Flow",
        emoji = "✨",
        subtitle = "Stay organized",
        description = "Balanced and flexible. Unlocks calendar scheduling, categories, repeating rules, and priority levels.",
        badgeLabel = "Balanced & Productive",
        unlockedHighlights = listOf(
            "Interactive Calendar view",
            "Flexible categories & tags",
            "Repeating & recurring reminders",
            "Priority flags & smart routines"
        )
    ),
    ORBIT(
        title = "Orbit",
        emoji = "🚀",
        subtitle = "Take full control",
        description = "For power users. Unlocks advanced smart automations, productivity insights, custom audio & full controls.",
        badgeLabel = "Power & Insights",
        unlockedHighlights = listOf(
            "Advanced smart automations & routines",
            "Detailed weekly & monthly analytics",
            "Subtask checklists & location pins",
            "Full backup & deep notification controls"
        )
    )
}

data class AppSettings(
    val experienceMode: UserExperienceMode = UserExperienceMode.FLOW,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val accentPalette: AccentPalette = AccentPalette.INDIGO,
    val fontStyle: AppFontStyle = AppFontStyle.MODERN_SANS,
    val textScale: AppTextScale = AppTextScale.DEFAULT,
    val isVibrateEnabled: Boolean = true,
    val isSoundEnabled: Boolean = true,
    val defaultSoundType: SoundType = SoundType.SYSTEM_ALARM,
    val defaultCustomSoundUri: String? = null,
    val defaultCustomSoundName: String? = null,
    val defaultSnoozeMinutes: Int = 15,
    val defaultReminderHour: Int = 9,
    val defaultReminderMinute: Int = 0,
    val showLockScreenBanner: Boolean = true,
    val smartHabitsEnabled: Boolean = true,
    val hasCompletedOnboarding: Boolean = false,
    val userName: String = "Friend",
    val lastCloudBackupTime: Long? = null,
    val githubRepo: String = "n1s4t/memora",
    val autoCheckUpdates: Boolean = true,
    val lastUpdateCheckTime: Long? = null
)
