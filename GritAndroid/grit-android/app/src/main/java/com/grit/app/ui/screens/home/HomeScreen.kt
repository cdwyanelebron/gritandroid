package com.grit.app.ui.screens.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import com.grit.app.domain.model.*
import com.grit.app.ui.components.*
import com.grit.app.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToStatistics: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAddHabit: (Long?) -> Unit,
    onNavigateToEditHabit: (Long) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val isDark = isSystemInDarkTheme()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigateToAddHabit(null) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Habit")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Top Bar
            HomeTopBar(
                onSettingsClick = onNavigateToSettings,
                onStatsClick = onNavigateToStatistics,
                onMenuClick = {},
                onAddClick = { onNavigateToAddHabit(null) }
            )

            // Date strip
            WeekDateSelector(
                selectedDate = state.selectedDate,
                onDateSelected = viewModel::onDateSelected,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            // Habit list
            if (state.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else if (state.habitsWithEntries.isEmpty()) {
                EmptyHabitsPlaceholder(onAddHabit = { onNavigateToAddHabit(null) })
            } else {
                HabitList(
                    state = state,
                    onToggle = viewModel::toggleHabit,
                    onLongPress = viewModel::showDeleteDialog,
                    onAddHabit = onNavigateToAddHabit,
                    onToggleGroup = viewModel::toggleGroupExpanded
                )
            }
        }
    }

    // Delete/Archive dialog
    state.showDeleteDialog?.let { hw ->
        HabitActionDialog(
            habitName = hw.habit.name,
            onEdit = {
                viewModel.dismissDeleteDialog()
                onNavigateToEditHabit(hw.habit.id)
            },
            onArchive = { viewModel.archiveHabit(hw.habit.id) },
            onDelete = { viewModel.deleteHabit(hw.habit.id) },
            onDismiss = viewModel::dismissDeleteDialog
        )
    }
}

@Composable
private fun HomeTopBar(
    onSettingsClick: () -> Unit,
    onStatsClick: () -> Unit,
    onMenuClick: () -> Unit,
    onAddClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Settings + Stats grouped
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.height(40.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onSettingsClick, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onStatsClick, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Default.BarChart,
                        contentDescription = "Statistics",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Text(
            text = "Today",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        // Menu + Add grouped
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.height(40.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onMenuClick, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Default.Menu,
                        contentDescription = "Menu",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onAddClick, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Add",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HabitList(
    state: HomeUiState,
    onToggle: (HabitWithEntries) -> Unit,
    onLongPress: (HabitWithEntries) -> Unit,
    onAddHabit: (Long?) -> Unit,
    onToggleGroup: (Long) -> Unit
) {
    val grouped = state.habitsWithEntries.groupBy { it.habit.groupId }
    val groups = state.groups
    val ungrouped = grouped[null] ?: emptyList()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Grouped habits
        groups.forEach { group ->
            val habitsInGroup = grouped[group.id] ?: emptyList()
            val isExpanded = group.id in state.expandedGroups
            val completedInGroup = habitsInGroup.count { it.todayEntry?.isCompleted == true }
            val groupProgress = if (habitsInGroup.isNotEmpty())
                completedInGroup.toFloat() / habitsInGroup.size else 0f

            item(key = "group_${group.id}") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GroupHeader(
                            group = group,
                            completionRate = groupProgress,
                            isExpanded = isExpanded,
                            onToggleExpand = { onToggleGroup(group.id) }
                        )
                        AnimatedVisibility(visible = isExpanded) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                habitsInGroup.forEach { hw ->
                                    HabitCard(
                                        habitWithEntries = hw,
                                        onToggle = onToggle,
                                        onLongPress = onLongPress
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Ungrouped habits
        ungrouped.forEach { hw ->
            item(key = "habit_${hw.habit.id}") {
                HabitCard(
                    habitWithEntries = hw,
                    onToggle = onToggle,
                    onLongPress = onLongPress
                )
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
private fun HabitActionDialog(
    habitName: String,
    onEdit: () -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(habitName, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                TextButton(onClick = onEdit, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Edit, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Edit habit")
                }
                TextButton(onClick = onArchive, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Archive, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Archive habit")
                }
                TextButton(
                    onClick = onDelete,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Default.Delete, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Delete habit")
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun isSystemInDarkTheme(): Boolean {
    return androidx.compose.foundation.isSystemInDarkTheme()
}
