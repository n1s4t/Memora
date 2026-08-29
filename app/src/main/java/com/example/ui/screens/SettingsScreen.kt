package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SoundType
import com.example.ui.components.PersonalSoundPicker
import com.example.data.ParsedBackupData
import com.example.model.AccentPalette
import com.example.model.AppFontStyle
import com.example.model.AppSettings
import com.example.model.AppThemeMode
import com.example.model.Category
import com.example.model.UpdateCheckState
import com.example.model.UserExperienceMode
import com.example.BuildConfig
import com.example.ui.components.CompletedTasksDatabaseView
import com.example.ui.components.WeeklyCompletionBarChart
import com.example.ui.theme.PriorityHigh
import com.example.ui.theme.PriorityLow
import com.example.ui.theme.PriorityMedium
import com.example.ui.theme.PriorityUrgent
import com.example.viewmodel.ReminderViewModel
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader

enum class OrbitSettingsTab(val label: String, val icon: ImageVector) {
    PREFERENCES("Controls", Icons.Default.Tune),
    WEEKLY_STATS("Weekly Analytics", Icons.Default.BarChart),
    COMPLETED_DB("Task Database", Icons.Default.History)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: ReminderViewModel,
    onShowOnboarding: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val settings by viewModel.settings.collectAsState()
    val weeklySummary by viewModel.weeklyCompletionSummary.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val completedReminders by viewModel.filteredCompletedReminders.collectAsState()
    val completedSearchQuery by viewModel.completedSearchQuery.collectAsState()
    val completedCategoryFilter by viewModel.completedCategoryFilter.collectAsState()
    val completedDateRangeFilter by viewModel.completedDateRangeFilter.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val updateCheckState by viewModel.updateCheckState.collectAsState()

    var orbitTab by remember { mutableStateOf(OrbitSettingsTab.PREFERENCES) }

    // Section expansion states (Dashboard categories)
    // "general", "breeze", "flow", "orbit", "notifications", "personalization"
    var expandedSections by remember {
        mutableStateOf(
            when (settings.experienceMode) {
                UserExperienceMode.BREEZE -> setOf("general", "breeze")
                UserExperienceMode.FLOW -> setOf("general", "flow")
                UserExperienceMode.ORBIT -> setOf("general", "orbit")
            }
        )
    }

    fun toggleSection(sectionKey: String) {
        expandedSections = if (expandedSections.contains(sectionKey)) {
            expandedSections - sectionKey
        } else {
            expandedSections + sectionKey
        }
    }

    var showEditNameDialog by remember { mutableStateOf(false) }
    var tempUserName by remember { mutableStateOf(settings.userName) }

    // GitHub Release & Updates State
    var showEditRepoDialog by remember { mutableStateOf(false) }
    var tempGithubRepo by remember { mutableStateOf(settings.githubRepo) }
    var showGitHubHelpDialog by remember { mutableStateOf(false) }

    // Category Management State
    var showEditCategoryDialog by remember { mutableStateOf(false) }
    var categoryToEdit by remember { mutableStateOf<Category?>(null) }
    var editCatName by remember { mutableStateOf("") }
    var editCatIcon by remember { mutableStateOf("folder") }
    var editCatColor by remember { mutableStateOf(0xFF3B82F6L) }

    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var newCatName by remember { mutableStateOf("") }
    var newCatIcon by remember { mutableStateOf("folder") }
    var newCatColor by remember { mutableStateOf(0xFF3B82F6L) }

    var showDeleteCategoryDialog by remember { mutableStateOf(false) }
    var categoryToDelete by remember { mutableStateOf<Category?>(null) }

    var showResetConfirm by remember { mutableStateOf(false) }
    var showWipeAllConfirm by remember { mutableStateOf(false) }

    // Export State
    var showExportDialog by remember { mutableStateOf(false) }
    var exportedJsonContent by remember { mutableStateOf("") }

    // Import State
    var pendingParsedBackup by remember { mutableStateOf<ParsedBackupData?>(null) }
    var showConfirmRestoreDialog by remember { mutableStateOf(false) }

