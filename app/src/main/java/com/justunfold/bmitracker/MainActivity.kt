package com.justunfold.bmitracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.justunfold.bmitracker.presentation.auth.LoginScreen
import com.justunfold.bmitracker.presentation.dashboard.DashboardScreen
import com.justunfold.bmitracker.presentation.history.HistoryScreen
import com.justunfold.bmitracker.presentation.onboarding.OnboardingScreen
import com.justunfold.bmitracker.presentation.profiles.ProfilesScreen
import com.justunfold.bmitracker.presentation.settings.SettingsScreen

enum class AppScreen {
    LOGIN, ONBOARDING, DASHBOARD, SETTINGS, HISTORY, PROFILES
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var currentScreen by remember { mutableStateOf(AppScreen.LOGIN) }

            when (currentScreen) {
                AppScreen.LOGIN -> LoginScreen(
                    onLoginSuccess = { currentScreen = AppScreen.DASHBOARD }
                )
                AppScreen.ONBOARDING -> OnboardingScreen(
                    onOnboardingComplete = { currentScreen = AppScreen.DASHBOARD }
                )
                AppScreen.DASHBOARD -> DashboardScreen(
                    onNavigateToSettings = { currentScreen = AppScreen.SETTINGS },
                    onNavigateToHistory = { currentScreen = AppScreen.HISTORY }
                )
                AppScreen.SETTINGS -> SettingsScreen(
                    onNavigateBack = { currentScreen = AppScreen.DASHBOARD }
                )
                AppScreen.HISTORY -> HistoryScreen(
                    onNavigateBack = { currentScreen = AppScreen.DASHBOARD }
                )
                AppScreen.PROFILES -> ProfilesScreen(
                    onNavigateBack = { currentScreen = AppScreen.DASHBOARD }
                )
            }
        }
    }
}