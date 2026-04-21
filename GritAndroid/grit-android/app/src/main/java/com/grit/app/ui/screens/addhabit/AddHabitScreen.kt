package com.grit.app.ui.screens.addhabit

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import com.grit.app.domain.model.*
import com.grit.app.ui.theme.*

private val HABIT_ICONS = listOf(
    "⭐","🎯","💪","🏃","🧘","📚","💧","🍎","😴","🎵",
    "✍️","🎨","💊","🧹","🌱","☕","🚿","⚡","🏋️","🤸",
    "🧠","💡","🔥","❤️","🎭","🎮","🌍","🚴","🏊","🍵",
    "📝","🌙","☀️","🍽️","🧘","🏔️","🎸","🎤","📸","🛡️"
)

private val HABIT_COLORS = listOf(
    HabitMagenta, HabitCyan, HabitBlue, HabitGreen, HabitRed,
    HabitOrange, HabitPurple, HabitTeal, HabitIndigo, HabitAmber,
    GritPurple, StreakOrange, Color(0xFFE91E63), Color(0xFF00BFA5),
    Color(0xFF1565C0), Color(0xFF2E7D32), Color(0xFFBF360C), Color(0xFF4527A0)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddHabitScreen(
    habitId: Long?,
    defaultGroupId: Long?,
    onNavigateBack: () -> Unit,
    viewModel: AddHabitViewModel = hiltViewModel()
) {
    LaunchedEffect(habitId, defaultGroupId) {
        viewModel.init(habitId, defaultGroupId)
    }

    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.savedSuccessfully) {
        if (state.savedSuccessfully) onNavigateBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (habitId != null) "Edit Habit" else "Add Habit",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                },
                actions = {
                    TextButton(
                        onClick = viewModel::save,
                        enabled = !state.isSaving
                    ) {
                        if (state.isSaving) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Text("Save", fontWeight = FontWeight.Bold)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Preview card
            HabitPreviewCard(
                name = state.name.ifEmpty { "Habit Name" },
                icon = state.icon,
                color = Color(state.color.toULong()),
                type = state.type,
                targetValue = state.targetValue,
                targetUnit = state.targetUnit
            )

            // Appearance section
            SectionCard(title = "Appearance") {
                // Icon + Color row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Icon picker
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(state.color.toULong()).copy(alpha = 0.2f),
                        modifier = Modifier
                            .size(64.dp)
                            .clickable { viewModel.showIconPicker() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(state.icon, fontSize = 28.sp)
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Name",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = state.name,
                            onValueChange = viewModel::onNameChange,
                            placeholder = { Text("Habit name") },
                            isError = state.nameError != null,
                            supportingText = state.nameError?.let { { Text(it) } },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(state.color.toULong()),
                                focusedLabelColor = Color(state.color.toULong())
                            )
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Color picker row
                Text(
                    "Color",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                LazyHorizontalColorRow(
                    colors = HABIT_COLORS,
                    selectedColor = Color(state.color.toULong()),
                    onColorSelected = { viewModel.onColorChange(it.value.toLong()) }
                )

                Spacer(Modifier.height(8.dp))

                // Description
                OutlinedTextField(
                    value = state.description,
                    onValueChange = viewModel::onDescriptionChange,
                    label = { Text("Description (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )
            }

            // Type section
            SectionCard(title = "Type") {
                HabitTypeSelector(
                    selected = state.type,
                    onSelected = viewModel::onTypeChange
                )
                if (state.type == HabitType.COUNT || state.type == HabitType.TIMER) {
                    Spacer(Modifier.height(12.dp))
                    TargetValueRow(
                        type = state.type,
                        value = state.targetValue,
                        unit = state.targetUnit,
                        onValueChange = viewModel::onTargetValueChange,
                        onUnitChange = viewModel::onTargetUnitChange
                    )
                }
            }

            // Frequency section
            SectionCard(title = "Frequency") {
                FrequencySelector(
                    selected = state.frequency,
                    onSelected = viewModel::onFrequencyChange
                )
                if (state.frequency == HabitFrequency.WEEKLY || state.frequency == HabitFrequency.CUSTOM) {
                    Spacer(Modifier.height(12.dp))
                    WeekDayPicker(
                        selectedDays = state.weekDays,
                        onToggle = viewModel::onWeekDayToggle,
                        accentColor = Color(state.color.toULong())
                    )
                }
            }

            // Group section
            if (state.groups.isNotEmpty()) {
                SectionCard(title = "Group") {
                    GroupSelector(
                        groups = state.groups,
                        selectedGroupId = state.groupId,
                        onSelected = viewModel::onGroupChange
                    )
                }
            }

            // Reminder section
            SectionCard(title = "Reminder") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Enable reminder", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Get notified to complete this habit",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = state.reminderEnabled,
                        onCheckedChange = { viewModel.onReminderToggle() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(state.color.toULong())
                        )
                    )
                }
                if (state.reminderEnabled) {
                    Spacer(Modifier.height(8.dp))
                    ReminderTimePicker(
                        time = state.reminderTime,
                        onTimeChange = viewModel::onReminderTimeChange,
                        accentColor = Color(state.color.toULong())
                    )
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }

    // Icon picker sheet
    if (state.showIconPicker) {
        IconPickerSheet(
            selectedIcon = state.icon,
            onIconSelected = viewModel::onIconChange,
            onDismiss = viewModel::hideIconPicker
        )
    }
}

@Composable
private fun HabitPreviewCard(
    name: String, icon: String, color: Color,
    type: HabitType, targetValue: Double, targetUnit: String
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = color,
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) { Text(icon, fontSize = 20.sp) }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(name, style = MaterialTheme.typography.titleMedium,
                    color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(
                    when (type) {
                        HabitType.COUNT -> "Every day, 0/${targetValue.toInt()} $targetUnit"
                        HabitType.TIMER -> "Every day, 0/${(targetValue/60).toInt()} minutes"
                        else -> "Every day"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(16.dp), content = content)
        }
    }
}

@Composable
private fun LazyHorizontalColorRow(
    colors: List<Color>,
    selectedColor: Color,
    onColorSelected: (Color) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.horizontalScroll(rememberScrollState())
    ) {
        colors.forEach { color ->
            val isSelected = color == selectedColor
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(
                        width = if (isSelected) 3.dp else 0.dp,
                        color = if (isSelected) Color.White else Color.Transparent,
                        shape = CircleShape
                    )
                    .clickable { onColorSelected(color) }
            ) {
                if (isSelected) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.align(Alignment.Center).size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HabitTypeSelector(selected: HabitType, onSelected: (HabitType) -> Unit) {
    val types = listOf(
        HabitType.YES_NO to ("✅" to "Yes / No"),
        HabitType.COUNT to ("🔢" to "Count"),
        HabitType.TIMER to ("⏱️" to "Timer"),
        HabitType.NEGATIVE to ("🚫" to "Negative")
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        types.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (type, pair) ->
                    val (icon, label) = pair
                    val isSelected = selected == type
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelected(type) }
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(icon, fontSize = 22.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TargetValueRow(
    type: HabitType, value: Double, unit: String,
    onValueChange: (Double) -> Unit, onUnitChange: (String) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = if (type == HabitType.TIMER) (value / 60).toInt().toString()
            else value.toInt().toString(),
            onValueChange = { str ->
                str.toDoubleOrNull()?.let { v ->
                    onValueChange(if (type == HabitType.TIMER) v * 60 else v)
                }
            },
            label = { Text(if (type == HabitType.TIMER) "Minutes" else "Target") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
            singleLine = true
        )
        if (type == HabitType.COUNT) {
            OutlinedTextField(
                value = unit,
                onValueChange = onUnitChange,
                label = { Text("Unit") },
                placeholder = { Text("e.g. cups") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }
    }
}

@Composable
private fun FrequencySelector(selected: HabitFrequency, onSelected: (HabitFrequency) -> Unit) {
    val freqs = listOf(
        HabitFrequency.DAILY to "Daily",
        HabitFrequency.WEEKLY to "Weekly",
        HabitFrequency.MONTHLY to "Monthly",
        HabitFrequency.CUSTOM to "Custom"
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        freqs.forEach { (freq, label) ->
            val isSelected = selected == freq
            FilterChip(
                selected = isSelected,
                onClick = { onSelected(freq) },
                label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun WeekDayPicker(
    selectedDays: Set<Int>, onToggle: (Int) -> Unit, accentColor: Color
) {
    val dayLabels = listOf("M", "T", "W", "T", "F", "S", "S")
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        dayLabels.forEachIndexed { index, label ->
            val day = index + 1
            val isSelected = day in selectedDays
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) accentColor else MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { onToggle(day) }
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun GroupSelector(
    groups: List<HabitGroup>, selectedGroupId: Long?, onSelected: (Long?) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (selectedGroupId == null) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant
                )
                .clickable { onSelected(null) }
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("📋", fontSize = 18.sp)
            Spacer(Modifier.width(8.dp))
            Text(
                "No group",
                style = MaterialTheme.typography.bodyMedium,
                color = if (selectedGroupId == null) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurface
            )
            if (selectedGroupId == null) {
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.Check, null, tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp))
            }
        }
        groups.forEach { group ->
            val isSelected = selectedGroupId == group.id
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                    .clickable { onSelected(group.id) }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(group.icon, fontSize = 18.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    group.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurface
                )
                if (isSelected) {
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Default.Check, null, tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun ReminderTimePicker(time: String, onTimeChange: (String) -> Unit, accentColor: Color) {
    val parts = time.split(":").map { it.toIntOrNull() ?: 0 }
    var hour by remember(time) { mutableStateOf(parts.getOrElse(0) { 8 }) }
    var minute by remember(time) { mutableStateOf(parts.getOrElse(1) { 0 }) }

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Default.Alarm, null, tint = accentColor)
        OutlinedTextField(
            value = "%02d".format(hour),
            onValueChange = { str ->
                str.toIntOrNull()?.coerceIn(0, 23)?.let {
                    hour = it
                    onTimeChange("%02d:%02d".format(it, minute))
                }
            },
            label = { Text("Hour") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
            singleLine = true
        )
        Text(":", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(
            value = "%02d".format(minute),
            onValueChange = { str ->
                str.toIntOrNull()?.coerceIn(0, 59)?.let {
                    minute = it
                    onTimeChange("%02d:%02d".format(hour, it))
                }
            },
            label = { Text("Minute") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
            singleLine = true
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IconPickerSheet(
    selectedIcon: String, onIconSelected: (String) -> Unit, onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Text(
            "Choose Icon",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(6),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.height(300.dp)
        ) {
            items(HABIT_ICONS) { icon ->
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (icon == selectedIcon) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .clickable { onIconSelected(icon) }
                ) {
                    Text(icon, fontSize = 24.sp)
                }
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}
