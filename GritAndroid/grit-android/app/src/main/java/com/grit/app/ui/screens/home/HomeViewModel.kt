package com.grit.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grit.app.data.repository.HabitRepository
import com.grit.app.domain.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class HomeUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val habitsWithEntries: List<HabitWithEntries> = emptyList(),
    val groups: List<HabitGroup> = emptyList(),
    val expandedGroups: Set<Long> = emptySet(),
    val isLoading: Boolean = true,
    val streakMap: Map<Long, Int> = emptyMap(),
    val showDeleteDialog: HabitWithEntries? = null,
    val overallProgress: Float = 0f
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repo: HabitRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    private val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val selectedDate = MutableStateFlow(LocalDate.now())

    init {
        observeHabits()
        observeGroups()
    }

    private fun observeHabits() {
        viewModelScope.launch {
            combine(
                repo.getHabitsWithTodayEntries(),
                selectedDate
            ) { habits, date ->
                habits to date
            }.collect { (habits, _) ->
                val streakMap = mutableMapOf<Long, Int>()
                habits.forEach { hw ->
                    streakMap[hw.habit.id] = repo.calculateStreak(hw.habit.id)
                }
                val withStreaks = habits.map { hw ->
                    hw.copy(streak = streakMap[hw.habit.id] ?: 0)
                }
                val completed = withStreaks.count { it.todayEntry?.isCompleted == true }
                val total = withStreaks.size
                _state.update {
                    it.copy(
                        habitsWithEntries = withStreaks,
                        isLoading = false,
                        streakMap = streakMap,
                        overallProgress = if (total > 0) completed.toFloat() / total else 0f,
                        expandedGroups = if (it.expandedGroups.isEmpty())
                            _state.value.groups.map { g -> g.id }.toSet()
                        else it.expandedGroups
                    )
                }
            }
        }
    }

    private fun observeGroups() {
        viewModelScope.launch {
            repo.getAllGroups().collect { groups ->
                _state.update {
                    it.copy(
                        groups = groups,
                        expandedGroups = groups.map { g -> g.id }.toSet()
                    )
                }
            }
        }
    }

    fun onDateSelected(date: LocalDate) {
        selectedDate.value = date
        _state.update { it.copy(selectedDate = date) }
    }

    fun toggleHabit(habitWithEntries: HabitWithEntries) {
        viewModelScope.launch {
            val date = _state.value.selectedDate.format(fmt)
            repo.toggleHabitCompletion(habitWithEntries.habit.id, date)
        }
    }

    fun toggleGroupExpanded(groupId: Long) {
        _state.update {
            val current = it.expandedGroups.toMutableSet()
            if (groupId in current) current.remove(groupId) else current.add(groupId)
            it.copy(expandedGroups = current)
        }
    }

    fun showDeleteDialog(habitWithEntries: HabitWithEntries) {
        _state.update { it.copy(showDeleteDialog = habitWithEntries) }
    }

    fun dismissDeleteDialog() {
        _state.update { it.copy(showDeleteDialog = null) }
    }

    fun deleteHabit(id: Long) {
        viewModelScope.launch {
            repo.deleteHabit(id)
            _state.update { it.copy(showDeleteDialog = null) }
        }
    }

    fun archiveHabit(id: Long) {
        viewModelScope.launch {
            repo.archiveHabit(id)
            _state.update { it.copy(showDeleteDialog = null) }
        }
    }
}
