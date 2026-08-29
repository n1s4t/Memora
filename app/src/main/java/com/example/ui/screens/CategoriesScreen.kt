package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Category
import com.example.model.Reminder
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SwipeableReminderItem
import com.example.viewmodel.ReminderViewModel

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    viewModel: ReminderViewModel,
    onOpenCreateReminder: () -> Unit,
    onEditReminder: (Reminder) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val allReminders by viewModel.allReminders.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val stats by viewModel.stats.collectAsState()

    var selectedCategory by remember { mutableStateOf<Category?>(null) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var categoryToEdit by remember { mutableStateOf<Category?>(null) }
    var categoryToDelete by remember { mutableStateOf<Category?>(null) }
    var showResetRemindersDialog by remember { mutableStateOf(false) }
    var showResetStreakDialog by remember { mutableStateOf(false) }
    var showOptionsMenu by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        if (selectedCategory == null) {
            // ==========================================
            // ALL CATEGORIES OVERVIEW
            // ==========================================
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 96.dp)
            ) {
                // Header
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "ORGANIZATION",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Categories",
                                    style = MaterialTheme.typography.displayMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Button(
                                    onClick = { showAddCategoryDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("btn_new_category")
                                ) {
                                    Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("New")
                                }

                                Box {
                                    IconButton(
                                        onClick = { showOptionsMenu = true },
                                        modifier = Modifier.testTag("btn_categories_menu")
                                    ) {
                                        Icon(Icons.Default.MoreVert, contentDescription = "More Options")
                                    }

                                    DropdownMenu(
                                        expanded = showOptionsMenu,
                                        onDismissRequest = { showOptionsMenu = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("Reset All Reminders as New") },
                                            leadingIcon = { Icon(Icons.Default.RestartAlt, null, tint = MaterialTheme.colorScheme.primary) },
                                            onClick = {
                                                showOptionsMenu = false
                                                showResetRemindersDialog = true
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Reset Daily Streak to 0") },
                                            leadingIcon = { Icon(Icons.Default.LocalFireDepartment, null, tint = Color(0xFFF97316)) },
                                            onClick = {
                                                showOptionsMenu = false
                                                showResetStreakDialog = true
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Reset Categories to Default") },
                                            leadingIcon = { Icon(Icons.Default.Refresh, null) },
                                            onClick = {
                                                showOptionsMenu = false
                                                viewModel.resetCategoriesToDefault()
                                                Toast.makeText(context, "Categories restored to default", Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Quick Management Action Bar
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clickable { showResetStreakDialog = true }
                                ) {
                                    Icon(
                                        Icons.Default.LocalFireDepartment,
                                        contentDescription = "Streak",
                                        tint = Color(0xFFF97316),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${stats.currentStreakDays}d Streak",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFEA580C)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "(Tap to reset)",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                TextButton(
                                    onClick = { showResetRemindersDialog = true },
                                    modifier = Modifier.height(32.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Icon(Icons.Default.RestartAlt, null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Reset Tasks as New", fontSize = 11.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                // Category Cards Grid (2-column rows)
                items(categories.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { cat ->
                            val catReminders = allReminders.filter { it.categoryId == cat.id }
                            val completedCount = catReminders.count { it.isCompleted }
                            val totalCount = catReminders.size
                            val progress = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f

                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { selectedCategory = cat }
                                    .testTag("category_card_${cat.id}"),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(cat.composeColor.copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = cat.getIcon(),
                                                contentDescription = cat.name,
                                                tint = cat.composeColor,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            // Edit button
                                            IconButton(
                                                onClick = { categoryToEdit = cat },
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .testTag("btn_edit_category_${cat.id}")
                                            ) {
                                                Icon(
                                                    Icons.Default.Edit,
                                                    contentDescription = "Edit Category",
                                                    modifier = Modifier.size(16.dp),
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }

                                            // Delete button
                                            IconButton(
                                                onClick = { categoryToDelete = cat },
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .testTag("btn_delete_category_${cat.id}")
                                            ) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = "Delete Category",
                                                    modifier = Modifier.size(16.dp),
                                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text(
                                        text = cat.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = cat.composeColor,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                        strokeCap = StrokeCap.Round
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "$completedCount/$totalCount done",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "${(progress * 100).toInt()}%",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = cat.composeColor
                                        )
                                    }
                                }
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        } else {
            // ==========================================
            // DETAILED CATEGORY FILTER VIEW
            // ==========================================
            val cat = selectedCategory!!
            val categoryReminders = remember(allReminders, cat) {
                allReminders.filter { it.categoryId == cat.id }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 96.dp)
            ) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                IconButton(onClick = { selectedCategory = null }) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(cat.composeColor.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        cat.getIcon(),
                                        contentDescription = null,
                                        tint = cat.composeColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = cat.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${categoryReminders.size} reminders",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { categoryToEdit = cat }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit Category", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { categoryToDelete = cat }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Category", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }

                if (categoryReminders.isNotEmpty()) {
                    items(categoryReminders, key = { it.id }) { reminder ->
                        SwipeableReminderItem(
                            reminder = reminder,
                            category = cat,
                            onToggleComplete = { viewModel.toggleCompletion(reminder) },
                            onToggleSubtask = { subId -> viewModel.toggleSubtask(reminder, subId) },
                            onEdit = { onEditReminder(reminder) },
                            onDelete = { viewModel.deleteReminder(reminder) },
                            onSnooze = { mins -> viewModel.snoozeReminder(reminder, mins) },
                            onTestNotification = { viewModel.testTriggerNotification(reminder) }
                        )
                    }
                } else {
                    item {
                        EmptyStateView(
                            title = "No Tasks in ${cat.name}",
                            subtitle = "Add your first reminder to this category by tapping + below.",
                            actionLabel = "Add Reminder",
                            onAction = onOpenCreateReminder
                        )
                    }
                }
            }
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = onOpenCreateReminder,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp)
                .testTag("fab_add_category_view"),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            shape = RoundedCornerShape(18.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Reminder", modifier = Modifier.size(26.dp))
        }
    }

    // ==========================================
    // CREATE NEW CATEGORY DIALOG
    // ==========================================
    if (showAddCategoryDialog) {
        CategoryEditorDialog(
            title = "Create New Category",
            confirmButtonLabel = "Create",
            initialName = "",
            initialColorHex = Category.PRESET_PALETTE_COLORS[0],
            initialIconKey = "folder",
            onDismiss = { showAddCategoryDialog = false },
            onSave = { name, colorHex, iconKey ->
                viewModel.addCategory(name, colorHex, iconKey)
                showAddCategoryDialog = false
                Toast.makeText(context, "Category created", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // ==========================================
    // EDIT / RENAME CATEGORY DIALOG
    // ==========================================
    categoryToEdit?.let { cat ->
        CategoryEditorDialog(
            title = "Edit & Rename Category",
            confirmButtonLabel = "Save Changes",
            initialName = cat.name,
            initialColorHex = cat.colorHex,
            initialIconKey = cat.iconKey,
            onDismiss = { categoryToEdit = null },
            onSave = { newName, newColorHex, newIconKey ->
                val updated = cat.copy(name = newName, colorHex = newColorHex, iconKey = newIconKey)
                viewModel.updateCategory(updated)
                if (selectedCategory?.id == cat.id) {
                    selectedCategory = updated
                }
                categoryToEdit = null
                Toast.makeText(context, "Category updated", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // ==========================================
    // DELETE CATEGORY CONFIRMATION DIALOG
    // ==========================================
    categoryToDelete?.let { cat ->
        val catReminders = allReminders.filter { it.categoryId == cat.id }
        AlertDialog(
            onDismissRequest = { categoryToDelete = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Delete \"${cat.name}\"?", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Text(
                        text = "Are you sure you want to delete this category?",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (catReminders.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${catReminders.size} existing reminders in this category will be safely reassigned to the default Personal category.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteCategory(cat.id)
                        if (selectedCategory?.id == cat.id) {
                            selectedCategory = null
                        }
                        categoryToDelete = null
                        Toast.makeText(context, "Category deleted", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete Category")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { categoryToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // ==========================================
    // RESET STREAK TO 0 DIALOG
    // ==========================================
    if (showResetStreakDialog) {
        AlertDialog(
            onDismissRequest = { showResetStreakDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocalFireDepartment, null, tint = Color(0xFFF97316))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reset Streak to 0", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(
                    text = "Current streak is ${stats.currentStreakDays} days. Would you like to reset your daily streak counter back to 0?",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetStreakToZero()
                        showResetStreakDialog = false
                        Toast.makeText(context, "Daily streak reset to 0", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C))
                ) {
                    Text("Reset to 0")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetStreakDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // ==========================================
    // RESET ALL REMINDERS AS NEW DIALOG
    // ==========================================
    if (showResetRemindersDialog) {
        AlertDialog(
            onDismissRequest = { showResetRemindersDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.RestartAlt, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reset Reminders as New", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(
                    text = "This will mark all completed reminders and subtask checklist items as active/uncompleted and reset snooze counters so you can tackle them anew.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetAllRemindersAsNew()
                        showResetRemindersDialog = false
                        Toast.makeText(context, "All reminders reset as new", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Reset All as New")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetRemindersDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

/**
 * Reusable Category Editor & Creation Dialog supporting custom colors and icons
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryEditorDialog(
    title: String,
    confirmButtonLabel: String,
    initialName: String,
    initialColorHex: Long,
    initialIconKey: String,
    onDismiss: () -> Unit,
    onSave: (name: String, colorHex: Long, iconKey: String) -> Unit
) {
    var categoryName by remember { mutableStateOf(initialName) }
    var selectedColorHex by remember { mutableStateOf(initialColorHex) }
    var selectedIconKey by remember { mutableStateOf(initialIconKey) }

    val presetColors = Category.PRESET_PALETTE_COLORS
    val presetIcons = Category.PRESET_ICONS

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Live preview badge
                val previewCategory = Category(
                    id = "preview",
                    name = if (categoryName.isBlank()) "Category Name" else categoryName.trim(),
                    colorHex = selectedColorHex,
                    iconKey = selectedIconKey
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(selectedColorHex).copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(selectedColorHex).copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(selectedColorHex)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = previewCategory.getIcon(),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Preview:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = previewCategory.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(selectedColorHex)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Name field
                OutlinedTextField(
                    value = categoryName,
                    onValueChange = { categoryName = it },
                    label = { Text("Category Name") },
                    placeholder = { Text("e.g. Finance, Groceries, Fitness") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_category_name"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(selectedColorHex),
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Preset Color Palette
                Text(
                    text = "Preset Color Palette",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetColors.forEach { hex ->
                        val isSelected = selectedColorHex == hex
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .clickable { selectedColorHex = hex }
                                .testTag("color_picker_${hex.toString(16)}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Preset Icon Selector
                Text(
                    text = "Category Icon",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetIcons.forEach { key ->
                        val isSelected = selectedIconKey == key
                        val dummyCat = Category(id = "", name = "", colorHex = selectedColorHex, iconKey = key)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) Color(selectedColorHex).copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, Color(selectedColorHex)) else null,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedIconKey = key }
                                .padding(2.dp)
                                .testTag("icon_picker_$key")
                        ) {
                            Box(
                                modifier = Modifier.padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = dummyCat.getIcon(),
                                    contentDescription = key,
                                    tint = if (isSelected) Color(selectedColorHex) else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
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
                    if (categoryName.isNotBlank()) {
                        onSave(categoryName.trim(), selectedColorHex, selectedIconKey)
                    }
                },
                enabled = categoryName.isNotBlank(),
                modifier = Modifier.testTag("btn_save_category_dialog"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(selectedColorHex))
            ) {
                Text(confirmButtonLabel, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
