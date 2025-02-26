package com.example.myapplication.ui.userdata

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.viewmodel.UserDataViewModel

@Composable
fun UserDataScreen(
    onBackClick: () -> Unit,
    email: String,
    token: String,
    viewModel: UserDataViewModel = viewModel()
) {
    val userState by viewModel.userState.collectAsState()
    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel.setAuthToken(token, email)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Top bar with back button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = onBackClick) {
                Text("Back")
            }
            Text(
                text = "My Profile Data",
                style = MaterialTheme.typography.headlineMedium
            )
            // Empty box for alignment
            Box(modifier = Modifier.width(64.dp))
        }

        when (val state = userState) {
            is UserDataViewModel.UserState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is UserDataViewModel.UserState.Error -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Error: ${state.message}",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { viewModel.setAuthToken(token, email) }) {
                        Text("Retry")
                    }
                }
            }
            is UserDataViewModel.UserState.Success -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                ) {
                    with(state.user) {
                        SectionTitle("Basic Information")
                        DataRow("Email", email)
                        DataRow("Height", "$height cm")
                        DataRow("Weight", "$weight kg")
                        DataRow("Body Type", bodyType)
                        
                        SectionTitle("Physical Characteristics")
                        DataRow("Eye Color", eyeColor)
                        DataRow("Hair Color", hairColor)
                        
                        SectionTitle("Size Information")
                        DataRow("Tops Size", topsSize)
                        DataRow("Bottoms Size", bottomsSize)
                        DataRow("Bra Size", braSize)
                        
                        SectionTitle("Style Preferences")
                        DataRow("Work Focus", workFocus.toString())
                        DataRow("Free Time Focus", freeTimeFocus.toString())
                        DataRow("Evening Focus", eveningFocus.toString())
                        DataRow("Budget Preference", budgetPreference.toString())
                        
                        SectionTitle("Exclusions")
                        DataRow("Excluded Styles", excludedStyles.joinToString(", "))
                        DataRow("Excluded Colors", excludedColors.joinToString(", "))
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(vertical = 16.dp)
    )
}

@Composable
private fun DataRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
