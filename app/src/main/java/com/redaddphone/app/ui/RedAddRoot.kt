package com.redaddphone.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Timer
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.redaddphone.app.ui.components.AppBackground
import com.redaddphone.app.ui.dashboard.DashboardScreen
import com.redaddphone.app.ui.fitness.FitnessEcoScreen
import com.redaddphone.app.ui.focus.FocusLimitsScreen
import com.redaddphone.app.ui.profile.ProfileStatsScreen
import com.redaddphone.app.ui.theme.Bg
import com.redaddphone.app.ui.theme.NeonGreen
import com.redaddphone.app.ui.theme.SurfaceDark
import com.redaddphone.app.ui.theme.TextMuted

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("home", "Dashboard", Icons.Rounded.Home),
    Tab("focus", "Focus & Limits", Icons.Rounded.Timer),
    Tab("fitness", "Fitness & Eco", Icons.Rounded.Eco),
    Tab("profile", "Profile", Icons.Rounded.Person)
)

@Composable
fun RedAddRoot() {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val current = entry?.destination?.route

    AppBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentColor = Color.White,
            bottomBar = {
                NavigationBar(containerColor = SurfaceDark.copy(alpha = 0.92f)) {
                    tabs.forEach { t ->
                        NavigationBarItem(
                            selected = current == t.route,
                            onClick = {
                                nav.navigate(t.route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(t.icon, t.label) },
                            label = { Text(t.label, maxLines = 1, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Bg,
                                selectedTextColor = NeonGreen,
                                indicatorColor = NeonGreen,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            )
                        )
                    }
                }
            }
        ) { pad ->
            NavHost(
                navController = nav,
                startDestination = "home",
                modifier = Modifier.padding(pad).statusBarsPadding()
            ) {
                composable("home") { DashboardScreen() }
                composable("focus") { FocusLimitsScreen() }
                composable("fitness") { FitnessEcoScreen() }
                composable("profile") { ProfileStatsScreen() }
            }
        }
    }
}
