package com.englishtrainer.automotive.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.res.painterResource
import com.englishtrainer.automotive.R
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.englishtrainer.automotive.EnglishTrainerApp
import com.englishtrainer.automotive.ui.daily.DailySessionScreen
import com.englishtrainer.automotive.ui.daily.DailySessionViewModel
import com.englishtrainer.automotive.ui.drill.DrillScreen
import com.englishtrainer.automotive.ui.drill.DrillViewModel
import com.englishtrainer.automotive.ui.home.HomeScreen
import com.englishtrainer.automotive.ui.home.HomeViewModel
import com.englishtrainer.automotive.ui.practice.PracticeScreen
import com.englishtrainer.automotive.ui.progress.ProgressScreen
import com.englishtrainer.automotive.ui.progress.ProgressViewModel
import com.englishtrainer.automotive.ui.review.ReviewScreen
import com.englishtrainer.automotive.ui.review.ReviewViewModel
import com.englishtrainer.automotive.ui.roleplay.RoleplayScreen
import com.englishtrainer.automotive.ui.roleplay.RoleplayViewModel
import com.englishtrainer.automotive.ui.settings.SettingsScreen
import com.englishtrainer.automotive.ui.settings.SettingsViewModel
import com.englishtrainer.automotive.ui.shadowing.ShadowingScreen
import com.englishtrainer.automotive.ui.shadowing.ShadowingViewModel

object Routes {
    const val HOME = "home"
    const val PRACTICE = "practice"
    const val REVIEW = "review"
    const val PROGRESS = "progress"
    const val SETTINGS = "settings"
    const val SHADOWING = "shadowing"
    const val DRILL = "drill"
    const val ROLEPLAY = "roleplay"
    const val ROLEPLAY_SESSION = "roleplay/session/{scenarioId}"
    const val DAILY = "daily"
}

private data class Tab(
    val route: String,
    val label: String,
    val icon: @Composable () -> Unit
)

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    val app = LocalContext.current.applicationContext as EnglishTrainerApp
    val factory = remember { AppViewModelFactory(app.container) }
    val backStack by navController.currentBackStackEntryAsState()
    val route = backStack?.destination?.route.orEmpty()
    val showBar = route in setOf(Routes.HOME, Routes.PRACTICE, Routes.REVIEW, Routes.PROGRESS)
    val tabs = listOf(
        Tab(Routes.HOME, "ホーム") { Icon(Icons.Filled.Home, contentDescription = null) },
        Tab(Routes.PRACTICE, "練習") { Icon(painterResource(R.drawable.ic_mic), contentDescription = null) },
        Tab(Routes.REVIEW, "問題集") { Icon(Icons.Filled.Star, contentDescription = null) },
        Tab(Routes.PROGRESS, "記録") { Icon(Icons.Filled.Info, contentDescription = null) }
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        val selected = route == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = tab.icon,
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.HOME) {
                val vm: HomeViewModel = viewModel(factory = factory)
                HomeScreen(
                    viewModel = vm,
                    onStartDaily = { navController.navigate(Routes.DAILY) },
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) }
                )
            }
            composable(Routes.PRACTICE) {
                PracticeScreen(
                    onShadowing = { navController.navigate(Routes.SHADOWING) },
                    onDrill = { navController.navigate(Routes.DRILL) },
                    onRoleplay = { navController.navigate(Routes.ROLEPLAY) }
                )
            }
            composable(Routes.REVIEW) {
                val vm: ReviewViewModel = viewModel(factory = factory)
                ReviewScreen(vm)
            }
            composable(Routes.PROGRESS) {
                val vm: ProgressViewModel = viewModel(factory = factory)
                ProgressScreen(vm)
            }
            composable(Routes.SETTINGS) {
                val vm: SettingsViewModel = viewModel(factory = factory)
                SettingsScreen(vm, onBack = { navController.popBackStack() })
            }
            composable(Routes.SHADOWING) {
                val vm: ShadowingViewModel = viewModel(factory = factory)
                ShadowingScreen(vm, onBack = { navController.popBackStack() })
            }
            composable(Routes.DRILL) {
                val vm: DrillViewModel = viewModel(factory = factory)
                DrillScreen(vm, onBack = { navController.popBackStack() })
            }
            composable(Routes.ROLEPLAY) {
                val vm: RoleplayViewModel = viewModel(factory = factory)
                RoleplayScreen(
                    viewModel = vm,
                    scenarioId = null,
                    onBack = { navController.popBackStack() },
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) }
                )
            }
            composable(
                route = Routes.ROLEPLAY_SESSION,
                arguments = listOf(navArgument("scenarioId") { type = NavType.StringType })
            ) { entry ->
                val vm: RoleplayViewModel = viewModel(factory = factory)
                RoleplayScreen(
                    viewModel = vm,
                    scenarioId = entry.arguments?.getString("scenarioId"),
                    onBack = { navController.popBackStack() },
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) }
                )
            }
            composable(Routes.DAILY) {
                val vm: DailySessionViewModel = viewModel(factory = factory)
                DailySessionScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onOpenRoleplay = { id -> navController.navigate("roleplay/session/$id") }
                )
            }
        }
    }
}
