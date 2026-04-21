package com.grit.app.ui.screens.settings

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grit.app.ui.theme.GritPurple
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

// ─── ViewModel ───────────────────────────────────────────────────────────────

data class SettingsUiState(
    val darkTheme: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val badgesEnabled: Boolean = true,
    val liveActivitiesEnabled: Boolean = true,
    val alarmsEnabled: Boolean = true,
    val calendarIntegration: Boolean = true,
    val completionSound: String = "Default",
    val notificationSound: String = "Default",
    val notificationType: String = "Automatic"
)

@HiltViewModel
class SettingsViewModel @Inject constructor() : ViewModel() {
    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    fun toggleDarkTheme() = _state.update { it.copy(darkTheme = !it.darkTheme) }
    fun toggleNotifications() = _state.update { it.copy(notificationsEnabled = !it.notificationsEnabled) }
    fun toggleBadges() = _state.update { it.copy(badgesEnabled = !it.badgesEnabled) }
    fun toggleLiveActivities() = _state.update { it.copy(liveActivitiesEnabled = !it.liveActivitiesEnabled) }
    fun toggleAlarms() = _state.update { it.copy(alarmsEnabled = !it.alarmsEnabled) }
    fun toggleCalendarIntegration() = _state.update { it.copy(calendarIntegration = !it.calendarIntegration) }
    fun setNotificationType(type: String) = _state.update { it.copy(notificationType = type) }
}

// ─── Settings Screen ─────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.Bold) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Appearance section
            SettingsSectionTitle("Appearance")
            SettingsCard {
                SettingsToggleRow(
                    icon = Icons.Default.DarkMode,
                    iconBg = Color(0xFF1A1A2E),
                    title = "Dark Mode",
                    checked = state.darkTheme,
                    onToggle = viewModel::toggleDarkTheme
                )
            }

            // Notifications section
            SettingsSectionTitle("Notifications")
            SettingsCard {
                SettingsNavigationRow(
                    icon = Icons.Default.Notifications,
                    iconBg = Color(0xFF1565C0),
                    title = "Notifications",
                    onClick = onNavigateToNotifications
                )
            }

            // Data section
            SettingsSectionTitle("Data")
            SettingsCard {
                SettingsNavigationRow(
                    icon = Icons.Default.Upload,
                    iconBg = Color(0xFF2E7D32),
                    title = "Export Data",
                    onClick = {}
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 8.dp))
                SettingsNavigationRow(
                    icon = Icons.Default.Download,
                    iconBg = Color(0xFF1565C0),
                    title = "Import Data",
                    onClick = {}
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 8.dp))
                SettingsNavigationRow(
                    icon = Icons.Default.Cloud,
                    iconBg = GritPurple,
                    title = "iCloud Sync",
                    onClick = {}
                )
            }

            // Templates section
            SettingsSectionTitle("Templates")
            SettingsCard {
                SettingsNavigationRow(
                    icon = Icons.Default.GridView,
                    iconBg = Color(0xFF00695C),
                    title = "Habit Templates",
                    subtitle = "Browse pre-built habit groups",
                    onClick = {}
                )
            }

            // About section
            SettingsSectionTitle("About")
            SettingsCard {
                SettingsNavigationRow(
                    icon = Icons.Default.Star,
                    iconBg = Color(0xFFE65100),
                    title = "Rate Grit",
                    onClick = {}
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 8.dp))
                SettingsNavigationRow(
                    icon = Icons.Default.Share,
                    iconBg = Color(0xFF00ACC1),
                    title = "Share Grit",
                    onClick = {}
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 8.dp))
                SettingsNavigationRow(
                    icon = Icons.Default.Info,
                    iconBg = Color(0xFF546E7A),
                    title = "Version",
                    subtitle = "1.0.0",
                    onClick = {}
                )
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

