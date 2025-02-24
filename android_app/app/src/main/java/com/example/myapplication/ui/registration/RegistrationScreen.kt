package com.example.myapplication.ui.registration

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.myapplication.viewmodel.RegistrationViewModel

private sealed class RegistrationStep(val title: String) {
    object Account : RegistrationStep("Create Account")
    object Physical : RegistrationStep("Physical Characteristics")
    object BodyType : RegistrationStep("Body Type")
    object StylePreferences : RegistrationStep("Style Preferences")
    object StyleExclusions : RegistrationStep("Style Exclusions")

    companion object {
        fun fromIndex(index: Int): RegistrationStep = when (index) {
            1 -> Account
            2 -> Physical
            3 -> BodyType
            4 -> StylePreferences
            else -> StyleExclusions
        }
    }
}

@Composable
private fun RegistrationConfirmationDialog(
    currentStep: RegistrationStep,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Confirm Information") },
        text = { 
            Text(
                when (currentStep) {
                    is RegistrationStep.Account -> "Are your login credentials correct?"
                    is RegistrationStep.Physical -> "Are your physical characteristics correct?"
                    is RegistrationStep.BodyType -> "Is this your body type?"
                    is RegistrationStep.StylePreferences -> "Are these your style preferences?"
                    is RegistrationStep.StyleExclusions -> "Are these your style exclusions correct? Ready to complete registration?"
                }
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    if (currentStep is RegistrationStep.StyleExclusions) 
                        "Yes, Complete Registration" 
                    else 
                        "Yes, Continue"
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("No, Let Me Review")
            }
        }
    )
}

@Composable
private fun NavigationButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    text: String
) {
    Button(
        onClick = onClick,
        modifier = modifier.width(160.dp),
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary
        )
    ) {
        Text(text)
    }
}

@Composable
fun RegistrationScreen(
    navController: NavController,
    viewModel: RegistrationViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    var stepIndex by remember { mutableStateOf(1) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    
    val currentStep = remember(stepIndex) { RegistrationStep.fromIndex(stepIndex) }

    if (showConfirmDialog) {
        RegistrationConfirmationDialog(
            currentStep = currentStep,
            onConfirm = {
                showConfirmDialog = false
                if (currentStep is RegistrationStep.StyleExclusions) {
                    // TODO: Call API to complete registration
                    navController.navigate("home") {
                        popUpTo("welcome") { inclusive = true }
                    }
                } else {
                    stepIndex++
                }
            },
            onDismiss = { showConfirmDialog = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = if (stepIndex > 1) {
                    { stepIndex-- }
                } else {
                    { navController.navigateUp() }
                }
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = if (stepIndex > 1) "Go back" else "Go back to welcome screen"
                )
            }

            Text(
                text = currentStep.title,
                style = MaterialTheme.typography.headlineMedium
            )

            // Spacer for alignment
            Box(modifier = Modifier.width(48.dp))
        }

        when (currentStep) {
            RegistrationStep.Account -> Step1Content(
                email = state.email,
                password = state.password,
                onEmailChange = { viewModel.updateEmail(it) },
                onPasswordChange = { viewModel.updatePassword(it) },
                onNext = { 
                    if (state.email.isNotBlank() && state.password.isNotBlank()) {
                        showConfirmDialog = true
                    }
                }
            )
            RegistrationStep.Physical -> Step2Content(
                height = state.height,
                weight = state.weight,
                eyeColor = state.eyeColor,
                hairColor = state.hairColor,
                onHeightChange = { viewModel.updateHeight(it) },
                onWeightChange = { viewModel.updateWeight(it) },
                onEyeColorChange = { viewModel.updateEyeColor(it) },
                onHairColorChange = { viewModel.updateHairColor(it) },
                onNext = { 
                    if (state.height.isNotBlank() && state.weight.isNotBlank()) {
                        showConfirmDialog = true
                    }
                }
            )
            RegistrationStep.BodyType -> BodyTypeSelectionStep(
                selectedBodyType = state.bodyType,
                onBodyTypeSelected = { 
                    viewModel.updateBodyType(it)
                    if (it.isNotBlank()) {
                        showConfirmDialog = true
                    }
                }
            )
            RegistrationStep.StylePreferences -> Step4Content(
                stylePreferences = state.stylePreferences,
                onStylePreferencesChange = { viewModel.updateStylePreferences(it) },
                onNext = { 
                    if (state.stylePreferences.isNotEmpty()) {
                        showConfirmDialog = true
                    }
                }
            )
            RegistrationStep.StyleExclusions -> Step5Content(
                styleExclusions = state.styleExclusions,
                onStyleExclusionsChange = { viewModel.updateStyleExclusions(it) },
                onFinish = { showConfirmDialog = true }
            )
        }
    }
}

