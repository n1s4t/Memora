package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.model.Reminder
import com.example.ui.components.AppNavDestination
import com.example.ui.components.CreateReminderBottomSheet
import com.example.ui.components.NudgeBottomBar
import com.example.ui.components.VoiceInputDialog
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.UpcomingScreen
import com.example.ui.theme.MemoraTheme
import com.example.viewmodel.ReminderViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: ReminderViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by viewModel.settings.collectAsState()

            MemoraTheme(settings = settings) {
                MemoraApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemoraApp(
    viewModel: ReminderViewModel
) {
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentDestination by remember { mutableStateOf(AppNavDestination.TODAY) }
    var showCreateSheet by remember { mutableStateOf(false) }
    var preselectedDateMillis by remember { mutableStateOf<Long?>(null) }
    var editingReminder by remember { mutableStateOf<Reminder?>(null) }
    var showVoiceDialog by remember { mutableStateOf(false) }
    var showOnboarding by remember { mutableStateOf(false) }

    val categories by viewModel.categories.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val recentlyDeleted by viewModel.recentlyDeletedReminder.collectAsState()
    val pendingUpdate by viewModel.pendingUpdateDialog.collectAsState()

    // Undo delete snackbar trigger
    LaunchedEffect(recentlyDeleted) {
        recentlyDeleted?.let { deleted ->
            coroutineScope.launch {
                val result = snackbarHostState.showSnackbar(
                    message = "Deleted \"${deleted.title}\"",
                    actionLabel = "Undo",
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    viewModel.undoDelete()
                } else {
                    viewModel.clearRecentlyDeleted()
                }
            }
        }
    }

    if (!settings.hasCompletedOnboarding || showOnboarding) {
        OnboardingScreen(
            viewModel = viewModel,
            onFinish = { showOnboarding = false }
        )
    } else {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                NudgeBottomBar(
                    currentDestination = currentDestination,
                    onNavigate = { destination -> currentDestination = destination },
                    todayBadgeCount = stats.overdueCount + stats.todayCount,
                    experienceMode = settings.experienceMode
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AnimatedContent(
                    targetState = currentDestination,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "screen_transition"
                ) { destination ->
                    when (destination) {
                        AppNavDestination.TODAY -> TodayScreen(
                            viewModel = viewModel,
                            onOpenCreateReminder = {
                                editingReminder = null
                                preselectedDateMillis = null
                                showCreateSheet = true
                            },
                            onEditReminder = { reminder ->
                                editingReminder = reminder
                                preselectedDateMillis = null
                                showCreateSheet = true
                            }
                        )
                        AppNavDestination.UPCOMING -> UpcomingScreen(
                            viewModel = viewModel,
                            onOpenCreateReminder = {
                                editingReminder = null
                                preselectedDateMillis = null
                                showCreateSheet = true
                            },
                            onEditReminder = { reminder ->
                                editingReminder = reminder
                                preselectedDateMillis = null
                                showCreateSheet = true
                            }
                        )
                        AppNavDestination.CALENDAR -> CalendarScreen(
                            viewModel = viewModel,
                            onOpenCreateReminder = { dateMillis ->
                                editingReminder = null
                                preselectedDateMillis = dateMillis ?: viewModel.selectedCalendarDateMillis.value
                                showCreateSheet = true
                            },
                            onEditReminder = { reminder ->
                                editingReminder = reminder
                                preselectedDateMillis = null
                                showCreateSheet = true
                            }
                        )
                        AppNavDestination.CATEGORIES -> CategoriesScreen(
                            viewModel = viewModel,
                            onOpenCreateReminder = {
                                editingReminder = null
                                preselectedDateMillis = null
                                showCreateSheet = true
                            },
                            onEditReminder = { reminder ->
                                editingReminder = reminder
                                preselectedDateMillis = null
                                showCreateSheet = true
                            }
                        )
                        AppNavDestination.SETTINGS -> SettingsScreen(
                            viewModel = viewModel,
                            onShowOnboarding = { showOnboarding = true }
                        )
                    }
                }
            }
        }
    }

    // Create / Edit Reminder Bottom Sheet
    if (showCreateSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        CreateReminderBottomSheet(
            existingReminder = editingReminder,
            initialDueDateMillis = preselectedDateMillis,
            categories = categories,
            sheetState = sheetState,
            onDismiss = {
                showCreateSheet = false
                editingReminder = null
                preselectedDateMillis = null
            },
            onSave = { reminder ->
                if (editingReminder == null) {
                    viewModel.addReminder(reminder)
                } else {
                    viewModel.updateReminder(reminder)
                }
                showCreateSheet = false
                editingReminder = null
                preselectedDateMillis = null
            },
            onOpenVoiceInput = {
                showVoiceDialog = true
            }
        )
    }

    // Voice Input Dialog
    if (showVoiceDialog) {
        VoiceInputDialog(
            onDismiss = { showVoiceDialog = false },
            onReminderParsed = { parsed ->
                val newReminder = Reminder(
                    title = parsed.title,
                    dueDateMillis = parsed.dueDateMillis,
                    dueTimeMinutes = parsed.dueTimeMinutes,
                    priority = parsed.priority,
                    categoryId = parsed.categoryId,
                    repeatOption = parsed.repeatOption
                )
                viewModel.addReminder(newReminder)
                showVoiceDialog = false
                showCreateSheet = false
            }
        )
    }

    // App Update Dialog from GitHub Releases
    pendingUpdate?.let { updateInfo ->
        com.example.ui.components.AppUpdateDialog(
            releaseInfo = updateInfo,
            onDismiss = { viewModel.dismissUpdateDialog() }
        )
    }
}
