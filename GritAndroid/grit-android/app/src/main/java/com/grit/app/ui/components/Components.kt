package com.grit.app.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.grit.app.domain.model.*
import com.grit.app.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// ─── Circular Progress ───────────────────────────────────────────────────────

@Composable
fun CircularProgressIndicatorCustom(
    progress: Float,
    color: Color,
    trackColor: Color = color.copy(alpha = 0.2f),
    strokeWidth: Dp = 6.dp,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier,
    content: @Composable (BoxScope.() -> Unit)? = null
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "progress"
    )
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = strokeWidth.toPx()
            val diameter = minOf(this.size.width, this.size.height) - stroke
            val topLeft = Offset((this.size.width - diameter) / 2, (this.size.height - diameter) / 2)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
        }
        content?.invoke(this)
    }
}

// ─── Streak Badge ────────────────────────────────────────────────────────────

@Composable
fun StreakBadge(streak: Int, modifier: Modifier = Modifier) {
    if (streak <= 0) return
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text("🔥", fontSize = 12.sp)
        Text(
            text = streak.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = StreakOrange,
            fontWeight = FontWeight.Bold
        )
    }
}

// ─── Week Day Selector ───────────────────────────────────────────────────────

@Composable
fun WeekDateSelector(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val today = LocalDate.now()
    val startOfWeek = selectedDate.minusDays(selectedDate.dayOfWeek.value.toLong() % 7)
    val days = (-3..3).map { today.plusDays(it.toLong()) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        days.forEach { date ->
            val isSelected = date == selectedDate
            val isToday = date == today
            val hasStreak = date.isBefore(today) || date == today
            DayBubble(
                date = date,
                isSelected = isSelected,
                isToday = isToday,
                hasData = hasStreak && date != today,
                onSelected = { onDateSelected(date) }
            )
        }
    }
}

@Composable
fun DayBubble(
    date: LocalDate,
    isSelected: Boolean,
    isToday: Boolean,
    hasData: Boolean,
    onSelected: () -> Unit
) {
    val dayNames = listOf("S", "S", "M", "T", "W", "T", "F")
    val dayName = dayNames.getOrElse(date.dayOfWeek.value % 7) { "?" }
    val bgColor = when {
        isSelected && isToday -> MaterialTheme.colorScheme.primary
        isSelected -> MaterialTheme.colorScheme.primary
        hasData -> MaterialTheme.colorScheme.primary
        else -> Color.Transparent
    }
    val borderColor = when {
        isToday && !isSelected -> MaterialTheme.colorScheme.primary
        else -> Color.Transparent
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onSelected() }
    ) {
        Text(
            text = dayName,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(bgColor)
                .border(
                    width = if (borderColor != Color.Transparent) 2.dp else 0.dp,
                    color = borderColor,
                    shape = CircleShape
                )
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected || hasData) Color.White
                else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// ─── Habit Completion Button ─────────────────────────────────────────────────

@Composable
fun HabitCompletionButton(
    habit: Habit,
    entry: HabitEntry?,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isCompleted = entry?.isCompleted == true
    val progress = when (habit.type) {
        HabitType.COUNT, HabitType.TIMER -> {
            val v = entry?.value ?: 0.0
            (v / habit.targetValue).toFloat().coerceIn(0f, 1f)
        }
        else -> if (isCompleted) 1f else 0f
    }
    val habitColor = habit.habitColor

    when {
        isCompleted -> {
            Box(
                modifier = modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable { onClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Completed",
                    tint = habitColor,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        habit.type == HabitType.COUNT || habit.type == HabitType.TIMER -> {
            CircularProgressIndicatorCustom(
                progress = progress,
                color = habitColor,
                size = 44.dp,
                modifier = modifier.clickable { onClick() }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Increment",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        habit.type == HabitType.NEGATIVE -> {
            Box(
                modifier = modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (isCompleted) habitColor else habitColor.copy(alpha = 0.3f))
                    .clickable { onClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Default.Check else Icons.Default.Close,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        else -> {
            Box(
                modifier = modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
                    .border(2.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                    .clickable { onClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Complete",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ─── Habit Card ──────────────────────────────────────────────────────────────

@Composable
fun HabitCard(
    habitWithEntries: HabitWithEntries,
    onToggle: (HabitWithEntries) -> Unit,
    onLongPress: (HabitWithEntries) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val habit = habitWithEntries.habit
    val entry = habitWithEntries.todayEntry
    val isCompleted = entry?.isCompleted == true
    val habitColor = habit.habitColor

    val bgEnd = if (isCompleted) habitColor.copy(alpha = 0.3f) else habitColor.copy(alpha = 0.0f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(habitColor, bgEnd)
                )
            )
            .combinedClickable(
                onClick = {},
                onLongClick = { onLongPress(habitWithEntries) }
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = habit.icon, fontSize = 20.sp)
            }
            Spacer(Modifier.width(12.dp))
            // Title + subtitle
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = habit.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                val subtitle = buildSubtitle(habit, entry)
                if (subtitle.isNotEmpty()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f),
                        maxLines = 1
                    )
                }
            }
            // Streak
            Column(horizontalAlignment = Alignment.End) {
                if (habitWithEntries.streak > 0) {
                    StreakBadge(habitWithEntries.streak)
                    Spacer(Modifier.height(4.dp))
                }
                HabitCompletionButton(
                    habit = habit,
                    entry = entry,
                    onClick = { onToggle(habitWithEntries) }
                )
            }
        }
    }
}

private fun buildSubtitle(habit: Habit, entry: HabitEntry?): String {
    val freq = when (habit.frequency) {
        HabitFrequency.DAILY -> "Every day"
        HabitFrequency.WEEKLY -> "Every week"
        HabitFrequency.MONTHLY -> "Every month"
        HabitFrequency.CUSTOM -> "Custom"
    }
    return when (habit.type) {
        HabitType.COUNT -> {
            val current = entry?.value?.toInt() ?: 0
            val target = habit.targetValue.toInt()
            "$freq, $current/$target ${habit.targetUnit}"
        }
        HabitType.TIMER -> {
            val currentMin = ((entry?.value ?: 0.0) / 60).toInt()
            val targetMin = (habit.targetValue / 60).toInt()
            "$freq, ${currentMin} minutes/${targetMin} minutes"
        }
        else -> {
            if (habit.targetUnit.isNotEmpty()) "$freq, ${habit.targetValue} ${habit.targetUnit}"
            else freq
        }
    }
}

// ─── Group Header ────────────────────────────────────────────────────────────

@Composable
fun GroupHeader(
    group: HabitGroup,
    completionRate: Float,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onToggleExpand() }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = group.icon, fontSize = 18.sp)
        Spacer(Modifier.width(8.dp))
        Text(
            text = group.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        CircularProgressIndicatorCustom(
            progress = completionRate,
            color = if (completionRate >= 1f) CompletedGreen else MaterialTheme.colorScheme.primary,
            size = 32.dp,
            strokeWidth = 3.dp
        ) {
            Icon(
                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

// ─── Empty State ─────────────────────────────────────────────────────────────

@Composable
fun EmptyHabitsPlaceholder(onAddHabit: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("✨", fontSize = 48.sp)
        Spacer(Modifier.height(16.dp))
        Text(
            text = "No habits yet",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Start building your routine by adding your first habit",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onAddHabit) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Add Habit")
        }
    }
}