@Composable
fun Step1Content(
    email: String,
    password: String,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text("Email") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        NavigationButton(
            onClick = onNext,
            text = "Next"
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Step2Content(
    height: String,
    weight: String,
    eyeColor: String,
    hairColor: String,
    onHeightChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onEyeColorChange: (String) -> Unit,
    onHairColorChange: (String) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Height Picker
        var heightExpanded by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = heightExpanded,
            onExpandedChange = { heightExpanded = !heightExpanded }
        ) {
            OutlinedTextField(
                value = height,
                onValueChange = {},
                readOnly = true,
                label = { Text("Height (cm)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = heightExpanded,
                onDismissRequest = { heightExpanded = false }
            ) {
                (150..200).forEach { h ->
                    DropdownMenuItem(
                        text = { Text("$h cm") },
                        onClick = {
                            onHeightChange("$h")
                            heightExpanded = false
                        }
                    )
                }
            }
        }

        // Weight Picker
        var weightExpanded by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = weightExpanded,
            onExpandedChange = { weightExpanded = !weightExpanded }
        ) {
            OutlinedTextField(
                value = weight,
                onValueChange = {},
                readOnly = true,
                label = { Text("Weight (kg)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = weightExpanded,
                onDismissRequest = { weightExpanded = false }
            ) {
                (40..120).forEach { w ->
                    DropdownMenuItem(
                        text = { Text("$w kg") },
                        onClick = {
                            onWeightChange("$w")
                            weightExpanded = false
                        }
                    )
                }
            }
        }

        // Eye Color Picker
        var eyeColorExpanded by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = eyeColorExpanded,
            onExpandedChange = { eyeColorExpanded = !eyeColorExpanded }
        ) {
            OutlinedTextField(
                value = eyeColor,
                onValueChange = {},
                readOnly = true,
                label = { Text("Eye Color") },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = eyeColorExpanded,
                onDismissRequest = { eyeColorExpanded = false }
            ) {
                listOf("Brown", "Blue", "Green", "Hazel", "Gray").forEach { color ->
                    DropdownMenuItem(
                        text = { Text(color) },
                        onClick = {
                            onEyeColorChange(color)
                            eyeColorExpanded = false
                        }
                    )
                }
            }
        }

        // Hair Color Picker
        var hairColorExpanded by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = hairColorExpanded,
            onExpandedChange = { hairColorExpanded = !hairColorExpanded }
        ) {
            OutlinedTextField(
                value = hairColor,
                onValueChange = {},
                readOnly = true,
                label = { Text("Hair Color") },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = hairColorExpanded,
                onDismissRequest = { hairColorExpanded = false }
            ) {
                listOf("Black", "Brown", "Blonde", "Red", "Gray").forEach { color ->
                    DropdownMenuItem(
                        text = { Text(color) },
                        onClick = {
                            onHairColorChange(color)
                            hairColorExpanded = false
                        }
                    )
                }
            }
        }

        NavigationButton(
            onClick = onNext,
            text = "Next"
        )
    }
}

@Composable
fun BodyTypeSelectionStep(
    selectedBodyType: String,
    onBodyTypeSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Select your body type:",
            style = MaterialTheme.typography.bodyLarge
        )

        listOf(
            "Triangle" to "Wider hips, narrower shoulders",
            "Inverted Triangle" to "Wider shoulders, narrower hips",
            "Rectangle" to "Straight up and down, balanced proportions",
            "Hourglass" to "Balanced top and bottom, defined waist"
        ).forEach { (type, description) ->
            OutlinedButton(
                onClick = { onBodyTypeSelected(type) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (selectedBodyType == type) 
                        MaterialTheme.colorScheme.primaryContainer 
                    else 
                        MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = type,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
fun Step4Content(
    stylePreferences: List<String>,
    onStylePreferencesChange: (List<String>) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "What's your preferred style?",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        val styleOptions = listOf(
            "Casual", "Business", "Formal", "Sporty", 
            "Bohemian", "Minimalist", "Vintage", "Streetwear",
            "Romantic", "Edgy"
        )

        styleOptions.forEach { style ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = stylePreferences.contains(style),
                    onCheckedChange = { checked ->
                        val newPreferences = if (checked) {
                            stylePreferences + style
                        } else {
                            stylePreferences - style
                        }
                        onStylePreferencesChange(newPreferences)
                    }
                )
                Text(
                    text = style,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            NavigationButton(
                onClick = onNext,
                text = "Next"
            )
        }
    }
}

@Composable
fun Step5Content(
    styleExclusions: List<String>,
    onStyleExclusionsChange: (List<String>) -> Unit,
    onFinish: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "What styles would you prefer to avoid?",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "(Optional) Select any styles you don't want to see",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        val styleOptions = listOf(
            "Overly Formal", "Too Casual", "Flashy", "Conservative", 
            "Vintage", "Ultra Modern", "Sporty", "Business Wear",
            "Bohemian", "Avant-garde"
        )

        styleOptions.forEach { style ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = styleExclusions.contains(style),
                    onCheckedChange = { checked ->
                        val newExclusions = if (checked) {
                            styleExclusions + style
                        } else {
                            styleExclusions - style
                        }
                        onStyleExclusionsChange(newExclusions)
                    }
                )
                Text(
                    text = style,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
        ) {
            NavigationButton(
                onClick = onFinish,
                text = "Complete Registration"
            )
        }
    }
}
