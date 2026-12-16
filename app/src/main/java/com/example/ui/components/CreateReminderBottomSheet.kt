package com.example.ui.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.NaturalLanguageParser
import com.example.model.Category
import com.example.model.Priority
import com.example.model.Reminder
import com.example.model.RepeatOption
import com.example.model.SoundType
import com.example.model.SubTask
import com.example.ui.theme.PriorityHigh
import com.example.ui.theme.PriorityLow
import com.example.ui.theme.PriorityMedium
import com.example.ui.theme.PriorityUrgent
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateReminderBottomSheet(
    existingReminder: Reminder? = null,
    initialDueDateMillis: Long? = null,
    categories: List<Category>,
    onDismiss: () -> Unit,
    onSave: (Reminder) -> Unit,
    onOpenVoiceInput: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    val context = LocalContext.current

    var title by remember(existingReminder) { mutableStateOf(existingReminder?.title ?: "") }
    var notes by remember(existingReminder) { mutableStateOf(existingReminder?.notes ?: "") }
    var dueDateMillis by remember(existingReminder, initialDueDateMillis) {
        mutableStateOf(existingReminder?.dueDateMillis ?: initialDueDateMillis)
    }
    var dueTimeMinutes by remember(existingReminder) { mutableStateOf(existingReminder?.dueTimeMinutes) }
    var priority by remember(existingReminder) { mutableStateOf(existingReminder?.priority ?: Priority.MEDIUM) }
    var selectedCategoryId by remember(existingReminder) { mutableStateOf(existingReminder?.categoryId ?: "personal") }
    var repeatOption by remember(existingReminder) { mutableStateOf(existingReminder?.repeatOption ?: RepeatOption.NONE) }
    var isPinned by remember(existingReminder) { mutableStateOf(existingReminder?.isPinned ?: false) }
    var soundType by remember(existingReminder) { mutableStateOf(existingReminder?.soundType ?: SoundType.SYSTEM_ALARM) }
    var customSoundUri by remember(existingReminder) { mutableStateOf(existingReminder?.customSoundUri) }
    var customSoundName by remember(existingReminder) { mutableStateOf(existingReminder?.customSoundName) }
    var subtasks by remember(existingReminder) { mutableStateOf(existingReminder?.subtasks ?: emptyList()) }
    var newSubtaskText by remember { mutableStateOf("") }

    // Live NLP preview
    val nlpParsed by remember(title) {
        derivedStateOf {
            if (existingReminder == null && title.isNotBlank()) {
                NaturalLanguageParser.parse(title)
            } else null
        }
    }

    fun applyNlp(parsed: com.example.engine.ParsedReminder) {
        title = parsed.title
        if (parsed.dueDateMillis != null) dueDateMillis = parsed.dueDateMillis
        if (parsed.dueTimeMinutes != null) dueTimeMinutes = parsed.dueTimeMinutes
        if (parsed.priority != Priority.MEDIUM) priority = parsed.priority
        if (parsed.categoryId != "personal") selectedCategoryId = parsed.categoryId
        if (parsed.repeatOption != RepeatOption.NONE) repeatOption = parsed.repeatOption
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = {
            Surface(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .size(width = 36.dp, height = 4.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.outlineVariant
            ) {}
        }
    ) {
        var showDetails by rememberSaveable { mutableStateOf(false) }
        Column(Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (existingReminder == null) "New reminder" else "Edit reminder",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { isPinned = !isPinned },
                            modifier = Modifier.testTag("btn_pin_reminder")
                        ) {
                            Icon(
                                imageVector = if (isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                contentDescription = "Pin Reminder",
                                tint = if (isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Title Field with Voice & NLP integration
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Reminder title") },
                    placeholder = { Text("Call the dentist") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_reminder_title"),
                    trailingIcon = {
                        IconButton(
                            onClick = onOpenVoiceInput,
                            modifier = Modifier.testTag("btn_voice_input")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Voice Input",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    shape = RoundedCornerShape(14.dp)
                )

                // Smart NLP auto-detection chip
                nlpParsed?.let { parsed ->
                    if (parsed.matchedDateLabel != null || parsed.matchedTimeLabel != null || parsed.priority != Priority.MEDIUM || parsed.categoryId != "personal") {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { applyNlp(parsed) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Event,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Suggested details",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    val priorityText = if (parsed.priority != Priority.MEDIUM) " • ${parsed.priority.emoji} ${parsed.priority.label}" else ""
                                    Text(
                                        text = "${parsed.matchedDateLabel ?: ""} ${parsed.matchedTimeLabel ?: ""} • ${parsed.categoryId.replaceFirstChar { it.uppercase() }}$priorityText".trim().removePrefix("• "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = "Apply",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Date & Time Selector
                Text(
                    text = "Date and time (optional)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (dueDateMillis != null) {
                    // Prominent Scheduled Date Card (shows the preselected date from Calendar or manual choice)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                val cal = Calendar.getInstance().apply {
                                    timeInMillis = dueDateMillis!!
                                }
                                DatePickerDialog(
                                    context,
                                    { _, year, month, dayOfMonth ->
                                        val selected = Calendar.getInstance().apply {
                                            set(year, month, dayOfMonth, 0, 0, 0)
                                            set(Calendar.MILLISECOND, 0)
                                        }
                                        dueDateMillis = selected.timeInMillis
                                    },
                                    cal.get(Calendar.YEAR),
                                    cal.get(Calendar.MONTH),
                                    cal.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = "Scheduled Date",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "📅 " + SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault()).format(Date(dueDateMillis!!)),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Tap if you want to change date",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = { dueDateMillis = null },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Clear Date",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Time picker & Quick time presets
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Time Picker Button
                        FilledTonalButton(
                            onClick = {
                                val currentHour = if (dueTimeMinutes != null) dueTimeMinutes!! / 60 else 9
                                val currentMin = if (dueTimeMinutes != null) dueTimeMinutes!! % 60 else 0
                                TimePickerDialog(
                                    context,
                                    { _, hourOfDay, minute ->
                                        dueTimeMinutes = hourOfDay * 60 + minute
                                    },
                                    currentHour,
                                    currentMin,
                                    false
                                ).show()
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Alarm, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (dueTimeMinutes != null) {
                                    val h = dueTimeMinutes!! / 60
                                    val m = dueTimeMinutes!! % 60
                                    val cal = Calendar.getInstance().apply {
                                        set(Calendar.HOUR_OF_DAY, h)
                                        set(Calendar.MINUTE, m)
                                    }
                                    SimpleDateFormat("h:mm a", Locale.getDefault()).format(cal.time)
                                } else "Set time"
                            )
                        }

                        // Quick Time Chips
                        val timePresets = listOf(
                            "9:00 AM" to 9 * 60,
                            "1:00 PM" to 13 * 60,
                            "6:00 PM" to 18 * 60,
                            "8:00 PM" to 20 * 60
                        )
                        timePresets.forEach { (label, minutes) ->
                            FilterChip(
                                selected = dueTimeMinutes == minutes,
                                onClick = {
                                    dueTimeMinutes = if (dueTimeMinutes == minutes) null else minutes
                                },
                                label = { Text(label, fontSize = 12.sp) }
                            )
                        }

                        if (dueTimeMinutes != null) {
                            TextButton(onClick = { dueTimeMinutes = null }) {
                                Text("Clear Time", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                } else {
                    // When no date is set yet (e.g. from general Add button)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val todayStart = getTodayStart()
                        val tomorrowStart = todayStart + 86400000L
                        val nextWeekStart = todayStart + 7 * 86400000L

                        // Quick Today Chip
                        FilterChip(
                            selected = dueDateMillis == todayStart,
                            onClick = { dueDateMillis = todayStart },
                            label = { Text("Today") },
                            leadingIcon = { Icon(Icons.Default.CalendarToday, null, modifier = Modifier.size(16.dp)) }
                        )

                        // Quick Tomorrow Chip
                        FilterChip(
                            selected = dueDateMillis == tomorrowStart,
                            onClick = { dueDateMillis = tomorrowStart },
                            label = { Text("Tomorrow") }
                        )

                        // Quick Next Week Chip
                        FilterChip(
                            selected = dueDateMillis == nextWeekStart,
                            onClick = { dueDateMillis = nextWeekStart },
                            label = { Text("Next week") }
                        )

                        // Custom Date Picker Button
                        FilledTonalButton(
                            onClick = {
                                val cal = Calendar.getInstance().apply {
                                    if (dueDateMillis != null) timeInMillis = dueDateMillis!!
                                }
                                DatePickerDialog(
                                    context,
                                    { _, year, month, dayOfMonth ->
                                        val selected = Calendar.getInstance().apply {
                                            set(year, month, dayOfMonth, 0, 0, 0)
                                            set(Calendar.MILLISECOND, 0)
                                        }
                                        dueDateMillis = selected.timeInMillis
                                    },
                                    cal.get(Calendar.YEAR),
                                    cal.get(Calendar.MONTH),
                                    cal.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.CalendarToday, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (dueDateMillis != null) {
                                    SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(dueDateMillis!!))
                                } else "Pick date"
                            )
                        }

                        // Time Picker Button
                        FilledTonalButton(
                            onClick = {
                                val currentHour = if (dueTimeMinutes != null) dueTimeMinutes!! / 60 else 9
                                val currentMin = if (dueTimeMinutes != null) dueTimeMinutes!! % 60 else 0
                                TimePickerDialog(
                                    context,
                                    { _, hourOfDay, minute ->
                                        dueTimeMinutes = hourOfDay * 60 + minute
                                    },
                                    currentHour,
                                    currentMin,
                                    false
                                ).show()
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Alarm, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (dueTimeMinutes != null) {
                                    val h = dueTimeMinutes!! / 60
                                    val m = dueTimeMinutes!! % 60
                                    val cal = Calendar.getInstance().apply {
                                        set(Calendar.HOUR_OF_DAY, h)
                                        set(Calendar.MINUTE, m)
                                    }
                                    SimpleDateFormat("h:mm a", Locale.getDefault()).format(cal.time)
                                } else "Set time"
                            )
                        }

                        if (dueDateMillis != null || dueTimeMinutes != null) {
                            TextButton(onClick = {
                                dueDateMillis = null
                                dueTimeMinutes = null
                            }) {
                                Text("Clear", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = { showDetails = !showDetails }) {
                    Text(if (showDetails) "Hide details" else "More details")
                }
                if (showDetails) {
                    // Notes / Description
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes (optional)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_reminder_notes"),
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Priority Selection
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Priority Level",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${priority.emoji} ${priority.subtitle}",
                            style = MaterialTheme.typography.labelSmall,
                            color = when (priority) {
                                Priority.LOW -> PriorityLow
                                Priority.MEDIUM -> PriorityMedium
                                Priority.HIGH -> PriorityHigh
                                Priority.URGENT -> PriorityUrgent
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Priority.values().forEach { prio ->
                            val isSelected = priority == prio
                            val color = when (prio) {
                                Priority.LOW -> PriorityLow
                                Priority.MEDIUM -> PriorityMedium
                                Priority.HIGH -> PriorityHigh
                                Priority.URGENT -> PriorityUrgent
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) color.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) color else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { priority = prio }
                                    .testTag("priority_${prio.name.lowercase()}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = prio.emoji,
                                        fontSize = 18.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = prio.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                        color = if (isSelected) color else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Category Selector
                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        categories.forEach { cat ->
                            val isSelected = selectedCategoryId == cat.id
                            val animatedBgColor by animateColorAsState(
                                targetValue = if (isSelected) cat.composeColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                label = "category_bg_${cat.id}"
                            )
                            val animatedBorderColor by animateColorAsState(
                                targetValue = if (isSelected) cat.composeColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                                label = "category_border_${cat.id}"
                            )

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = animatedBgColor,
                                border = BorderStroke(if (isSelected) 2.dp else 1.dp, animatedBorderColor),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { selectedCategoryId = cat.id }
                                    .testTag("category_chip_${cat.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Circular icon badge with emoji
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) cat.composeColor.copy(alpha = 0.28f) else cat.composeColor.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = cat.getEmoji(),
                                            fontSize = 16.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = cat.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                    if (isSelected) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clip(CircleShape)
                                                .background(cat.composeColor),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Selected",
                                                tint = Color.White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Recurrence / Repeat
                    Text(
                        text = "Repeat",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RepeatOption.values().forEach { option ->
                            FilterChip(
                                selected = repeatOption == option,
                                onClick = { repeatOption = option },
                                label = { Text(option.label) },
                                leadingIcon = if (option != RepeatOption.NONE) {
                                    { Icon(Icons.Default.Repeat, null, modifier = Modifier.size(14.dp)) }
                                } else null
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Checklist / Subtasks
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Subtasks & Checklist (${subtasks.size})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    subtasks.forEachIndexed { index, sub ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${index + 1}.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(20.dp)
                            )
                            Text(
                                text = sub.title,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    subtasks = subtasks.filterIndexed { i, _ -> i != index }
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    // Add new subtask input
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newSubtaskText,
                            onValueChange = { newSubtaskText = it },
                            placeholder = { Text("Add a subtask step...") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (newSubtaskText.isNotBlank()) {
                                    subtasks = subtasks + SubTask(title = newSubtaskText.trim())
                                    newSubtaskText = ""
                                }
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Subtask", tint = MaterialTheme.colorScheme.primary)
                        }
                    }

                    // Personal Sound & Ringtone Picker
                    Spacer(modifier = Modifier.height(16.dp))
                    PersonalSoundPicker(
                        selectedSoundType = soundType,
                        customSoundUri = customSoundUri,
                        customSoundName = customSoundName,
                        onSoundSelected = { selectedType, uri, name ->
                            soundType = selectedType
                            customSoundUri = uri
                            customSoundName = name
                        },
                        title = "Reminder sound"
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                }
            }

            HorizontalDivider()
            Button(
                onClick = {
                    val reminder = (existingReminder ?: Reminder(title = title.trim())).copy(
                        title = title.trim(),
                        notes = notes.trim(),
                        dueDateMillis = dueDateMillis,
                        dueTimeMinutes = dueTimeMinutes,
                        priority = priority,
                        categoryId = selectedCategoryId,
                        repeatOption = repeatOption,
                        isPinned = isPinned,
                        soundType = soundType,
                        customSoundUri = customSoundUri,
                        customSoundName = customSoundName,
                        subtasks = subtasks,
                        snoozedUntilMillis = existingReminder?.snoozedUntilMillis?.takeIf {
                            existingReminder.dueDateMillis == dueDateMillis &&
                                existingReminder.dueTimeMinutes == dueTimeMinutes
                        }
                    )
                    onSave(reminder)
                },
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .heightIn(min = 48.dp)
                    .testTag("btn_save_reminder")
            ) {
                Text("Save reminder")
            }
        }
    }
}

private fun getTodayStart(): Long {
    val cal = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return cal.timeInMillis
}

@Composable
fun OutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(14.dp),
    content: @Composable () -> Unit
) {
    androidx.compose.material3.OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        shape = shape,
        content = { content() }
    )
}
