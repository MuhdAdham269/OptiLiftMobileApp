package com.adham.optilift.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.adham.optilift.screens.EditProfileScreen
import com.adham.optilift.screens.HistoryScreen
import com.adham.optilift.screens.HomeScreen
import com.adham.optilift.screens.ProfileScreen
import com.adham.optilift.screens.ReadinessCheckScreen
import com.adham.optilift.screens.SettingsScreen
import com.adham.optilift.screens.StatsScreen
import com.adham.optilift.screens.WorkoutLoggerScreen
import com.adham.optilift.screens.WorkoutPreviewScreen
import com.adham.optilift.screens.LandingScreen
import com.adham.optilift.screens.LoginScreen
import com.adham.optilift.screens.RegisterScreen
import com.google.firebase.auth.FirebaseAuth

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    
    val startDestination = if (FirebaseAuth.getInstance().currentUser != null) {
        BottomNavItem.Home.route
    } else {
        "landing"
    }

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            val showBottomNav = currentRoute in listOf(
                BottomNavItem.Home.route,
                BottomNavItem.History.route,
                BottomNavItem.Stats.route,
                BottomNavItem.Settings.route
            )

            if (showBottomNav) {
                NavigationBar(
                    containerColor = Color.White
                ) {
                    val items = listOf(
                        BottomNavItem.Home,
                        BottomNavItem.History,
                        BottomNavItem.Stats,
                        BottomNavItem.Settings
                    )
                    items.forEach { item ->
                        val isSelected = currentRoute == item.route
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.title) },
                            label = { Text(item.title) },
                            selected = isSelected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(BottomNavItem.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF1A6BFF),
                                unselectedIconColor = Color(0xFF8E99AF),
                                selectedTextColor = Color(0xFF1A6BFF),
                                unselectedTextColor = Color(0xFF8E99AF),
                                indicatorColor = Color(0xFFE5EDFF)
                            )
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
            composable("landing") {
                LandingScreen(
                    onNavigateToLogin = { navController.navigate("login") },
                    onNavigateToRegister = { navController.navigate("register") }
                )
            }
            composable("login") {
                LoginScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onLoginSuccess = {
                        navController.navigate(BottomNavItem.Home.route) {
                            popUpTo("landing") { inclusive = true }
                        }
                    }
                )
            }
            composable("register") {
                RegisterScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onRegisterSuccess = {
                        navController.navigate(BottomNavItem.Home.route) {
                            popUpTo("landing") { inclusive = true }
                        }
                    }
                )
            }
            composable(BottomNavItem.Home.route) {
                HomeScreen(
                    onStartTraining = { navController.navigate("workout_preview") },
                    onReadinessCheck = { navController.navigate("readiness_check") },
                    onNavigateToStats = { navController.navigate(BottomNavItem.Stats.route) },
                    onNavigateToHistory = { navController.navigate(BottomNavItem.History.route) }
                )
            }
            composable(BottomNavItem.History.route) {
                HistoryScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(BottomNavItem.Stats.route) {
                StatsScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(BottomNavItem.Settings.route) {
                SettingsScreen(
                    onUserClick = { navController.navigate("profile") }
                )
            }
            composable("workout_preview") {
                WorkoutPreviewScreen(
                    onNavigateBack = {
                        navController.navigate(BottomNavItem.Home.route) {
                            popUpTo(BottomNavItem.Home.route) { inclusive = true }
                        }
                    },
                    onStartWorkout = { navController.navigate("workout_logger") }
                )
            }
            composable("workout_logger") {
                WorkoutLoggerScreen(
                    onCloseClick = { navController.popBackStack() },
                    onLogCompletionClick = {
                        navController.navigate(BottomNavItem.Home.route) {
                            popUpTo(BottomNavItem.Home.route) { inclusive = true }
                        }
                    }
                )
            }
            composable("readiness_check") {
                ReadinessCheckScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onProceedToWorkout = { navController.navigate("workout_preview") },
                    onConfirmRest = {
                        navController.navigate(BottomNavItem.Home.route) {
                            popUpTo(BottomNavItem.Home.route) { inclusive = true }
                        }
                    }
                )
            }
            composable("profile") {
                ProfileScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onEditProfileClick = { navController.navigate("edit_profile") },
                    onLogoutClick = {
                        navController.navigate("landing") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
            composable("edit_profile") {
                EditProfileScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
