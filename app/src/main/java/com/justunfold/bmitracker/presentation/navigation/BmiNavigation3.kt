package com.justunfold.bmitracker.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.justunfold.bmitracker.presentation.auth.LoginScreen
import com.justunfold.bmitracker.presentation.dashboard.DashboardScreen
import com.justunfold.bmitracker.presentation.history.HistoryScreen
import com.justunfold.bmitracker.presentation.onboarding.OnboardingScreen
import com.justunfold.bmitracker.presentation.profiles.ProfilesScreen
import com.justunfold.bmitracker.presentation.settings.SettingsScreen

// 1. Type-Safe Navigation 3 Screen Keys
sealed interface Screen {
    data object Login : Screen
    data object Onboarding : Screen
    data object Dashboard : Screen
    data object Settings : Screen
    data object History : Screen
    data object Profiles : Screen
}

// 2. Navigation 3 State Manager
class Nav3Controller(initialScreen: Screen) {
    val backStack = mutableStateListOf<Screen>(initialScreen)

    fun navigateTo(screen: Screen) {
        backStack.add(screen)
    }

    fun navigateAndPopUpTo(screen: Screen) {
        backStack.clear()
        backStack.add(screen)
    }

    fun popBackStack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.size - 1)
        }
    }
}

@Composable
fun rememberNav3Controller(initialScreen: Screen): Nav3Controller {
    return remember { Nav3Controller(initialScreen) }
}

// 3. Navigation 3 Display Host
@Composable
fun BmiNav3Host(
    navController: Nav3Controller
) {
    NavDisplay(
        backStack = navController.backStack,
        onBack = { navController.popBackStack() },
        entryProvider = { screen: Screen ->
            when (screen) {
                is Screen.Login -> NavEntry(screen) {
                    LoginScreen(
                        onLoginSuccess = {
                            navController.navigateAndPopUpTo(Screen.Dashboard)
                        }
                    )
                }

                is Screen.Onboarding -> NavEntry(screen) {
                    OnboardingScreen(
                        onOnboardingComplete = {
                            navController.navigateAndPopUpTo(Screen.Dashboard)
                        }
                    )
                }

                is Screen.Dashboard -> NavEntry(screen) {
                    DashboardScreen(
                        onNavigateToSettings = { navController.navigateTo(Screen.Settings) },
                        onNavigateToHistory = { navController.navigateTo(Screen.History) },
                        onNavigateToProfiles = { navController.navigateTo(Screen.Profiles) }
                    )
                }

                is Screen.Settings -> NavEntry(screen) {
                    SettingsScreen(
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                is Screen.History -> NavEntry(screen) {
                    HistoryScreen(
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                is Screen.Profiles -> NavEntry(screen) {
                    ProfilesScreen(
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
            }
        }
    )
}