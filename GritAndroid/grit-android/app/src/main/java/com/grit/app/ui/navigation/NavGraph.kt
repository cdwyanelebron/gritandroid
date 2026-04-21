package com.grit.app.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.*
import androidx.navigation.compose.*
import com.grit.app.ui.screens.achievements.AchievementsScreen
import com.grit.app.ui.screens.addhabit.AddHabitScreen
import com.grit.app.ui.screens.home.HomeScreen
import com.grit.app.ui.screens.settings.SettingsScreen
import com.grit.app.ui.screens.statistics.StatisticsScreen

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Statistics : Screen("statistics")
    object Achievements : Screen("achievements")
    object Settings : Screen("settings")
    object AddHabit : Screen("add_habit?habitId={habitId}&groupId={groupId}") {
        fun createRoute(habitId: Long? = null, groupId: Long? = null): String {
            val hId = habitId ?: -1L
            val gId = groupId ?: -1L
            return "add_habit?habitId=$hId&groupId=$gId"
        }
    }
    object Notifications : Screen("notifications")
}

@Composable
fun GritNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -it / 3 },
                animationSpec = tween(300)
            )
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -it / 3 },
                animationSpec = tween(300)
            )
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(300)
            )
        }
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToStatistics = { navController.navigate(Screen.Statistics.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onNavigateToAddHabit = { groupId ->
                    navController.navigate(Screen.AddHabit.createRoute(groupId = groupId))
                },
                onNavigateToEditHabit = { habitId ->
                    navController.navigate(Screen.AddHabit.createRoute(habitId = habitId))
                }
            )
        }
        composable(Screen.Statistics.route) {
            StatisticsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAchievements = { navController.navigate(Screen.Achievements.route) }
            )
        }
        composable(Screen.Achievements.route) {
            AchievementsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToNotifications = { navController.navigate(Screen.Notifications.route) }
            )
        }
        composable(
            route = Screen.AddHabit.route,
            arguments = listOf(
                navArgument("habitId") {
                    type = NavType.LongType
                    defaultValue = -1L
                },
                navArgument("groupId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStack ->
            val habitId = backStack.arguments?.getLong("habitId")?.takeIf { it != -1L }
            val groupId = backStack.arguments?.getLong("groupId")?.takeIf { it != -1L }
            AddHabitScreen(
                habitId = habitId,
                defaultGroupId = groupId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Notifications.route) {
            com.grit.app.ui.screens.settings.NotificationsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
