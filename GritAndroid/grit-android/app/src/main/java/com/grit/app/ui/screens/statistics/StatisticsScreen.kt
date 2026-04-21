package com.grit.app.ui.screens.statistics

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import com.grit.app.domain.model.Habit
import com.grit.app.ui.theme.*
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToAchievements: () -> Unit,
    viewModel: StatisticsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Statistics", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Habit selector
            item {
                HabitSelectorRow(
                    habits = state.habits,
                    selectedId = state.selectedHabitId,
                    onSelect = viewModel::selectHabit
                )
            }

            // Calendar
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Month navigation
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = state.currentMonth.format(
                                    DateTimeFormatter.ofPattern("MMMM yyyy")
                                ),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = viewModel::prevMonth) {
                                Icon(Icons.Default.ChevronLeft, null)
                            }
                            IconButton(onClick = viewModel::nextMonth) {
                                Icon(Icons.Default.ChevronRight, null)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        MonthCalendar(
                            month = state.currentMonth,
                            completionMap = state.completionMap
                        )
                    }
                }
            }

            // Records
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Records",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "Last 30 Days",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                RecordStat(
                                    value = state.currentStreak.toString(),
                                    label = "CURRENT STREAK",
                                    icon = "🔥",
                                    modifier = Modifier.weight(1f)
                                )
                                RecordStat(
                                    value = state.bestStreak.toString(),
                                    label = "BEST STREAK",
                                    icon = "🏅",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(Modifier.height(16.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                            Spacer(Modifier.height(16.dp))
                            Row(modifier = Modifier.fillMaxWidth()) {
                                RecordStat(
                                    value = state.totalCompleted.toString(),
                                    label = "COMPLETED",
                                    icon = "✅",
                                    modifier = Modifier.weight(1f)
                                )
                                RecordStat(
                                    value = "${(state.successRate * 100).toInt()}%",
                                    label = "SUCCESS RATE",
                                    icon = "🏁",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Weekly breakdown
            if (state.weeklyBreakdown.isNotEmpty()) {
                item {
                    Text(
                        "Weekly Breakdown",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(state.weeklyBreakdown) { week ->
                    WeekBreakdownRow(
                        week = week,
                        habits = state.habits.let { h ->
                            if (state.selectedHabitId != null) h.filter { it.id == state.selectedHabitId }
                            else h.take(6)
                        }
                    )
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun HabitSelectorRow(
    habits: List<Habit>,
    selectedId: Long?,
    onSelect: (Long?) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { /* show picker */ }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.CheckBox,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = "Habits",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (selectedId == null) "All Habits"
                else habits.find { it.id == selectedId }?.name ?: "All Habits",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun MonthCalendar(month: YearMonth, completionMap: Map<String, Boolean>) {
    val today = LocalDate.now()
    val firstDay = month.atDay(1)
    val lastDay = month.atEndOfMonth()
    val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    // Day headers - MON through SUN
    val dayHeaders = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
    Row(modifier = Modifier.fillMaxWidth()) {
        dayHeaders.forEach { day ->
            Text(
                text = day,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
        }
    }
    Spacer(Modifier.height(8.dp))

    // Calculate offset - Mon=1, so offset = dayOfWeek - 1 (Mon=0 offset)
    val startOffset = (firstDay.dayOfWeek.value - 1) % 7

    // Build list of cells
    val totalCells = startOffset + lastDay.dayOfMonth
    val rows = (totalCells + 6) / 7

    repeat(rows) { row ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(7) { col ->
                val cellIndex = row * 7 + col
                val dayNum = cellIndex - startOffset + 1
                if (dayNum < 1 || dayNum > lastDay.dayOfMonth) {
                    // Empty cell
                    val emptyDate = if (dayNum < 1) {
                        val prevMonth = month.minusMonths(1)
                        prevMonth.atDay(prevMonth.lengthOfMonth() + dayNum)
                    } else {
                        month.plusMonths(1).atDay(dayNum - lastDay.dayOfMonth)
                    }
                    Box(
                        modifier = Modifier.weight(1f).aspectRatio(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (dayNum < 1) (month.atDay(1).minusDays((startOffset - cellIndex).toLong())).dayOfMonth.toString()
                            else (dayNum - lastDay.dayOfMonth).toString(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                        )
                    }
                } else {
                    val date = month.atDay(dayNum)
                    val dateStr = date.format(fmt)
                    val isCompleted = completionMap[dateStr] == true
                    val isFuture = date.isAfter(today)
                    val isToday = date == today

                    val bgColor = when {
                        isCompleted && !isFuture -> GritPurple
                        isToday -> GritPurple.copy(alpha = 0.3f)
                        else -> Color.Transparent
                    }
                    val borderColor = when {
                        isToday && !isCompleted -> GritPurple
                        else -> Color.Transparent
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(CircleShape)
                            .background(bgColor)
                            .border(
                                width = if (borderColor != Color.Transparent) 2.dp else 0.dp,
                                color = borderColor,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = dayNum.toString(),
                            style = MaterialTheme.typography.bodySmall,
                            color = when {
                                isCompleted -> Color.White
                                isFuture -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                else -> MaterialTheme.colorScheme.onSurface
                            },
                            fontWeight = if (isToday || isCompleted) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun RecordStat(value: String, label: String, icon: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.width(4.dp))
            Text(icon, fontSize = 18.sp)
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
private fun WeekBreakdownRow(week: WeekRow, habits: List<Habit>) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = week.weekLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                val dayLabels = listOf("M","T","W","T","F","S","S")
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    dayLabels.forEach { label ->
                        Text(
                            label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(22.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            habits.take(4).forEach { habit ->
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(habit.icon, fontSize = 14.sp, modifier = Modifier.width(20.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        habit.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                        maxLines = 1
                    )
                    val dayCompletions = week.days
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (0..6).forEach { dayIndex ->
                            val dayCompletion = dayCompletions.getOrNull(dayIndex)
                            val isCompleted = dayCompletion?.habitCompletions?.get(habit.id) == true
                            val isFuture = dayCompletion?.date?.isAfter(LocalDate.now()) == true
                            val habitColor = habit.habitColor

                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isCompleted -> habitColor
                                            isFuture || dayCompletion == null -> MaterialTheme.colorScheme.surfaceVariant
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isCompleted) {
                                    Icon(
                                        Icons.Default.Check,
                                        null,
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                } else if (!isFuture && dayCompletion != null) {
                                    // partial ring
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
