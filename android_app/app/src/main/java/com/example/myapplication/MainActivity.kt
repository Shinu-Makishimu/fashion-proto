package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.ui.registration.RegistrationScreen
import com.example.myapplication.ui.welcome.WelcomeScreen
import com.example.myapplication.ui.userdata.UserDataScreen
import com.example.myapplication.ui.login.LoginScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.viewmodel.UserDataViewModel

@Composable
fun HomeScreen(
    onShowMyDataClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome to Fashion App!",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        Button(
            onClick = onShowMyDataClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
        ) {
            Text("Show My Data")
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            val userDataViewModel: UserDataViewModel = viewModel()
            var authToken by remember { mutableStateOf<String?>(null) }
            var userEmail by remember { mutableStateOf<String?>(null) }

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
                    LoginScreen(
                        onLoginClick = { email, token ->
                            authToken = token
                            userEmail = email
                            userDataViewModel.setAuthToken(token, email)
                            navController.navigate("home") {
                                popUpTo("welcome") { inclusive = true }
                            }
                        }
                    )
                }
                composable("home") {
                    HomeScreen(
                        onShowMyDataClick = {
                            navController.navigate("userdata")
                        }
                    )
                }
                composable("userdata") {
                    if (authToken != null && userEmail != null) {
                        UserDataScreen(
                            onBackClick = {
                                navController.navigate("home")
                            },
                            email = userEmail!!,
                            token = authToken!!
                        )
                    } else {
                        LaunchedEffect(Unit) {
                            navController.navigate("login") {
                                popUpTo("welcome") { inclusive = true }
                            }
                        }
                    }
                }
            }
        }
    }
}