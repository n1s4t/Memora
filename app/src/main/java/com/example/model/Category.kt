package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class Category(
    val id: String,
    val name: String,
    val colorHex: Long,
    val iconKey: String = "folder"
) {
    val composeColor: Color
        get() = Color(colorHex)

    fun getIcon(): ImageVector {
        return when (iconKey) {
            "work" -> Icons.Default.Work
            "personal" -> Icons.Default.Person
            "health" -> Icons.Default.Favorite
            "shopping" -> Icons.Default.ShoppingCart
            "bills" -> Icons.Default.AccountBalance
            "fitness" -> Icons.Default.FitnessCenter
            "study" -> Icons.Default.School
            "ideas" -> Icons.Default.Lightbulb
            "home" -> Icons.Default.Home
            "star" -> Icons.Default.Star
            "event" -> Icons.Default.Event
            "bookmark" -> Icons.Default.Bookmark
            "flag" -> Icons.Default.Flag
            "travel" -> Icons.Default.Flight
            "folder" -> Icons.Default.Folder
            else -> Icons.Default.CheckCircle
        }
    }

    fun getEmoji(): String {
        return when (iconKey) {
            "study" -> "📚"
            "work" -> "💼"
            "health" -> "🌱"
            "personal" -> "🏠"
            "shopping" -> "🛒"
            "bills" -> "💳"
            "fitness" -> "🏋️"
            "ideas" -> "💡"
            "home" -> "🏡"
            "star" -> "⭐"
            "event" -> "📅"
            "travel" -> "✈️"
            "bookmark" -> "🔖"
            "flag" -> "🚩"
            "folder" -> "📁"
            else -> when (id) {
                "study" -> "📚"
                "work" -> "💼"
                "health" -> "🌱"
                "personal" -> "🏠"
                "shopping" -> "🛒"
                "bills" -> "💳"
                "fitness" -> "🏋️"
                "ideas" -> "💡"
                else -> "🏷️"
            }
        }
    }

    companion object {
        data class IconOption(val key: String, val emoji: String, val label: String)

        val PRESET_ICON_OPTIONS = listOf(
            IconOption("study", "📚", "Study"),
            IconOption("work", "💼", "Work"),
            IconOption("health", "🌱", "Health"),
            IconOption("personal", "🏠", "Personal"),
            IconOption("shopping", "🛒", "Shopping"),
            IconOption("fitness", "🏋️", "Fitness"),
            IconOption("bills", "💳", "Bills"),
            IconOption("ideas", "💡", "Ideas"),
            IconOption("star", "⭐", "Priority"),
            IconOption("event", "📅", "Event"),
            IconOption("travel", "✈️", "Travel"),
            IconOption("bookmark", "🔖", "Bookmark"),
            IconOption("flag", "🚩", "Goal"),
            IconOption("folder", "📁", "General")
        )

        val PRESET_PALETTE_COLORS = listOf(
            0xFF6366F1, // Indigo
            0xFF3B82F6, // Sky Blue
            0xFF06B6D4, // Cyan
            0xFF14B8A6, // Teal
            0xFF10B981, // Emerald
            0xFF84CC16, // Lime
            0xFFEAB308, // Sunshine Yellow
            0xFFF59E0B, // Amber Gold
            0xFFF97316, // Tangerine
            0xFFEF4444, // Crimson Red
            0xFFEC4899, // Rose Pink
            0xFF8B5CF6, // Violet
            0xFFA855F7, // Royal Purple
            0xFF64748B, // Slate Grey
            0xFF78716C, // Warm Earth
            0xFF0D9488  // Ocean Deep
        )

        val PRESET_ICONS = PRESET_ICON_OPTIONS.map { it.key }

        val DEFAULT_CATEGORIES = listOf(
            Category("study", "Study", 0xFF8B5CF6, "study"),
            Category("work", "Work", 0xFF3B82F6, "work"),
            Category("health", "Health", 0xFF10B981, "health"),
            Category("personal", "Personal", 0xFF6366F1, "personal"),
            Category("shopping", "Shopping", 0xFFF59E0B, "shopping"),
            Category("fitness", "Fitness", 0xFF06B6D4, "fitness"),
            Category("bills", "Bills & Finance", 0xFFEC4899, "bills"),
            Category("ideas", "Ideas & Projects", 0xFFF97316, "ideas")
        )
    }
}

