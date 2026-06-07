package com.sieve.declutter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sieve.declutter.core.designsystem.SieveTheme
import com.sieve.declutter.core.navigation.Screen
import com.sieve.declutter.core.preferences.PreferencesManager
import com.sieve.declutter.features.history.HistoryScreen
import com.sieve.declutter.features.home.HomeScreen
import com.sieve.declutter.features.onboarding.OnboardingScreen
import com.sieve.declutter.features.processing.ProcessingScreen
import com.sieve.declutter.features.results.ResultsScreen
import com.sieve.declutter.features.settings.SettingsScreen
import com.sieve.declutter.features.splash.SplashScreen
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var preferencesManager: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val isDarkThemePref by preferencesManager.isDarkModeEnabled.collectAsState(initial = false)
            val useDarkTheme = isDarkThemePref

            SieveTheme(darkTheme = useDarkTheme) {
                val navController = rememberNavController()
                
                NavHost(
                    navController = navController,
                    startDestination = Screen.Splash.route
                ) {
                    composable(Screen.Splash.route) {
                        SplashScreen(
                            onNavigateNext = { onboardingCompleted ->
                                if (onboardingCompleted) {
                                    navController.navigate(Screen.Home.route) {
                                        popUpTo(Screen.Splash.route) { inclusive = true }
                                    }
                                } else {
                                    navController.navigate(Screen.Onboarding.route) {
                                        popUpTo(Screen.Splash.route) { inclusive = true }
                                    }
                                }
                            }
                        )
                    }
                    
                    composable(Screen.Onboarding.route) {
                        OnboardingScreen(
                            onOnboardingCompleted = {
                                navController.navigate(Screen.Home.route) {
                                    popUpTo(Screen.Onboarding.route) { inclusive = true }
                                }
                            }
                        )
                    }
                    
                    composable(Screen.Home.route) {
                        HomeScreen(
                            onNavigateToAnalyze = { text ->
                                navController.navigate(Screen.Processing.createRoute(text))
                            },
                            onNavigateToHistory = {
                                navController.navigate(Screen.History.route) {
                                    popUpTo(Screen.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onNavigateToSettings = {
                                navController.navigate(Screen.Settings.route) {
                                    popUpTo(Screen.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                    
                    composable(Screen.Processing.route) { backStackEntry ->
                        val rawText = backStackEntry.arguments?.getString("rawText") ?: ""
                        ProcessingScreen(
                            rawText = rawText,
                            onAnalysisSuccess = { entryId ->
                                navController.navigate(Screen.Results.createRoute(entryId)) {
                                    popUpTo(Screen.Home.route)
                                }
                            },
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                    
                    composable(Screen.Results.route) { backStackEntry ->
                        val entryId = backStackEntry.arguments?.getString("entryId")?.toLongOrNull() ?: 0L
                        ResultsScreen(
                            entryId = entryId,
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                    
                    composable(Screen.History.route) {
                        HistoryScreen(
                            onNavigateToHome = {
                                navController.navigate(Screen.Home.route) {
                                    popUpTo(Screen.Home.route) { inclusive = true }
                                }
                            },
                            onNavigateToSettings = {
                                navController.navigate(Screen.Settings.route) {
                                    popUpTo(Screen.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onNavigateToEntry = { entryId ->
                                navController.navigate(Screen.Results.createRoute(entryId))
                            }
                        )
                    }
                    
                    composable(Screen.Settings.route) {
                        SettingsScreen(
                            onNavigateToHome = {
                                navController.navigate(Screen.Home.route) {
                                    popUpTo(Screen.Home.route) { inclusive = true }
                                }
                            },
                            onNavigateToHistory = {
                                navController.navigate(Screen.History.route) {
                                    popUpTo(Screen.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
