package com.grit.app.ui.screens.addhabit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grit.app.data.repository.HabitRepository
import com.grit.app.domain.model.*
import com.grit.app.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddHabitUiState(
    val habitId: Long? = null,
    val name: String = "",
    val description: String = "",
    val icon: String = "⭐",
    val color: Long = GritPurple.value.toLong(),
    val type: HabitType = HabitType.YES_NO,
    val frequency: HabitFrequency = HabitFrequency.DAILY,
    val targetValue: Double = 1.0,
    val targetUnit: String = "",
    val groupId: Long? = null,
    val reminderEnabled: Boolean = false,
    val reminderTime: String = "08:00",
    val weekDays: Set<Int> = setOf(1, 2, 3, 4, 5, 6, 7),
    val groups: List<HabitGroup> = emptyList(),
    val isSaving: Boolean = false,
    val savedSuccessfully: Boolean = false,
    val nameError: String? = null,
    val showIconPicker: Boolean = false,
    val showColorPicker: Boolean = false
)

@HiltViewModel
class AddHabitViewModel @Inject constructor(
    private val repo: HabitRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AddHabitUiState())
    val state: StateFlow<AddHabitUiState> = _state.asStateFlow()

    fun init(habitId: Long?, defaultGroupId: Long?) {
        viewModelScope.launch {
            repo.getAllGroups().collect { groups ->
                _state.update { it.copy(groups = groups) }
            }
        }
        if (habitId != null) {
            viewModelScope.launch {
                val habit = repo.getHabitById(habitId) ?: return@launch
                _state.update {
                    it.copy(
                        habitId = habitId,
                        name = habit.name,
                        description = habit.description,
                        icon = habit.icon,
                        color = habit.color,
                        type = habit.type,
                        frequency = habit.frequency,
                        targetValue = habit.targetValue,
                        targetUnit = habit.targetUnit,
                        groupId = habit.groupId,
                        reminderEnabled = habit.reminderEnabled,
                        reminderTime = habit.reminderTime,
                        weekDays = habit.weekDays
                    )
                }
            }
        } else {
            _state.update { it.copy(groupId = defaultGroupId) }
        }
    }

    fun onNameChange(name: String) = _state.update { it.copy(name = name, nameError = null) }
    fun onDescriptionChange(d: String) = _state.update { it.copy(description = d) }
    fun onIconChange(icon: String) = _state.update { it.copy(icon = icon, showIconPicker = false) }
    fun onColorChange(color: Long) = _state.update { it.copy(color = color, showColorPicker = false) }
    fun onTypeChange(type: HabitType) = _state.update { it.copy(type = type) }
    fun onFrequencyChange(freq: HabitFrequency) = _state.update { it.copy(frequency = freq) }
    fun onTargetValueChange(v: Double) = _state.update { it.copy(targetValue = v) }
    fun onTargetUnitChange(u: String) = _state.update { it.copy(targetUnit = u) }
    fun onGroupChange(groupId: Long?) = _state.update { it.copy(groupId = groupId) }
    fun onReminderToggle() = _state.update { it.copy(reminderEnabled = !it.reminderEnabled) }
    fun onReminderTimeChange(t: String) = _state.update { it.copy(reminderTime = t) }
    fun onWeekDayToggle(day: Int) = _state.update {
        val days = it.weekDays.toMutableSet()
        if (day in days) days.remove(day) else days.add(day)
        it.copy(weekDays = days)
    }
    fun showIconPicker() = _state.update { it.copy(showIconPicker = true) }
    fun hideIconPicker() = _state.update { it.copy(showIconPicker = false) }
    fun showColorPicker() = _state.update { it.copy(showColorPicker = true) }
    fun hideColorPicker() = _state.update { it.copy(showColorPicker = false) }

    fun save() {
        val s = _state.value
        if (s.name.isBlank()) {
            _state.update { it.copy(nameError = "Name is required") }
            return
        }
        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val habit = Habit(
                id = s.habitId ?: 0,
                name = s.name.trim(),
                description = s.description.trim(),
                icon = s.icon,
                color = s.color,
                type = s.type,
                frequency = s.frequency,
                targetValue = s.targetValue,
                targetUnit = s.targetUnit,
                groupId = s.groupId,
                reminderEnabled = s.reminderEnabled,
                reminderTime = s.reminderTime,
                weekDays = s.weekDays
            )
            if (s.habitId != null) repo.updateHabit(habit)
            else repo.insertHabit(habit)
            _state.update { it.copy(isSaving = false, savedSuccessfully = true) }
        }
    }
}
