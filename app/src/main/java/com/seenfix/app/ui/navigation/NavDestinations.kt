package com.seenfix.app.ui.navigation

sealed class NavDestination(val route: String, val label: String) {
    data object Home : NavDestination("home", "Home")
    data object Live : NavDestination("live", "Live")
    data object History : NavDestination("history", "History")
    data object Profile : NavDestination("profile", "Profile")

    companion object {
        val bottomNavItems = listOf(Home, Live, History, Profile)
    }
}
