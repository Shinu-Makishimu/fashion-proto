package com.example.fashionapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.fashionapp.ui.screens.registration.RegistrationScreen

@Composable
fun FashionAppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Registration.route
    ) {
        composable(Screen.Registration.route) {
            RegistrationScreen(navController)
        }
        // Add more screens here
    }
}

sealed class Screen(val route: String) {
    object Registration : Screen("registration")
    object Home : Screen("home")
    // Add more screens here
}
