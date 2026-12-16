package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

enum class AppNavDestination(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    TODAY("Today", Icons.Filled.Today, Icons.Outlined.Today, "nav_today"),
    UPCOMING("Upcoming", Icons.Filled.Schedule, Icons.Outlined.Schedule, "nav_upcoming"),
    CALENDAR("Calendar", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_calendar"),
    CATEGORIES("Categories", Icons.Filled.Folder, Icons.Outlined.Folder, "nav_categories"),
    SETTINGS("Settings", Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings")
}

@Composable
fun NudgeBottomBar(
    currentDestination: AppNavDestination,
    onNavigate: (AppNavDestination) -> Unit,
    todayBadgeCount: Int = 0,
    experienceMode: com.example.model.UserExperienceMode = com.example.model.UserExperienceMode.FLOW,
    modifier: Modifier = Modifier
) {
    val visibleDestinations = remember(experienceMode) {
        when (experienceMode) {
            com.example.model.UserExperienceMode.BREEZE -> listOf(
                AppNavDestination.TODAY,
                AppNavDestination.UPCOMING,
                AppNavDestination.SETTINGS
            )
            com.example.model.UserExperienceMode.FLOW -> listOf(
                AppNavDestination.TODAY,
                AppNavDestination.UPCOMING,
                AppNavDestination.CALENDAR,
                AppNavDestination.SETTINGS
            )
            com.example.model.UserExperienceMode.ORBIT -> listOf(
                AppNavDestination.TODAY,
                AppNavDestination.UPCOMING,
                AppNavDestination.CALENDAR,
                AppNavDestination.CATEGORIES,
                AppNavDestination.SETTINGS
            )
        }
    }

    NavigationBar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp
    ) {
        visibleDestinations.forEach { destination ->
            val selected = destination == currentDestination
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(destination) },
                modifier = Modifier.testTag(destination.testTag),
                icon = {
                    val icon = if (selected) destination.selectedIcon else destination.unselectedIcon
                    if (destination == AppNavDestination.TODAY && todayBadgeCount > 0) {
                        BadgedBox(badge = { Badge { Text(todayBadgeCount.toString()) } }) {
                            Icon(icon, contentDescription = null)
                        }
                    } else {
                        Icon(icon, contentDescription = null)
                    }
                },
                label = { Text(destination.title) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}
