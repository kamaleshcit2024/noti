package com.noti.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.noti.app.ui.dashboard.DashboardScreen
import com.noti.app.ui.inbox.InboxScreen
import com.noti.app.ui.onboarding.OnboardingScreen
import com.noti.app.ui.settings.SettingsScreen
import com.noti.app.ui.settings.SettingsUiState
import com.noti.app.ui.settings.SettingsViewModel
import com.noti.app.ui.tasks.TasksScreen
import com.noti.app.ui.theme.NotiTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: SettingsViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsState()
            
            val isDark = when (state.isDarkMode) {
                true -> true
                false -> false
                null -> isSystemInDarkTheme()
            }

            NotiTheme(darkTheme = isDark) {
                NotiApp(viewModel, state)
            }
        }
    }
}

sealed class Screen(val route: String, val label: String) {
    object Onboarding : Screen("onboarding", "Onboarding")
    object Inbox : Screen("inbox", "Inbox")
    object Tasks : Screen("tasks", "Tasks")
    object Dashboard : Screen("dashboard", "Dashboard")
    object Settings : Screen("settings", "Settings")
}

private val bottomNavScreens = listOf(Screen.Inbox, Screen.Tasks, Screen.Dashboard)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotiApp(viewModel: SettingsViewModel, settingsState: SettingsUiState) {
    val navController = rememberNavController()
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route

    val startDestination = if (settingsState.isOnboarded) Screen.Inbox.route else Screen.Onboarding.route

    val topBarTitle = when (currentRoute) {
        Screen.Inbox.route -> "Inbox"
        Screen.Tasks.route -> "Tasks"
        Screen.Dashboard.route -> "Dashboard"
        Screen.Settings.route -> "Settings"
        else -> "NOTI"
    }

    val showBars = settingsState.isOnboarded && currentRoute != Screen.Onboarding.route

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            if (showBars) {
                TopAppBar(
                    title = { Text(topBarTitle) },
                    actions = {
                        IconButton(onClick = viewModel::toggleDarkMode) {
                            val icon = if (settingsState.isDarkMode == true) Icons.Default.LightMode else Icons.Default.DarkMode
                            Icon(icon, contentDescription = "Toggle Theme")
                        }
                        if (currentRoute != Screen.Settings.route) {
                            IconButton(onClick = {
                                navController.navigate(Screen.Settings.route) {
                                    launchSingleTop = true
                                }
                            }) {
                                Icon(Icons.Filled.Settings, contentDescription = "Settings")
                            }
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (showBars) {
                NavigationBar {
                    bottomNavScreens.forEach { screen ->
                        NavigationBarItem(
                            selected = currentRoute == screen.route,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = when (screen) {
                                        Screen.Inbox -> Icons.Filled.Inbox
                                        Screen.Tasks -> Icons.Filled.TaskAlt
                                        Screen.Dashboard -> Icons.Filled.Dashboard
                                        else -> Icons.Filled.Inbox
                                    },
                                    contentDescription = screen.label
                                )
                            },
                            label = { Text(screen.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Onboarding.route) {
                OnboardingScreen(onComplete = {
                    navController.navigate(Screen.Inbox.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                })
            }
            composable(Screen.Inbox.route) { InboxScreen() }
            composable(Screen.Tasks.route) { TasksScreen() }
            composable(Screen.Dashboard.route) { DashboardScreen() }
            composable(Screen.Settings.route) { SettingsScreen() }
        }
    }
}
