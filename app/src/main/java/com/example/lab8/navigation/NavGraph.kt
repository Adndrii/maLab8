package com.example.lab8.navigation

// Task 1 (Lab8) — Splash decides Onboarding vs Main from persisted settings;
// Main no longer takes userName as a route argument since DataStore is now
// the single source of truth for it (read directly by the Settings screen)
sealed class Screen(val route: String) {
    object Splash     : Screen("splash")
    object Onboarding : Screen("onboarding")
    object EnterName  : Screen("enter_name")
    object Main       : Screen("main")
}

sealed class TabScreen(val route: String) {
    object List    : TabScreen("list")
    object Grid    : TabScreen("grid")
    object Profile : TabScreen("profile")
}

sealed class NestedScreen(val route: String) {
    object Detail : NestedScreen("detail/{itemId}") {
        fun createRoute(itemId: Int) = "detail/$itemId"
    }
}
