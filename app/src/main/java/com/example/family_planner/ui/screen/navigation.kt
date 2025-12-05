package com.example.family_planner.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.family_planner.ui.screen.onboarding.OnboardingScreen
import com.example.family_planner.ui.screen.login.LoginScreen
import com.example.family_planner.ui.screen.register.RegisterScreen
import com.example.family_planner.ui.screen.home.HomeScreen
import com.example.family_planner.ui.screen.calendar.CalendarScreen
import com.example.family_planner.ui.screen.activities.ActivitiesScreen
import com.example.family_planner.ui.screen.map.MapScreen
import com.example.family_planner.ui.screen.weather.WeatherScreen
import com.example.family_planner.ui.screen.notifications.NotificationsScreen
import com.example.family_planner.ui.screen.settings.SettingsScreen
import com.example.family_planner.ui.screen.profile.ProfileScreen

sealed class Screen(val route: String) {
    object OnBoarding : Screen("onboarding")
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Calendar : Screen("calendar")
    object Activities : Screen("activities")
    object Map : Screen("map")
    object Weather : Screen("weather")
    object Notifications : Screen("notifications")
    object Settings : Screen("settings")
    object Profile : Screen("profile")
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.OnBoarding.route
    ) {
        composable(Screen.OnBoarding.route) {
            OnboardingScreen(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.OnBoarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onNavigate = { route ->
                    when(route) {
                        "home" -> { /* Ya estamos en home */ }
                        "notifications" -> navController.navigate(Screen.Notifications.route)
                        "profile" -> navController.navigate(Screen.Profile.route)
                        "settings" -> navController.navigate(Screen.Settings.route)
                        "calendar" -> navController.navigate(Screen.Calendar.route)
                        "activities" -> navController.navigate(Screen.Activities.route)
                        "map" -> navController.navigate(Screen.Map.route)
                        "weather" -> navController.navigate(Screen.Weather.route)
                    }
                }
            )
        }

        composable(Screen.Calendar.route) {
            CalendarScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.Activities.route) {
            ActivitiesScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.Map.route) {
            MapScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.Weather.route) {
            WeatherScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.Notifications.route) {
            NotificationsScreen(
                onNavigate = { route ->
                    when(route) {
                        "home" -> navController.navigate(Screen.Home.route)
                        "notifications" -> { /* Ya estamos en notifications */ }
                        "profile" -> navController.navigate(Screen.Profile.route)
                        "settings" -> navController.navigate(Screen.Settings.route)
                        "calendar" -> navController.navigate(Screen.Calendar.route)
                        "activities" -> navController.navigate(Screen.Activities.route)
                        "map" -> navController.navigate(Screen.Map.route)
                        "weather" -> navController.navigate(Screen.Weather.route)
                    }
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigate = { route ->
                    when(route) {
                        "home" -> navController.navigate(Screen.Home.route)
                        "notifications" -> navController.navigate(Screen.Notifications.route)
                        "profile" -> navController.navigate(Screen.Profile.route)
                        "settings" -> { /* Ya estamos en settings */ }
                        "calendar" -> navController.navigate(Screen.Calendar.route)
                        "activities" -> navController.navigate(Screen.Activities.route)
                        "map" -> navController.navigate(Screen.Map.route)
                        "weather" -> navController.navigate(Screen.Weather.route)
                    }
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                onNavigate = { route ->
                    when(route) {
                        "home" -> navController.navigate(Screen.Home.route)
                        "notifications" -> navController.navigate(Screen.Notifications.route)
                        "profile" -> { /* Ya estamos en profile */ }
                        "settings" -> navController.navigate(Screen.Settings.route)
                        "calendar" -> navController.navigate(Screen.Calendar.route)
                        "activities" -> navController.navigate(Screen.Activities.route)
                        "map" -> navController.navigate(Screen.Map.route)
                        "weather" -> navController.navigate(Screen.Weather.route)
                    }
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}