package com.grit.app.data.repository

import com.grit.app.data.local.dao.*
import com.grit.app.data.local.entity.*
import com.grit.app.domain.model.*
import kotlinx.coroutines.flow.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

interface HabitRepository {
    fun getAllGroups(): Flow<List<HabitGroup>>
    fun getAllHabits(): Flow<List<Habit>>
    fun getHabitsWithTodayEntries(): Flow<List<HabitWithEntries>>
    suspend fun getHabitById(id: Long): Habit?
    suspend fun insertHabit(habit: Habit): Long
    suspend fun updateHabit(habit: Habit)
    suspend fun deleteHabit(id: Long)
    suspend fun archiveHabit(id: Long)
    suspend fun insertGroup(group: HabitGroup): Long
    suspend fun updateGroup(group: HabitGroup)
    suspend fun deleteGroup(id: Long)
    suspend fun toggleHabitCompletion(habitId: Long, date: String, value: Double = 1.0)
    suspend fun setHabitValue(habitId: Long, date: String, value: Double)
    fun getEntriesForHabit(habitId: Long): Flow<List<HabitEntry>>
    fun getEntriesInRange(habitId: Long, start: String, end: String): Flow<List<HabitEntry>>
    suspend fun calculateStreak(habitId: Long): Int
    suspend fun calculateBestStreak(habitId: Long): Int
    suspend fun getStatistics(habitId: Long?, startDate: String, endDate: String): Statistics
}

@Singleton
class HabitRepositoryImpl @Inject constructor(
    private val groupDao: HabitGroupDao,
    private val habitDao: HabitDao,
    private val entryDao: HabitEntryDao
) : HabitRepository {

    private val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    override fun getAllGroups(): Flow<List<HabitGroup>> =
        groupDao.getAllGroups().map { list -> list.map { it.toDomain() } }

    override fun getAllHabits(): Flow<List<Habit>> =
        habitDao.getAllActiveHabits().map { list -> list.map { it.toDomain() } }

    override fun getHabitsWithTodayEntries(): Flow<List<HabitWithEntries>> {
        val today = LocalDate.now().format(fmt)
        return combine(
            habitDao.getAllActiveHabits(),
            entryDao.getEntriesForDate(today)
        ) { habits, entries ->
            habits.map { habitEntity ->
                val habit = habitEntity.toDomain()
                val todayEntry = entries.find { it.habitId == habit.id }?.toDomain()
                HabitWithEntries(
                    habit = habit,
                    todayEntry = todayEntry,
                    streak = 0, // calculated separately
                    completionRate = 0.0
                )
            }
        }
    }

    override suspend fun getHabitById(id: Long): Habit? = habitDao.getHabitById(id)?.toDomain()

    override suspend fun insertHabit(habit: Habit): Long =
        habitDao.insertHabit(HabitEntity.fromDomain(habit))

    override suspend fun updateHabit(habit: Habit) =
        habitDao.updateHabit(HabitEntity.fromDomain(habit))

    override suspend fun deleteHabit(id: Long) = habitDao.deleteHabitById(id)

    override suspend fun archiveHabit(id: Long) = habitDao.archiveHabit(id)

    override suspend fun insertGroup(group: HabitGroup): Long =
        groupDao.insertGroup(HabitGroupEntity.fromDomain(group))

    override suspend fun updateGroup(group: HabitGroup) =
        groupDao.updateGroup(HabitGroupEntity.fromDomain(group))

    override suspend fun deleteGroup(id: Long) = groupDao.deleteGroupById(id)

    override suspend fun toggleHabitCompletion(habitId: Long, date: String, value: Double) {
        val existing = entryDao.getEntryForDate(habitId, date)
        if (existing == null) {
            entryDao.insertEntry(
                HabitEntryEntity(
                    habitId = habitId,
                    date = date,
                    value = value,
                    isCompleted = true,
                    completedAt = System.currentTimeMillis()
                )
            )
        } else {
            entryDao.updateEntry(
                existing.copy(
                    isCompleted = !existing.isCompleted,
                    value = if (!existing.isCompleted) value else 0.0,
                    completedAt = System.currentTimeMillis()
                )
            )
        }
    }

    override suspend fun setHabitValue(habitId: Long, date: String, value: Double) {
        val habit = habitDao.getHabitById(habitId) ?: return
        val isCompleted = value >= habit.targetValue
        val existing = entryDao.getEntryForDate(habitId, date)
        if (existing == null) {
            entryDao.insertEntry(
                HabitEntryEntity(
                    habitId = habitId,
                    date = date,
                    value = value,
                    isCompleted = isCompleted,
                    completedAt = System.currentTimeMillis()
                )
            )
        } else {
            entryDao.updateEntry(existing.copy(value = value, isCompleted = isCompleted))
        }
    }

    override fun getEntriesForHabit(habitId: Long): Flow<List<HabitEntry>> =
        entryDao.getEntriesForHabit(habitId).map { list -> list.map { it.toDomain() } }

    override fun getEntriesInRange(habitId: Long, start: String, end: String): Flow<List<HabitEntry>> =
        entryDao.getEntriesInRange(habitId, start, end).map { list -> list.map { it.toDomain() } }

    override suspend fun calculateStreak(habitId: Long): Int {
        val entries = entryDao.getCompletedEntries(habitId)
        if (entries.isEmpty()) return 0
        val dates = entries.map { LocalDate.parse(it.date, fmt) }.sortedDescending()
        var streak = 0
        var current = LocalDate.now()
        for (date in dates) {
            if (date == current || date == current.minusDays(1)) {
                streak++
                current = date
            } else break
        }
        return streak
    }

    override suspend fun calculateBestStreak(habitId: Long): Int {
        val entries = entryDao.getCompletedEntries(habitId)
        if (entries.isEmpty()) return 0
        val dates = entries.map { LocalDate.parse(it.date, fmt) }.sorted()
        var best = 0
        var current = 0
        var prev: LocalDate? = null
        for (date in dates) {
            current = if (prev == null || date == prev!!.plusDays(1)) current + 1 else 1
            if (current > best) best = current
            prev = date
        }
        return best
    }

    override suspend fun getStatistics(habitId: Long?, startDate: String, endDate: String): Statistics {
        // Simplified statistics calculation
        val start = LocalDate.parse(startDate, fmt)
        val end = LocalDate.parse(endDate, fmt)
        val totalDays = (end.toEpochDay() - start.toEpochDay() + 1).toInt()

        if (habitId != null) {
            val entries = entryDao.getCompletedEntries(habitId)
            val completedInRange = entries.count {
                val d = LocalDate.parse(it.date, fmt)
                !d.isBefore(start) && !d.isAfter(end)
            }
            val history = entries
                .filter {
                    val d = LocalDate.parse(it.date, fmt)
                    !d.isBefore(start) && !d.isAfter(end)
                }
                .associate { it.date to it.isCompleted }
            return Statistics(
                currentStreak = calculateStreak(habitId),
                bestStreak = calculateBestStreak(habitId),
                totalCompleted = completedInRange,
                successRate = if (totalDays > 0) completedInRange.toDouble() / totalDays else 0.0,
                completionHistory = history
            )
        }
        return Statistics(0, 0, 0, 0.0, emptyMap())
    }
}
