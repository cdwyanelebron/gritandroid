package com.grit.app.ui.screens.achievements

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grit.app.data.repository.HabitRepository
import com.grit.app.domain.model.*
import com.grit.app.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.roundToInt

// ─── ViewModel ───────────────────────────────────────────────────────────────

data class AchievementsUiState(
    val streakAchievements: List<Achievement> = emptyList(),
    val goalAchievements: List<Achievement> = emptyList(),
    val completionAchievements: List<Achievement> = emptyList(),
    val bestStreak: Int = 0,
    val totalCompleted: Int = 0,
    val successRate: Double = 0.0
)

@HiltViewModel
class AchievementsViewModel @Inject constructor(
    private val repo: HabitRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AchievementsUiState())
    val state: StateFlow<AchievementsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repo.getAllHabits().collect { habits ->
                var bestStreak = 0
                var totalCompleted = 0

                habits.forEach { habit ->
                    val streak = repo.calculateBestStreak(habit.id)
                    if (streak > bestStreak) bestStreak = streak
                }

                val streakMilestones = listOf(2, 5, 7, 14, 30, 60, 90, 180, 365)
                val streakAchievements = streakMilestones.map { days ->
                    Achievement(
                        id = "streak_$days",
                        title = "$days Day Streak",
                        description = "Maintain a $days-day streak",
                        icon = "🔥",
                        isUnlocked = bestStreak >= days,
                        category = AchievementCategory.STREAK
                    )
                }

                val goalMilestones = listOf(100, 200, 300, 400, 500, 1000)
                val goalAchievements = goalMilestones.map { pct ->
                    Achievement(
                        id = "goal_$pct",
                        title = "${pct}% Goals",
                        description = "Complete $pct% of your goals",
                        icon = "🏁",
                        isUnlocked = false,
                        category = AchievementCategory.GOALS
                    )
                }

                val completionMilestones = listOf(1, 7, 30, 50, 100, 365)
                val completionAchievements = completionMilestones.map { count ->
                    Achievement(
                        id = "complete_$count",
                        title = "$count Completions",
                        description = "Complete a habit $count times",
                        icon = "✅",
                        isUnlocked = totalCompleted >= count,
                        category = AchievementCategory.COMPLETION
                    )
                }

                _state.update {
                    it.copy(
                        streakAchievements = streakAchievements,
                        goalAchievements = goalAchievements,
                        completionAchievements = completionAchievements,
                        bestStreak = bestStreak,
                        totalCompleted = totalCompleted
                    )
                }
            }
        }
    }
}

// ─── Screen ──────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsScreen(
    onNavigateBack: () -> Unit,
    viewModel: AchievementsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Achievements", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                AchievementSection(
                    title = "Longest Streak",
                    achievements = state.streakAchievements
                )
            }
            item {
                AchievementSection(
                    title = "Goals",
                    achievements = state.goalAchievements
                )
            }
            item {
                AchievementSection(
                    title = "Completions",
                    achievements = state.completionAchievements
                )
            }
            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}

@Composable
private fun AchievementSection(title: String, achievements: List<Achievement>) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(12.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.height(((achievements.size + 2) / 3 * 130).dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            userScrollEnabled = false
        ) {
            items(achievements) { achievement ->
                AchievementBadge(achievement = achievement)
            }
        }
    }
}

@Composable
private fun AchievementBadge(achievement: Achievement) {
    val bgColor = if (achievement.isUnlocked) AchievementGold else AchievementLocked
    val textColor = if (achievement.isUnlocked) Color.White else Color(0xFF888888)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier.size(88.dp),
            contentAlignment = Alignment.Center
        ) {
            // Hexagon-ish shape using a cut-corner rectangle + rounded
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp))
                    .background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (achievement.category) {
                        AchievementCategory.STREAK -> "🔥"
                        AchievementCategory.GOALS -> "🏁"
                        AchievementCategory.COMPLETION -> "✅"
                    },
                    fontSize = 32.sp,
                    color = if (achievement.isUnlocked) Color.White else Color(0xFF666666)
                )
            }
        }

        Text(
            text = achievement.title.replace(" Streak", "").replace(" Goals", "").replace(" Completions", ""),
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}
