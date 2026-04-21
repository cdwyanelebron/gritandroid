package com.grit.app.data.local.entity

import androidx.room.*
import com.grit.app.domain.model.*
import com.grit.app.ui.theme.GritPurple

@Entity(tableName = "habit_groups")
data class HabitGroupEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val icon: String = "☀️",
    val template: String = GroupTemplate.CUSTOM.name,
    val sortOrder: Int = 0
) {
    fun toDomain() = HabitGroup(
        id = id,
        name = name,
        icon = icon,
        template = GroupTemplate.valueOf(template),
        sortOrder = sortOrder
    )

    companion object {
        fun fromDomain(g: HabitGroup) = HabitGroupEntity(
            id = g.id,
            name = g.name,
            icon = g.icon,
            template = g.template.name,
            sortOrder = g.sortOrder
        )
    }
}

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val groupId: Long? = null,
    val name: String,
    val description: String = "",
    val icon: String = "⭐",
    val color: Long = GritPurple.value.toLong(),
    val type: String = HabitType.YES_NO.name,
    val frequency: String = HabitFrequency.DAILY.name,
    val targetValue: Double = 1.0,
    val targetUnit: String = "",
    val sortOrder: Int = 0,
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val reminderEnabled: Boolean = false,
    val reminderTime: String = "08:00",
    val weekDays: String = "1,2,3,4,5,6,7"
) {
    fun toDomain() = Habit(
        id = id,
        groupId = groupId,
        name = name,
        description = description,
        icon = icon,
        color = color,
        type = HabitType.valueOf(type),
        frequency = HabitFrequency.valueOf(frequency),
        targetValue = targetValue,
        targetUnit = targetUnit,
        sortOrder = sortOrder,
        isArchived = isArchived,
        createdAt = createdAt,
        reminderEnabled = reminderEnabled,
        reminderTime = reminderTime,
        weekDays = weekDays.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    )

    companion object {
        fun fromDomain(h: Habit) = HabitEntity(
            id = h.id,
            groupId = h.groupId,
            name = h.name,
            description = h.description,
            icon = h.icon,
            color = h.color,
            type = h.type.name,
            frequency = h.frequency.name,
            targetValue = h.targetValue,
            targetUnit = h.targetUnit,
            sortOrder = h.sortOrder,
            isArchived = h.isArchived,
            createdAt = h.createdAt,
            reminderEnabled = h.reminderEnabled,
            reminderTime = h.reminderTime,
            weekDays = h.weekDays.joinToString(",")
        )
    }
}

@Entity(tableName = "habit_entries", indices = [Index(value = ["habitId", "date"], unique = true)])
data class HabitEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val date: String,
    val value: Double = 0.0,
    val isCompleted: Boolean = false,
    val note: String = "",
    val completedAt: Long = System.currentTimeMillis()
) {
    fun toDomain() = HabitEntry(
        id = id,
        habitId = habitId,
        date = date,
        value = value,
        isCompleted = isCompleted,
        note = note,
        completedAt = completedAt
    )

    companion object {
        fun fromDomain(e: HabitEntry) = HabitEntryEntity(
            id = e.id,
            habitId = e.habitId,
            date = e.date,
            value = e.value,
            isCompleted = e.isCompleted,
            note = e.note,
            completedAt = e.completedAt
        )
    }
}