    var hasNotificationPermission by remember {
        mutableStateOf(com.example.notification.NotificationHelper.hasNotificationPermission(context))
    }
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasNotificationPermission = isGranted
        if (isGranted) {
            Toast.makeText(context, "Notification permission granted!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Notification permission not granted", Toast.LENGTH_SHORT).show()
        }
    }

    // File picker launcher for JSON import
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val reader = BufferedReader(InputStreamReader(inputStream))
                val jsonString = reader.readText()
                reader.close()
                inputStream?.close()

                coroutineScope.launch {
                    val parsed = viewModel.parseBackup(jsonString)
                    if (parsed != null && (parsed.reminders.isNotEmpty() || parsed.categories.isNotEmpty() || parsed.settings != null)) {
                        pendingParsedBackup = parsed
                        showConfirmRestoreDialog = true
                    } else {
                        Toast.makeText(context, "Invalid or empty backup file format", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error reading backup file: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    val primaryAccent = Color(settings.accentPalette.primaryHex)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Sleek Dashboard Header & Profile Overview Card
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "PREFERENCES & CONTROLS",
                            style = MaterialTheme.typography.labelSmall,
                            color = primaryAccent,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = "Settings",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    // Welcome Tour Pill
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = primaryAccent.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, primaryAccent.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onShowOnboarding() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = primaryAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Tour",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = primaryAccent
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Compact Profile & Active Mode Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(primaryAccent.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = settings.experienceMode.emoji,
                                    fontSize = 22.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = settings.userName.ifBlank { "Friend" },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    IconButton(
                                        onClick = {
                                            tempUserName = settings.userName
                                            showEditNameDialog = true
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit Name",
                                            modifier = Modifier.size(14.dp),
                                            tint = primaryAccent
                                        )
                                    }
                                }
                                Text(
                                    text = "🔥 ${stats.currentStreakDays}d Streak • ${settings.experienceMode.title} Active",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Experience Mode Switcher Pills
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            UserExperienceMode.values().forEach { mode ->
                                val isSelected = settings.experienceMode == mode
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) primaryAccent else MaterialTheme.colorScheme.surface,
                                    border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { viewModel.setExperienceMode(mode) }
                                ) {
                                    Text(
                                        text = mode.emoji,
                                        fontSize = 14.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // =========================================================================
        // GROUPED DASHBOARD CATEGORY CARDS (Compact, Expandable, Premium)
        // =========================================================================

        // CATEGORY 1: ⚙️ General
        item {
            val isExpanded = expandedSections.contains("general")
            SettingsCategoryCard(
                emoji = "⚙️",
                title = "General",
                description = "App appearance, theme & default preferences",
                statusBadge = settings.themeMode.title,
                isExpanded = isExpanded,
                onToggle = { toggleSection("general") },
                accentColor = primaryAccent
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Theme Mode Selector
                    Text("App Theme", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppThemeMode.values().forEach { mode ->
                            val isSelected = settings.themeMode == mode
                            val icon = when (mode) {
                                AppThemeMode.LIGHT -> Icons.Default.LightMode
                                AppThemeMode.DARK -> Icons.Default.DarkMode
                                AppThemeMode.SYSTEM -> Icons.Default.SettingsBrightness
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) primaryAccent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = if (isSelected) BorderStroke(1.5.dp, primaryAccent) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { viewModel.updateSettings(settings.copy(themeMode = mode)) }
                                    .testTag("theme_${mode.name.lowercase()}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = mode.title,
                                        tint = if (isSelected) primaryAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = mode.title,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) primaryAccent else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Divider(color = MaterialTheme.colorScheme.surfaceVariant)

                    // Profile Name
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("User Profile", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("Name used in daily greetings", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        OutlinedButton(
                            onClick = {
                                tempUserName = settings.userName
                                showEditNameDialog = true
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text(settings.userName.ifBlank { "Edit" }, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // GitHub Repository & Release Updates Section
                    Divider(color = MaterialTheme.colorScheme.surfaceVariant)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(primaryAccent.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Update,
                                        contentDescription = null,
                                        tint = primaryAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "GitHub Release Updates",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "App Version v${BuildConfig.VERSION_NAME}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            IconButton(
                                onClick = { showGitHubHelpDialog = true },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.HelpOutline,
                                    contentDescription = "Release Guide",
                                    tint = primaryAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Target GitHub Repository Bar
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Target Repository",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = settings.githubRepo.ifBlank { "n1s4t/memora" },
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        tempGithubRepo = settings.githubRepo
                                        showEditRepoDialog = true
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit Repo",
                                        tint = primaryAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        // Update Status Banner
                        when (val state = updateCheckState) {
                            is UpdateCheckState.Checking -> {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = primaryAccent.copy(alpha = 0.1f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                            color = primaryAccent
                                        )
                                        Text(
                                            text = "Checking GitHub for new releases...",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = primaryAccent,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                            is UpdateCheckState.UpdateAvailable -> {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFF10B981).copy(alpha = 0.15f),
                                    border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "🚀 Update ${state.releaseInfo.tagName} Available!",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF047857)
                                            )
                                            Text(
                                                text = state.releaseInfo.releaseTitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        FilledTonalButton(
                                            onClick = { viewModel.showUpdateDialog(state.releaseInfo) },
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                            modifier = Modifier.height(30.dp)
                                        ) {
                                            Text("View", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                            is UpdateCheckState.UpToDate -> {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = Color(0xFF10B981),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "App is up to date (v${BuildConfig.VERSION_NAME})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            is UpdateCheckState.Error -> {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.WarningAmber,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = state.message,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                            is UpdateCheckState.Idle -> {
                                // Default
                            }
                        }

                        // Check Updates Action Button & Auto-check switch
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { viewModel.checkForUpdates(isManual = true) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Check Updates", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                                modifier = Modifier.height(40.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("Auto-check", style = MaterialTheme.typography.labelSmall)
                                    Switch(
                                        checked = settings.autoCheckUpdates,
                                        onCheckedChange = { viewModel.updateSettings(settings.copy(autoCheckUpdates = it)) },
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Version & Tour Info
                    Divider(color = MaterialTheme.colorScheme.surfaceVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Memora v${BuildConfig.VERSION_NAME} • Offline-First Focus",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = onShowOnboarding,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Replay Tour", fontSize = 11.sp, color = primaryAccent, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // CATEGORY 2: 🌱 Breeze Mode
        item {
            val isExpanded = expandedSections.contains("breeze")
            SettingsCategoryCard(
                emoji = "🌱",
                title = "Breeze Mode",
                description = "Simple categories, gentle notifications & calm focus",
                statusBadge = if (settings.experienceMode == UserExperienceMode.BREEZE) "Active Mode" else null,
                isExpanded = isExpanded,
                onToggle = { toggleSection("breeze") },
                accentColor = Color(0xFF10B981)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Breeze keeps things tranquil with zero clutter and essential task reminders.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Quick Switch to Breeze Button
                    if (settings.experienceMode != UserExperienceMode.BREEZE) {
                        FilledTonalButton(
                            onClick = { viewModel.setExperienceMode(UserExperienceMode.BREEZE) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Switch to Breeze Mode 🌱", fontWeight = FontWeight.Bold)
                        }
                    }

                    // Simple Categories Overview
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Active Categories (${categories.size})", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                TextButton(
                                    onClick = {
                                        newCatName = ""
                                        newCatIcon = "folder"
                                        newCatColor = Category.PRESET_PALETTE_COLORS.first()
                                        showAddCategoryDialog = true
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("+ Add", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                                }
                            }
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                categories.forEach { cat ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = cat.composeColor.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, cat.composeColor.copy(alpha = 0.35f))
                                    ) {
                                        Text(
                                            text = "${cat.getEmoji()} ${cat.name}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Reset / Sample Data button
                    OutlinedButton(
                        onClick = { showResetConfirm = true },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.RestartAlt, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Load Beginner Sample Tasks", fontSize = 12.sp)
                    }
                }
            }
        }

        // CATEGORY 3: ✨ Flow Mode
        item {
            val isExpanded = expandedSections.contains("flow")
            SettingsCategoryCard(
                emoji = "✨",
                title = "Flow Mode",
                description = "Calendar scheduling, custom categories & repeating rules",
                statusBadge = if (settings.experienceMode == UserExperienceMode.FLOW) "Active Mode" else null,
                isExpanded = isExpanded,
                onToggle = { toggleSection("flow") },
                accentColor = Color(0xFF3B82F6)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (settings.experienceMode != UserExperienceMode.FLOW) {
                        FilledTonalButton(
                            onClick = { viewModel.setExperienceMode(UserExperienceMode.FLOW) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Switch to Flow Mode ✨", fontWeight = FontWeight.Bold)
                        }
                    }

                    Text("Full Category Customization", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)

                    // Categories Full List Editor
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        categories.forEach { cat ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(cat.composeColor.copy(alpha = 0.22f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = cat.getEmoji(), fontSize = 16.sp)
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = cat.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = {
                                            categoryToEdit = cat
                                            editCatName = cat.name
                                            editCatIcon = cat.iconKey
                                            editCatColor = cat.colorHex
                                            showEditCategoryDialog = true
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Edit, "Edit", tint = primaryAccent, modifier = Modifier.size(16.dp))
                                    }
                                    if (categories.size > 1) {
                                        IconButton(
                                            onClick = {
                                                categoryToDelete = cat
                                                showDeleteCategoryDialog = true
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = {
                                newCatName = ""
                                newCatIcon = "folder"
                                newCatColor = Category.PRESET_PALETTE_COLORS.first()
                                showAddCategoryDialog = true
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Category", fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = { viewModel.resetCategoriesToDefault() },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Reset", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // CATEGORY 4: 🚀 Orbit Mode
        item {
            val isExpanded = expandedSections.contains("orbit")
            SettingsCategoryCard(
                emoji = "🚀",
                title = "Orbit Mode",
                description = "Advanced automations, analytics, database & data backup",
                statusBadge = if (settings.experienceMode == UserExperienceMode.ORBIT) "Active Mode" else null,
                isExpanded = isExpanded,
                onToggle = { toggleSection("orbit") },
                accentColor = Color(0xFF8B5CF6)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (settings.experienceMode != UserExperienceMode.ORBIT) {
                        FilledTonalButton(
                            onClick = { viewModel.setExperienceMode(UserExperienceMode.ORBIT) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Switch to Orbit Mode 🚀", fontWeight = FontWeight.Bold)
                        }
                    }

                    // Orbit Hub Sub-Navigation Tabs
                    TabRow(
                        selectedTabIndex = orbitTab.ordinal,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp)),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    ) {
                        OrbitSettingsTab.values().forEach { tab ->
                            Tab(
                                selected = orbitTab == tab,
                                onClick = { orbitTab = tab },
                                text = { Text(tab.label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                icon = { Icon(tab.icon, contentDescription = tab.label, modifier = Modifier.size(16.dp)) }
                            )
                        }
                    }

                    // Tab View Contents
                    when (orbitTab) {
                        OrbitSettingsTab.WEEKLY_STATS -> {
                            WeeklyCompletionBarChart(
                                weeklySummary = weeklySummary,
                                categories = categories,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        OrbitSettingsTab.COMPLETED_DB -> {
                            CompletedTasksDatabaseView(
                                completedReminders = completedReminders,
                                categories = categories,
                                searchQuery = completedSearchQuery,
                                onSearchQueryChange = { viewModel.setCompletedSearchQuery(it) },
                                selectedCategoryFilter = completedCategoryFilter,
                                onCategoryFilterChange = { viewModel.setCompletedCategoryFilter(it) },
                                selectedDateRangeFilter = completedDateRangeFilter,
                                onDateRangeFilterChange = { viewModel.setCompletedDateRangeFilter(it) },
                                onUncompleteReminder = { viewModel.uncompleteReminder(it) },
                                onDeletePermanently = { viewModel.deleteCompletedPermanently(it) },
                                onClearAllHistory = { viewModel.clearCompleted() },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        OrbitSettingsTab.PREFERENCES -> {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFF8B5CF6).copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.3f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Storage, null, tint = Color(0xFF8B5CF6), modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("100% Offline Room SQLite Database", style = MaterialTheme.typography.labelMedium, color = Color(0xFF8B5CF6), fontWeight = FontWeight.Bold)
                                    }
                                }

                                // Backup & Export JSON
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.exportBackup { json ->
                                                exportedJsonContent = json
                                                showExportDialog = true
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("btn_export_json"),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(Icons.Default.FileDownload, null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Export JSON", fontSize = 11.sp)
                                    }

                                    OutlinedButton(
                                        onClick = { filePickerLauncher.launch("application/json") },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("btn_import_file"),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(Icons.Default.FileUpload, null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Import JSON", fontSize = 11.sp)
                                    }
                                }

                                // Danger Zone Clear All
                                OutlinedButton(
                                    onClick = { showWipeAllConfirm = true },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Delete, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Wipe All Data & Reset Streak", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // CATEGORY 5: 🔔 Notifications & Alerts
        item {
            val isExpanded = expandedSections.contains("notifications")
            val notifStatus = if (hasNotificationPermission) "Active" else "Action Needed"
            SettingsCategoryCard(
                emoji = "🔔",
                title = "Notifications",
                description = "Sound, vibration, snooze & reminder alerts",
                statusBadge = notifStatus,
                isExpanded = isExpanded,
                onToggle = { toggleSection("notifications") },
                accentColor = if (hasNotificationPermission) Color(0xFF10B981) else MaterialTheme.colorScheme.error
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // System Notification Status
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = if (hasNotificationPermission) Icons.Default.CheckCircle else Icons.Default.Notifications,
                                contentDescription = null,
                                tint = if (hasNotificationPermission) Color(0xFF10B981) else MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("System Permission", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = if (hasNotificationPermission) "Allowed by device system" else "Notifications disabled in Android settings",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (hasNotificationPermission) Color(0xFF10B981) else MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        if (!hasNotificationPermission) {
                            Button(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        com.example.notification.NotificationHelper.openAppNotificationSettings(context)
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("Enable", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Divider(color = MaterialTheme.colorScheme.surfaceVariant)

                    // Sound Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.VolumeUp, null, tint = primaryAccent, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Alert Sound", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text("Play chime on due time", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = settings.isSoundEnabled,
                            onCheckedChange = { viewModel.updateSettings(settings.copy(isSoundEnabled = it)) },
                            modifier = Modifier.testTag("switch_sound")
                        )
                    }

                    Divider(color = MaterialTheme.colorScheme.surfaceVariant)

                    // Vibration Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Vibration, null, tint = primaryAccent, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Haptic Vibration", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text("Vibrate device on alert", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = settings.isVibrateEnabled,
                            onCheckedChange = { viewModel.updateSettings(settings.copy(isVibrateEnabled = it)) },
                            modifier = Modifier.testTag("switch_vibration")
                        )
                    }

                    // Default Snooze Duration
                    Divider(color = MaterialTheme.colorScheme.surfaceVariant)
                    Text("Default Snooze Duration", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(5, 15, 30, 60).forEach { mins ->
                            val isSelected = settings.defaultSnoozeMinutes == mins
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.updateSettings(settings.copy(defaultSnoozeMinutes = mins)) },
                                label = { Text("${mins}m", fontSize = 11.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Divider(color = MaterialTheme.colorScheme.surfaceVariant)

                    // Personal Sound Selection
                    PersonalSoundPicker(
                        selectedSoundType = settings.defaultSoundType,
                        customSoundUri = settings.defaultCustomSoundUri,
                        customSoundName = settings.defaultCustomSoundName,
                        onSoundSelected = { selectedType, uri, name ->
                            viewModel.updateSettings(
                                settings.copy(
                                    defaultSoundType = selectedType,
                                    defaultCustomSoundUri = uri,
                                    defaultCustomSoundName = name
                                )
                            )
                        },
                        title = "Default Reminder Sound & Ringtone"
                    )

                    Divider(color = MaterialTheme.colorScheme.surfaceVariant)

                    // Send Test Alarm Notification button
                    OutlinedButton(
                        onClick = {
                            com.example.notification.NotificationHelper.showReminderNotification(
                                context = context,
                                reminderId = 888888L,
                                title = "Test Alarm Reminder ⏰",
                                notes = "Alarm sound & vibration active! Tap 'Yes, Got Reminded' or 'Snooze 10m'.",
                                isUrgent = true,
                                repeatOptionStr = "DAILY",
                                soundTypeStr = settings.defaultSoundType.name,
                                customSoundUri = settings.defaultCustomSoundUri
                            )
                            Toast.makeText(context, "Test alarm triggered with ${settings.defaultSoundType.title}!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Notifications, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Test Alarm Notification & Action Buttons ⏰", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    }
                }
            }
        }

        // CATEGORY 6: 🎨 Personalization
        item {
            val isExpanded = expandedSections.contains("personalization")
            SettingsCategoryCard(
                emoji = "🎨",
                title = "Personalization",
                description = "Palette colors, custom typography & styles",
                statusBadge = settings.accentPalette.displayName,
                isExpanded = isExpanded,
                onToggle = { toggleSection("personalization") },
                accentColor = primaryAccent
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Color Palette Selector
                    Text("Accent Color Palette", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AccentPalette.values().forEach { palette ->
                            val isSelected = settings.accentPalette == palette
                            val pColor = Color(palette.primaryHex)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) pColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                border = if (isSelected) BorderStroke(1.5.dp, pColor) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { viewModel.updateSettings(settings.copy(accentPalette = palette)) }
                                    .testTag("accent_${palette.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(pColor)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = palette.displayName,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) pColor else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    // Font Typography
                    Divider(color = MaterialTheme.colorScheme.surfaceVariant)
                    Text("Font Typography", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppFontStyle.values().forEach { fontStyle ->
                            val isSelected = settings.fontStyle == fontStyle
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.updateSettings(settings.copy(fontStyle = fontStyle)) },
                                label = { Text(fontStyle.displayName, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
        }
    }

    // =========================================================================
    // DIALOGS & OVERLAYS
    // =========================================================================

    // Edit Name Dialog
    if (showEditNameDialog) {
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            title = { Text("What should we call you?", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = tempUserName,
                    onValueChange = { tempUserName = it },
                    label = { Text("Your Name or Nickname") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.setUserName(tempUserName)
                        showEditNameDialog = false
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Reset Confirmation Dialog
    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Load Sample Reminders?", fontWeight = FontWeight.Bold) },
            text = { Text("This will load a fresh set of helpful beginner-friendly reminder tasks to explore.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetToSampleData()
                        showResetConfirm = false
                        Toast.makeText(context, "Sample reminders loaded", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Load Samples")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Wipe All Confirmation Dialog
    if (showWipeAllConfirm) {
        AlertDialog(
            onDismissRequest = { showWipeAllConfirm = false },
            title = { Text("Clear All Reminders & Data?", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error) },
            text = { Text("This will permanently remove all tasks and reset your daily streak. This cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllDataAndResetStreak()
                        showWipeAllConfirm = false
                        Toast.makeText(context, "All data cleared", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Clear Everything")
                }
            },
            dismissButton = {
                TextButton(onClick = { showWipeAllConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Export Dialog
    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Backup Ready", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Your offline backup JSON is prepared:")
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = exportedJsonContent.take(200) + if (exportedJsonContent.length > 200) "..." else "",
                            fontSize = 11.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Memora Backup", exportedJsonContent))
                        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                        showExportDialog = false
                    }
                ) {
                    Text("Copy JSON")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    // Confirm Restore Dialog
    if (showConfirmRestoreDialog && pendingParsedBackup != null) {
        val parsed = pendingParsedBackup!!
        AlertDialog(
            onDismissRequest = { showConfirmRestoreDialog = false },
            title = { Text("Restore Backup File?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Found ${parsed.reminders.size} reminders and ${parsed.categories.size} categories. Would you like to replace existing data?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.restoreBackup(parsed, overwrite = true) { summary ->
                            Toast.makeText(context, "Restored ${summary.remindersRestored} reminders", Toast.LENGTH_SHORT).show()
                        }
                        showConfirmRestoreDialog = false
                    }
                ) {
                    Text("Replace & Restore")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmRestoreDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Edit Category Dialog
    if (showEditCategoryDialog && categoryToEdit != null) {
        AlertDialog(
            onDismissRequest = { showEditCategoryDialog = false },
            title = { Text("Edit Category", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    // Live Preview Card
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(editCatColor).copy(alpha = 0.16f),
                        border = BorderStroke(1.5.dp, Color(editCatColor)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(editCatColor).copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = Category(id = "", name = "", iconKey = editCatIcon, colorHex = editCatColor).getEmoji(),
                                    fontSize = 18.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (editCatName.isBlank()) "Category Name" else editCatName,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Category Name Field
                    OutlinedTextField(
                        value = editCatName,
                        onValueChange = { editCatName = it },
                        label = { Text("Category Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Icon / Emoji Selection
                    Text("Select Icon / Emoji", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Category.PRESET_ICON_OPTIONS.forEach { (key, emoji, _) ->
                            val isSelected = editCatIcon == key
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { editCatIcon = key }
                                    .size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = emoji, fontSize = 18.sp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Color Palette Selection
                    Text("Select Color", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Category.PRESET_PALETTE_COLORS.forEach { hex ->
                            val color = Color(hex)
                            val isSelected = editCatColor == hex
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .clickable { editCatColor = hex }
                                    .then(
                                        if (isSelected) Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                        else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected Color",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editCatName.isNotBlank()) {
                            viewModel.updateCategory(
                                categoryToEdit!!.copy(
                                    name = editCatName.trim(),
                                    iconKey = editCatIcon,
                                    colorHex = editCatColor
                                )
                            )
                            showEditCategoryDialog = false
                            Toast.makeText(context, "Category updated", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = editCatName.isNotBlank(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditCategoryDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Add Category Dialog
    if (showAddCategoryDialog) {
        AlertDialog(
            onDismissRequest = { showAddCategoryDialog = false },
            title = { Text("New Category", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    // Live Preview Card
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(newCatColor).copy(alpha = 0.16f),
                        border = BorderStroke(1.5.dp, Color(newCatColor)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(newCatColor).copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = Category(id = "", name = "", iconKey = newCatIcon, colorHex = newCatColor).getEmoji(),
                                    fontSize = 18.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (newCatName.isBlank()) "Category Name" else newCatName,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Category Name Field
                    OutlinedTextField(
                        value = newCatName,
                        onValueChange = { newCatName = it },
                        label = { Text("Category Name (e.g. Cooking, Finance)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Icon / Emoji Selection
                    Text("Select Icon / Emoji", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Category.PRESET_ICON_OPTIONS.forEach { (key, emoji, _) ->
                            val isSelected = newCatIcon == key
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { newCatIcon = key }
                                    .size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = emoji, fontSize = 18.sp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Color Palette Selection
                    Text("Select Color", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Category.PRESET_PALETTE_COLORS.forEach { hex ->
                            val color = Color(hex)
                            val isSelected = newCatColor == hex
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .clickable { newCatColor = hex }
                                    .then(
                                        if (isSelected) Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                        else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected Color",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newCatName.isNotBlank()) {
                            viewModel.addCategory(
                                name = newCatName.trim(),
                                colorHex = newCatColor,
                                iconKey = newCatIcon
                            )
                            showAddCategoryDialog = false
                            Toast.makeText(context, "Category '${newCatName.trim()}' added", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = newCatName.isNotBlank(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Add Category")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCategoryDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Delete Category Dialog
    if (showDeleteCategoryDialog && categoryToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteCategoryDialog = false },
            title = { Text("Delete Category?", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error) },
            text = {
                Text("Are you sure you want to delete '${categoryToDelete!!.name}'? Any reminders in this category will be safely moved to another category.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteCategory(categoryToDelete!!.id)
                        showDeleteCategoryDialog = false
                        Toast.makeText(context, "Category deleted", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteCategoryDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Configure GitHub Repository Dialog
    if (showEditRepoDialog) {
        AlertDialog(
            onDismissRequest = { showEditRepoDialog = false },
            title = { Text("GitHub Repository", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter your GitHub repository as 'owner/repo'. Memora queries this repository's releases to prompt for updates.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = tempGithubRepo,
                        onValueChange = { tempGithubRepo = it },
                        label = { Text("Repository (owner/repo)") },
                        placeholder = { Text("e.g. n1s4t/memora") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = { tempGithubRepo = "n1s4t/memora" },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Reset to Default", fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clean = tempGithubRepo.trim().removePrefix("https://github.com/").removeSuffix("/")
                        if (clean.contains("/")) {
                            viewModel.updateGitHubRepo(clean)
                            showEditRepoDialog = false
                            Toast.makeText(context, "Repository updated to '$clean'", Toast.LENGTH_SHORT).show()
                            viewModel.checkForUpdates(isManual = true)
                        } else {
                            Toast.makeText(context, "Please use 'owner/repo' format (e.g. username/repo)", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Save & Check")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditRepoDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // GitHub Release Setup & Publishing Guide Dialog
    if (showGitHubHelpDialog) {
        AlertDialog(
            onDismissRequest = { showGitHubHelpDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🚀 How GitHub Releases & Updates Work", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Memora includes a built-in automated updater that checks GitHub Releases for new APK versions.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Step 1
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("1. Upload / Push to GitHub", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge, color = primaryAccent)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "In Google AI Studio, click the Export / Push to GitHub option in the top bar, or export as ZIP and push to your GitHub repo.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Step 2
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("2. Create a GitHub Release", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge, color = primaryAccent)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "On your GitHub repo, go to Releases ➔ 'Draft a new release'. Name your tag (e.g. 'v1.1' or 'v2.0') and add changelog notes.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Step 3
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("3. Attach the APK File", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge, color = primaryAccent)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Drag & drop your release APK into the release assets. The updater will automatically link directly to this APK download.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Step 4
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF10B981).copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("4. Automatic In-App Prompt 🎉", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge, color = Color(0xFF047857))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Whenever users open the app or tap 'Check Updates', Memora will detect the new release tag, show the release notes, and let them install the update!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showGitHubHelpDialog = false },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Got It!")
                }
            }
        )
    }
}

/**
 * Reusable, Compact, Dashboard-style Expandable Category Card
 */
@Composable
private fun SettingsCategoryCard(
    emoji: String,
    title: String,
    description: String,
    statusBadge: String? = null,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    content: @Composable () -> Unit
) {
    val rotationState by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "chevron_rotate"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 2.dp else 0.5.dp),
        border = BorderStroke(
            width = if (isExpanded) 1.5.dp else 1.dp,
            color = if (isExpanded) accentColor.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header Row (Always Visible, Clickable)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Emoji Badge Circle
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = emoji, fontSize = 20.sp)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (statusBadge != null) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = accentColor.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = statusBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = accentColor,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Animated Expand Chevron
                IconButton(
                    onClick = onToggle,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) "Collapse" else "Expand",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.rotate(rotationState)
                    )
                }
            }

            // Expandable Content Body
            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(animationSpec = spring()),
                exit = fadeOut() + shrinkVertically(animationSpec = spring())
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 2.dp)
                ) {
                    Divider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                        modifier = Modifier.padding(bottom = 14.dp)
                    )
                    content()
                }
            }
        }
    }
}
