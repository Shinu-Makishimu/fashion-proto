package com.example.fashionapp.ui.screens.registration

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.fashionapp.data.model.*
import com.example.fashionapp.ui.components.*

@Composable
fun RegistrationScreen(
    navController: NavController,
    viewModel: RegistrationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (uiState) {
                is RegistrationUiState.Initial -> Step1UI(viewModel)
                is RegistrationUiState.Step2 -> Step2UI(viewModel)
                is RegistrationUiState.Step3 -> Step3UI(viewModel)
                is RegistrationUiState.Step4 -> Step4UI(viewModel)
                is RegistrationUiState.Step5 -> Step5UI(viewModel)
                is RegistrationUiState.Loading -> LoadingUI()
                is RegistrationUiState.Success -> SuccessUI(navController)
                is RegistrationUiState.Error -> ErrorUI((uiState as RegistrationUiState.Error).message)
            }
        }
    }
}

@Composable
fun Step1UI(viewModel: RegistrationViewModel) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Step 1: Basic Information", style = MaterialTheme.typography.headlineSmall)
        
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        
        Button(
            onClick = { viewModel.registerStep1(email, password) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Next")
        }
    }
}

@Composable
fun Step2UI(viewModel: RegistrationViewModel) {
    var bodyType by remember { mutableStateOf(BodyType.RECTANGLE) }
    var eyeColor by remember { mutableStateOf(EyeColor.BLUE) }
    var hairColor by remember { mutableStateOf(HairColor.BLONDE) }
    var height by remember { mutableStateOf("170") }
    var weight by remember { mutableStateOf("65") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Step 2: Physical Characteristics", style = MaterialTheme.typography.headlineSmall)
        
        EnumDropdown(
            label = "Body Type",
            options = BodyType.values(),
            selectedOption = bodyType,
            onOptionSelected = { bodyType = it }
        )
        
        EnumDropdown(
            label = "Eye Color",
            options = EyeColor.values(),
            selectedOption = eyeColor,
            onOptionSelected = { eyeColor = it }
        )
        
        EnumDropdown(
            label = "Hair Color",
            options = HairColor.values(),
            selectedOption = hairColor,
            onOptionSelected = { hairColor = it }
        )
        
        OutlinedTextField(
            value = height,
            onValueChange = { height = it },
            label = { Text("Height (cm)") },
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = weight,
            onValueChange = { weight = it },
            label = { Text("Weight (kg)") },
            modifier = Modifier.fillMaxWidth()
        )
        
        Button(
            onClick = {
                viewModel.registerStep2(
                    PhysicalCharacteristics(
                        bodyType = bodyType,
                        eyeColor = eyeColor,
                        hairColor = hairColor,
                        height = height.toFloatOrNull() ?: 170f,
                        weight = weight.toFloatOrNull() ?: 65f
                    )
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Next")
        }
    }
}

@Composable
fun Step3UI(viewModel: RegistrationViewModel) {
    var topsSize by remember { mutableStateOf(ClothingSize.M) }
    var bottomsSize by remember { mutableStateOf(ClothingSize.M) }
    var braSize by remember { mutableStateOf("34B") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Step 3: Clothing Sizes", style = MaterialTheme.typography.headlineSmall)
        
        EnumDropdown(
            label = "Tops Size",
            options = ClothingSize.values(),
            selectedOption = topsSize,
            onOptionSelected = { topsSize = it }
        )
        
        EnumDropdown(
            label = "Bottoms Size",
            options = ClothingSize.values(),
            selectedOption = bottomsSize,
            onOptionSelected = { bottomsSize = it }
        )
        
        OutlinedTextField(
            value = braSize,
            onValueChange = { braSize = it },
            label = { Text("Bra Size (e.g., 34B)") },
            modifier = Modifier.fillMaxWidth()
        )
        
        Button(
            onClick = {
                viewModel.registerStep3(
                    ClothingSizes(
                        topsSize = topsSize,
                        bottomsSize = bottomsSize,
                        braSize = braSize
                    )
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Next")
        }
    }
}

@Composable
fun Step4UI(viewModel: RegistrationViewModel) {
    var workFocus by remember { mutableStateOf(5f) }
    var freeTimeFocus by remember { mutableStateOf(5f) }
    var eveningFocus by remember { mutableStateOf(5f) }
    var budget by remember { mutableStateOf("500") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Step 4: Style Focus", style = MaterialTheme.typography.headlineSmall)
        
        RatingSlider(
            value = workFocus,
            onValueChange = { workFocus = it },
            label = "Work Focus"
        )
        
        RatingSlider(
            value = freeTimeFocus,
            onValueChange = { freeTimeFocus = it },
            label = "Free Time Focus"
        )
        
        RatingSlider(
            value = eveningFocus,
            onValueChange = { eveningFocus = it },
            label = "Evening Focus"
        )
        
        OutlinedTextField(
            value = budget,
            onValueChange = { budget = it },
            label = { Text("Monthly Budget") },
            modifier = Modifier.fillMaxWidth()
        )
        
        Button(
            onClick = {
                viewModel.registerStep4(
                    StyleFocus(
                        workFocus = workFocus.toInt(),
                        freeTimeFocus = freeTimeFocus.toInt(),
                        eveningFocus = eveningFocus.toInt(),
                        budgetPreference = budget.toIntOrNull() ?: 500
                    )
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Next")
        }
    }
}

@Composable
fun Step5UI(viewModel: RegistrationViewModel) {
    var excludedStyles by remember { mutableStateOf(listOf<String>()) }
    var excludedColors by remember { mutableStateOf(listOf<String>()) }

    val availableStyles = listOf(
        "Crop Tops", "Mini Skirts", "High Heels", "Skinny Jeans",
        "Oversized", "Formal Wear", "Athletic Wear"
    )

    val availableColors = listOf(
        "Neon", "Animal Print", "Floral", "Stripes", "Polka Dots",
        "Metallic", "Pastel"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Step 5: Style Exclusions", style = MaterialTheme.typography.headlineSmall)
        
        Text("Select styles to exclude:", style = MaterialTheme.typography.bodyLarge)
        ChipGroup(
            items = availableStyles,
            selectedItems = excludedStyles,
            onSelectionChanged = { excludedStyles = it }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text("Select colors/patterns to exclude:", style = MaterialTheme.typography.bodyLarge)
        ChipGroup(
            items = availableColors,
            selectedItems = excludedColors,
            onSelectionChanged = { excludedColors = it }
        )
        
        Button(
            onClick = {
                viewModel.registerStep5(
                    StyleExclusions(
                        excludedStyles = excludedStyles,
                        excludedColors = excludedColors
                    )
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Complete Registration")
        }
    }
}

@Composable
fun LoadingUI() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
fun SuccessUI(navController: NavController) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Registration Successful!")
        Button(onClick = { navController.navigate("home") }) {
            Text("Continue to Home")
        }
    }
}

@Composable
fun ErrorUI(message: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error
        )
    }
}
