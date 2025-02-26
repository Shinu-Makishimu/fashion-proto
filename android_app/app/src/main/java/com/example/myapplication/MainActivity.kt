package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.ui.registration.RegistrationScreen
import com.example.myapplication.ui.welcome.WelcomeScreen
import com.example.myapplication.ui.login.LoginScreen

@Composable
fun HomeScreen() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Welcome to Fashion App!")
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            NavHost(navController = navController, startDestination = "welcome") {
                composable("welcome") {
                    WelcomeScreen(
                        onSignUpClick = {
                            navController.navigate("registration")
                        },
                        onLoginClick = {
                            navController.navigate("login")
                        }
                    )
                }
                composable("registration") {
                    RegistrationScreen(
                        onRegistrationComplete = {
                            navController.navigate("welcome") {
                                popUpTo("welcome") { inclusive = true }
                            }
                        }
                    )
                }
                composable("login") {
                    com.example.myapplication.ui.login.LoginScreen(
                        onLoginClick = { email: String, password: String ->
                            navController.navigate("home") {
                                popUpTo("welcome") { inclusive = true }
                            }
                        }
                    )
                }
                composable("home") {
                    HomeScreen()
                }
            }
        }
    }
}