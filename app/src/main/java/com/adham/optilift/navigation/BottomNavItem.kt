package com.adham.optilift.navigation

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Settings

sealed class BottomNavItem(val title: String, val icon: ImageVector, val route: String) {
    object Home : BottomNavItem("HOME", Icons.Default.Home, "home")
    object History : BottomNavItem("HISTORY", Icons.Default.DateRange, "history")
    object Stats : BottomNavItem("STATS", Icons.Default.BarChart, "stats")
    object Settings : BottomNavItem("SETTINGS", Icons.Default.Settings, "settings")
}