package com.suryashakti.presentation.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object Signup : Screen("signup")
    object Home : Screen("home")
    object Stats : Screen("stats")
    object Logs : Screen("logs")
    object AI : Screen("ai")
    object Profile : Screen("profile")
    object Notifications : Screen("notifications")
    object Settings : Screen("settings")
    object EnergyProfile : Screen("energy_profile")
    object PanelDetails : Screen("panel_details")
    object ElectricityRates : Screen("electricity_rates")
}
