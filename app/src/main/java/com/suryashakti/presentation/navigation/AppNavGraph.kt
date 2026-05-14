package com.suryashakti.presentation.navigation

import androidx.compose.animation.*
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.suryashakti.presentation.screens.ai.AIScreen
import com.suryashakti.presentation.screens.auth.LoginScreen
import com.suryashakti.presentation.screens.auth.SignupScreen
import com.suryashakti.presentation.screens.home.HomeScreen
import com.suryashakti.presentation.screens.logs.LogsScreen
import com.suryashakti.presentation.screens.onboarding.OnboardingScreen
import com.suryashakti.presentation.screens.profile.EnergyProfileScreen
import com.suryashakti.presentation.screens.profile.ElectricityRatesScreen
import com.suryashakti.presentation.screens.profile.PanelDetailsScreen
import com.suryashakti.presentation.screens.profile.ProfileScreen
import com.suryashakti.presentation.screens.splash.SplashScreen
import com.suryashakti.presentation.screens.stats.StatsScreen
import com.suryashakti.presentation.screens.notifications.NotificationsScreen
import com.suryashakti.presentation.screens.settings.SettingsScreen


@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        enterTransition = { fadeIn() + slideInHorizontally { it / 4 } },
        exitTransition = { fadeOut() + slideOutHorizontally { -it / 4 } },
        popEnterTransition = { fadeIn() + slideInHorizontally { -it / 4 } },
        popExitTransition = { fadeOut() + slideOutHorizontally { it / 4 } }
    ) {
        composable(Screen.Splash.route) { SplashScreen(navController = navController) }
        composable(Screen.Onboarding.route) { OnboardingScreen(navController = navController) }
        composable(Screen.Login.route) { LoginScreen(navController = navController) }
        composable(Screen.Signup.route) { SignupScreen(navController = navController) }
        composable(Screen.Home.route) { HomeScreen(navController = navController) }
        composable(Screen.Stats.route) { StatsScreen(navController = navController) }
        composable(Screen.Logs.route) { LogsScreen(navController = navController) }
        composable(Screen.AI.route) { AIScreen(navController = navController) }
        composable(Screen.Profile.route) { ProfileScreen(navController = navController) }
        composable(Screen.Notifications.route) { NotificationsScreen(navController = navController) }
        composable(Screen.Settings.route) { SettingsScreen(navController = navController) }
        composable(Screen.EnergyProfile.route) { EnergyProfileScreen(navController = navController) }
        composable(Screen.PanelDetails.route) { PanelDetailsScreen(navController = navController) }
        composable(Screen.ElectricityRates.route) { ElectricityRatesScreen(navController = navController) }
    }
}
