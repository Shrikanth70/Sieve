package com.sieve.declutter.core.navigation

import android.net.Uri

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Home : Screen("home")
    
    object Processing : Screen("processing/{rawText}") {
        fun createRoute(rawText: String): String {
            return "processing/${Uri.encode(rawText)}"
        }
    }
    
    object Results : Screen("results/{entryId}") {
        fun createRoute(entryId: Long): String {
            return "results/$entryId"
        }
    }
    
    object History : Screen("history")
    object Settings : Screen("settings")
}
