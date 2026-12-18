package com.seenfix.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.seenfix.app.ui.screens.history.HistoryScreen
import com.seenfix.app.ui.screens.home.HomeScreen
import com.seenfix.app.ui.screens.live.LiveScreen
import com.seenfix.app.ui.screens.profile.ProfileScreen
import com.seenfix.app.ui.theme.Accent
import com.seenfix.app.ui.theme.Background
import com.seenfix.app.ui.theme.CardBackground
import com.seenfix.app.ui.theme.PrimaryText
import com.seenfix.app.ui.theme.SecondaryText

data class BottomNavItem(
    val destination: NavDestination,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun SeenFixNavHost() {
    val navController = rememberNavController()
    val items = listOf(
        BottomNavItem(NavDestination.Home, Icons.Filled.Home, Icons.Outlined.Home),
        BottomNavItem(NavDestination.Live, Icons.Filled.PlayCircle, Icons.Outlined.PlayCircle),
        BottomNavItem(NavDestination.History, Icons.Filled.History, Icons.Outlined.History),
        BottomNavItem(NavDestination.Profile, Icons.Filled.Person, Icons.Outlined.Person)
    )

    Scaffold(
        containerColor = Background,
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination

            NavigationBar(
                containerColor = CardBackground,
                contentColor = PrimaryText
            ) {
                items.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any {
                        it.route == item.destination.route
                    } == true

                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(item.destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.destination.label
                            )
                        },
                        label = { Text(item.destination.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Accent,
                            selectedTextColor = Accent,
                            unselectedIconColor = SecondaryText,
                            unselectedTextColor = SecondaryText,
                            indicatorColor = Accent.copy(alpha = 0.15f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavDestination.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NavDestination.Home.route) {
                HomeScreen(
                    onStartLiveAnalysis = {
                        navController.navigate(NavDestination.Live.route)
                    }
                )
            }
            composable(NavDestination.Live.route) {
                LiveScreen()
            }
            composable(NavDestination.History.route) {
                HistoryScreen()
            }
            composable(NavDestination.Profile.route) {
                ProfileScreen()
            }
        }
    }
}
