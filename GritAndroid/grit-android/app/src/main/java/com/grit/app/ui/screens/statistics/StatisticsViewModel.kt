package com.grit.app.ui.screens.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grit.app.data.repository.HabitRepository
import com.grit.app.domain.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class StatisticsUiState(
    val selectedHabitId: Long? = null,
    val habits: List<Habit> = emptyList(),
    val currentMonth: YearMonth = YearMonth.now(),
    val completionMap: Map<String, Boolean> = emptyMap(),
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val totalCompleted: Int = 0,
    val successRate: Double = 0.0,
    val weeklyBreakdown: List<WeekRow> = emptyList(),
    val isLoading: Boolean = true
)

data class WeekRow(
    val weekLabel: String,
    val days: List<DayCompletion>
)

data class DayCompletion(
    val date: LocalDate,
    val habitCompletions: Map<Long, Boolean>
)

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val repo: HabitRepository
) : ViewModel() {

    private val _state = MutableStateFlow(StatisticsUiState())
    val state: StateFlow<StatisticsUiState> = _state.asStateFlow()

    private val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    init {
        viewModelScope.launch {
            repo.getAllHabits().collect { habits ->
                _state.update { it.copy(habits = habits) }
                if (habits.isNotEmpty()) {
                    loadStatistics(null)
                }
            }
        }
    }

    fun selectHabit(habitId: Long?) {
        _state.update { it.copy(selectedHabitId = habitId) }
        loadStatistics(habitId)
    }

    fun prevMonth() {
        val newMonth = _state.value.currentMonth.minusMonths(1)
        _state.update { it.copy(currentMonth = newMonth) }
        loadStatistics(_state.value.selectedHabitId)
    }

    fun nextMonth() {
        val now = YearMonth.now()
        val newMonth = _state.value.currentMonth.plusMonths(1)
        if (newMonth <= now) {
            _state.update { it.copy(currentMonth = newMonth) }
            loadStatistics(_state.value.selectedHabitId)
        }
    }

    private fun loadStatistics(habitId: Long?) {
        viewModelScope.launch {
            val month = _state.value.currentMonth
            val startDate = month.atDay(1).format(fmt)
            val endDate = month.atEndOfMonth().format(fmt)

            // Build completion map for calendar
            val completionMap = mutableMapOf<String, Boolean>()
            val habits = _state.value.habits

            if (habitId != null) {
                repo.getEntriesInRange(habitId, startDate, endDate)
                    .first()
                    .forEach { entry -> completionMap[entry.date] = entry.isCompleted }
            } else {
                // All habits - a day is complete if all habits are done
                habits.forEach { habit ->
                    repo.getEntriesInRange(habit.id, startDate, endDate)
                        .first()
                        .forEach { entry ->
                            val existing = completionMap[entry.date]
                            completionMap[entry.date] = (existing ?: true) && entry.isCompleted
                        }
                }
            }

            val stats = repo.getStatistics(habitId, startDate, endDate)
            val weeklyBreakdown = buildWeeklyBreakdown(month, habits, habitId)

            _state.update {
                it.copy(
                    completionMap = completionMap,
                    currentStreak = stats.currentStreak,
                    bestStreak = stats.bestStreak,
                    totalCompleted = stats.totalCompleted,
                    successRate = stats.successRate,
                    weeklyBreakdown = weeklyBreakdown,
                    isLoading = false
                )
            }
        }
    }

    private suspend fun buildWeeklyBreakdown(
        month: YearMonth,
        habits: List<Habit>,
        selectedHabitId: Long?
    ): List<WeekRow> {
        val startDate = month.atDay(1).format(fmt)
        val endDate = month.atEndOfMonth().format(fmt)

        val allEntries = mutableMapOf<Long, Map<String, Boolean>>()
        val relevantHabits = if (selectedHabitId != null) habits.filter { it.id == selectedHabitId }
        else habits.take(6)

        relevantHabits.forEach { habit ->
            val entries = repo.getEntriesInRange(habit.id, startDate, endDate).first()
            allEntries[habit.id] = entries.associate { it.date to it.isCompleted }
        }

        val weeks = mutableListOf<WeekRow>()
        var current = month.atDay(1)
        val end = month.atEndOfMonth()

        while (!current.isAfter(end)) {
            val weekStart = current
            val weekEnd = minOf(current.plusDays(6), end)
            val days = mutableListOf<DayCompletion>()

            var d = weekStart
            while (!d.isAfter(weekEnd)) {
                val dateStr = d.format(fmt)
                val completions = relevantHabits.associate { habit ->
                    habit.id to (allEntries[habit.id]?.get(dateStr) ?: false)
                }
                days.add(DayCompletion(d, completions))
                d = d.plusDays(1)
            }

            val label = "${weekStart.dayOfMonth}–${weekEnd.dayOfMonth}"
            weeks.add(WeekRow(label, days))
            current = weekEnd.plusDays(1)
        }
        return weeks
    }
}
