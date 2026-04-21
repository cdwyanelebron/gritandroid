package com.grit.app.domain.model

import androidx.compose.ui.graphics.Color
import com.grit.app.ui.theme.*

enum class HabitFrequency { DAILY, WEEKLY, MONTHLY, CUSTOM }
enum class HabitType { YES_NO, COUNT, TIMER, NEGATIVE }
enum class GroupTemplate {
    MORNING, AFTERNOON, EVENING, NIGHT,
    HEALTH, DAILY, SCHOOL, FITNESS, CUSTOM
}

data class HabitGroup(
    val id: Long = 0,
    val name: String,
    val icon: String = "☀️",
    val template: GroupTemplate = GroupTemplate.CUSTOM,
    val sortOrder: Int = 0
)

data class Habit(
    val id: Long = 0,
    val groupId: Long? = null,
    val name: String,
    val description: String = "",
    val icon: String = "⭐",
    val color: Long = GritPurple.value.toLong(),
    val type: HabitType = HabitType.YES_NO,
    val frequency: HabitFrequency = HabitFrequency.DAILY,
    val targetValue: Double = 1.0,
    val targetUnit: String = "",
    val sortOrder: Int = 0,
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val reminderEnabled: Boolean = false,
    val reminderTime: String = "08:00",
    val weekDays: Set<Int> = setOf(1, 2, 3, 4, 5, 6, 7)
) {
    val habitColor: Color get() = Color(color.toULong())
}

data class HabitEntry(
    val id: Long = 0,
    val habitId: Long,
    val date: String, // yyyy-MM-dd
    val value: Double = 0.0,
    val isCompleted: Boolean = false,
    val note: String = "",
    val completedAt: Long = System.currentTimeMillis()
)

data class HabitWithEntries(
    val habit: Habit,
    val todayEntry: HabitEntry?,
    val streak: Int,
    val completionRate: Double
)

data class Statistics(
    val currentStreak: Int,
    val bestStreak: Int,
    val totalCompleted: Int,
    val successRate: Double,
    val completionHistory: Map<String, Boolean>
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    val isUnlocked: Boolean,
    val category: AchievementCategory
)

enum class AchievementCategory { STREAK, GOALS, COMPLETION }