// ─── Notifications Screen ─────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notifications", fontWeight = FontWeight.Bold) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Toggles
            SettingsCard {
                SettingsToggleRow(
                    icon = Icons.Default.Badge,
                    iconBg = Color(0xFFF9A825),
                    title = "Badges",
                    checked = state.badgesEnabled,
                    onToggle = viewModel::toggleBadges
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 8.dp))
                SettingsToggleRow(
                    icon = Icons.Default.Timer,
                    iconBg = Color(0xFF00ACC1),
                    title = "Live Activities",
                    checked = state.liveActivitiesEnabled,
                    onToggle = viewModel::toggleLiveActivities
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 8.dp))
                SettingsToggleRow(
                    icon = Icons.Default.Notifications,
                    iconBg = Color(0xFFE53935),
                    title = "Allow Notifications",
                    checked = state.notificationsEnabled,
                    onToggle = viewModel::toggleNotifications
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 8.dp))
                SettingsToggleRow(
                    icon = Icons.Default.Alarm,
                    iconBg = Color(0xFFE53935),
                    title = "Alarms",
                    checked = state.alarmsEnabled,
                    onToggle = viewModel::toggleAlarms
                )
            }

            // Calendar Integration
            SettingsSectionTitle("Calendar Integration")
            SettingsCard {
                SettingsToggleRow(
                    icon = Icons.Default.CalendarMonth,
                    iconBg = Color(0xFFE65100),
                    title = "Integration",
                    checked = state.calendarIntegration,
                    onToggle = viewModel::toggleCalendarIntegration
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 8.dp))
                SettingsNavigationRow(
                    icon = Icons.Default.CalendarViewWeek,
                    iconBg = GritPurple,
                    title = "Type",
                    subtitle = "Default",
                    onClick = {}
                )
            }

            // Sounds
            SettingsSectionTitle("Sounds")
            SettingsCard {
                SettingsNavigationRow(
                    icon = Icons.Default.CheckCircle,
                    iconBg = Color(0xFF2E7D32),
                    title = "Completion",
                    subtitle = "Default",
                    onClick = {}
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 8.dp))
                SettingsNavigationRow(
                    icon = Icons.Default.NotificationsActive,
                    iconBg = Color(0xFFE65100),
                    title = "Notifications",
                    subtitle = "Default",
                    onClick = {}
                )
            }

            // Notification Type
            SettingsSectionTitle("Notifications Type")
            SettingsCard {
                NotificationTypeRow(
                    icon = Icons.Default.AutoAwesome,
                    iconBg = GritPurple,
                    title = "Automatic",
                    subtitle = null,
                    isSelected = state.notificationType == "Automatic",
                    onClick = { viewModel.setNotificationType("Automatic") }
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 8.dp))
                NotificationTypeRow(
                    icon = Icons.Default.Tune,
                    iconBg = Color(0xFF1565C0),
                    title = "Custom",
                    subtitle = null,
                    isSelected = state.notificationType == "Custom",
                    onClick = { viewModel.setNotificationType("Custom") }
                )
            }

            Text(
                text = "Notifications are scheduled automatically based on the most recent completion time of the habit",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Spacer(Modifier.height(32.dp))
        }
    }
}

// ─── Reusable Settings Components ────────────────────────────────────────────

@Composable
private fun SettingsSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(content = content)
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconBox(icon = icon, bg = iconBg)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFFFF9800)
            )
        )
    }
}

@Composable
private fun SettingsNavigationRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconBox(icon = icon, bg = iconBg)
        Spacer(Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        if (subtitle != null) {
            Text(subtitle, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(4.dp))
        }
        Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun NotificationTypeRow(
    icon: ImageVector, iconBg: Color, title: String,
    subtitle: String?, isSelected: Boolean, onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconBox(icon = icon, bg = iconBg)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (isSelected) {
            Icon(Icons.Default.Check, null, tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun SettingsIconBox(icon: ImageVector, bg: Color) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(18.dp))
    }
}
