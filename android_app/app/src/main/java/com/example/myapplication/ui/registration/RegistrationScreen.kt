@file:OptIn(ExperimentalMaterial3Api::class)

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
    object Account : RegistrationStep("Account")
    object Physical : RegistrationStep("Physical")
    object BodyType : RegistrationStep("Body Type")
    object ClothingSize : RegistrationStep("Clothing Size")
    object StylePreferences : RegistrationStep("Style Preferences")
    object StyleExclusions : RegistrationStep("Style Exclusions")

    companion object {
        fun nextStep(current: RegistrationStep): RegistrationStep = when (current) {
            Account -> Physical
            Physical -> BodyType
            BodyType -> ClothingSize
            ClothingSize -> StylePreferences
            StylePreferences -> StyleExclusions
            StyleExclusions -> StyleExclusions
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
                    RegistrationStep.Account -> "Are your login credentials correct?"
                    RegistrationStep.Physical -> "Are your physical characteristics correct?"
                    RegistrationStep.BodyType -> "Is this your body type?"
                    RegistrationStep.ClothingSize -> "Is this your clothing size?"
                    RegistrationStep.StylePreferences -> "Are these your style preferences?"
                    RegistrationStep.StyleExclusions -> "Are these your style exclusions correct? Ready to complete registration?"
                }
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    if (currentStep == RegistrationStep.StyleExclusions) 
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
    viewModel: RegistrationViewModel = viewModel(),
    onRegistrationComplete: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var currentStep by remember { mutableStateOf<RegistrationStep>(RegistrationStep.Account) }
    var showConfirmDialog by remember { mutableStateOf(false) }

    if (state.registrationComplete) {
        LaunchedEffect(Unit) {
            onRegistrationComplete()
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        when (currentStep) {
            RegistrationStep.Account -> {
                Step1Content(
                    email = state.email,
                    password = state.password,
                    onEmailChange = { viewModel.updateField("email", it) },
                    onPasswordChange = { viewModel.updateField("password", it) },
                    onNext = { showConfirmDialog = true }
                )
            }
            RegistrationStep.Physical -> {
                Step2Content(
                    height = state.height,
                    weight = state.weight,
                    eyeColor = state.eyeColor,
                    hairColor = state.hairColor,
                    onHeightChange = { viewModel.updateField("height", it) },
                    onWeightChange = { viewModel.updateField("weight", it) },
                    onEyeColorChange = { viewModel.updateField("eyeColor", it) },
                    onHairColorChange = { viewModel.updateField("hairColor", it) },
                    onNext = { showConfirmDialog = true }
                )
            }
            RegistrationStep.BodyType -> {
                BodyTypeSelectionStep(
                    selectedBodyType = state.bodyType,
                    onBodyTypeSelected = { viewModel.updateField("bodyType", it) },
                    onNext = { showConfirmDialog = true }
                )
            }
            RegistrationStep.ClothingSize -> {
                Step3Content(
                    topsSize = state.topsSize,
                    bottomsSize = state.bottomsSize,
                    braSize = state.braSize,
                    onTopsChange = { viewModel.updateField("topsSize", it) },
                    onBottomsChange = { viewModel.updateField("bottomsSize", it) },
                    onBraChange = { viewModel.updateField("braSize", it) },
                    onNext = { showConfirmDialog = true }
                )
            }
            RegistrationStep.StylePreferences -> {
                Step4Content(
                    workFocus = state.workFocus,
                    freeTimeFocus = state.freeTimeFocus,
                    eveningFocus = state.eveningFocus,
                    budgetPreference = state.budgetPreference,
                    onWorkFocusChange = { viewModel.updateNumericField("workFocus", it) },
                    onFreeTimeFocusChange = { viewModel.updateNumericField("freeTimeFocus", it) },
                    onEveningFocusChange = { viewModel.updateNumericField("eveningFocus", it) },
                    onBudgetPreferenceChange = { viewModel.updateNumericField("budgetPreference", it) },
                    onNext = { showConfirmDialog = true }
                )
            }
            RegistrationStep.StyleExclusions -> {
                Step5Content(
                    excludedStyles = state.excludedStyles,
                    excludedColors = state.excludedColors,
                    onExcludedStylesChange = viewModel::updateExcludedStyles,
                    onExcludedColorsChange = viewModel::updateExcludedColors,
                    onFinish = { showConfirmDialog = true }
                )
            }
        }
    }

    if (showConfirmDialog) {
        RegistrationConfirmationDialog(
            currentStep = currentStep,
            onConfirm = {
                showConfirmDialog = false
                if (currentStep == RegistrationStep.StyleExclusions) {
                    viewModel.submitRegistration(onRegistrationComplete)
                } else {
                    currentStep = RegistrationStep.nextStep(currentStep)
                }
            },
            onDismiss = { showConfirmDialog = false }
        )
    }

    if (state.error != null) {
        AlertDialog(
            onDismissRequest = viewModel::clearError,
            title = { Text("Error") },
            text = { Text(state.error!!) },
            confirmButton = {
                TextButton(onClick = viewModel::clearError) {
                    Text("OK")
                }
            }
        )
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
                            onHeightChange(h.toString())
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
                            onWeightChange(w.toString())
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
fun Step3Content(
    topsSize: String,
    bottomsSize: String,
    braSize: String,
    onTopsChange: (String) -> Unit,
    onBottomsChange: (String) -> Unit,
    onBraChange: (String) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Tops Size Picker
        var topsExpanded by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = topsExpanded,
            onExpandedChange = { topsExpanded = !topsExpanded }
        ) {
            OutlinedTextField(
                value = topsSize,
                onValueChange = {},
                readOnly = true,
                label = { Text("Tops Size") },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = topsExpanded,
                onDismissRequest = { topsExpanded = false }
            ) {
                listOf("XS", "S", "M", "L", "XL", "XXL").forEach { size ->
                    DropdownMenuItem(
                        text = { Text(size) },
                        onClick = {
                            onTopsChange(size)
                            topsExpanded = false
                        }
                    )
                }
            }
        }

        // Bottoms Size Picker
        var bottomsExpanded by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = bottomsExpanded,
            onExpandedChange = { bottomsExpanded = !bottomsExpanded }
        ) {
            OutlinedTextField(
                value = bottomsSize,
                onValueChange = {},
                readOnly = true,
                label = { Text("Bottoms Size") },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = bottomsExpanded,
                onDismissRequest = { bottomsExpanded = false }
            ) {
                listOf("XS", "S", "M", "L", "XL", "XXL").forEach { size ->
                    DropdownMenuItem(
                        text = { Text(size) },
                        onClick = {
                            onBottomsChange(size)
                            bottomsExpanded = false
                        }
                    )
                }
            }
        }

        // Bra Size (Optional)
        OutlinedTextField(
            value = braSize,
            onValueChange = onBraChange,
            label = { Text("Bra Size (Optional)") },
            modifier = Modifier.fillMaxWidth()
        )

        NavigationButton(
            onClick = onNext,
            text = "Next"
        )
    }
}

@Composable
fun BodyTypeSelectionStep(
    selectedBodyType: String,
    onBodyTypeSelected: (String) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Select your body type",
            style = MaterialTheme.typography.headlineSmall
        )
        
        Text(
            text = "This helps us recommend clothes that flatter your shape",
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

        NavigationButton(
            onClick = onNext,
            text = "Next",
            enabled = selectedBodyType.isNotEmpty()
        )
    }
}

@Composable
fun ClothingSizeSelectionStep(
    selectedClothingSize: String,
    onClothingSizeSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Select your clothing size:",
            style = MaterialTheme.typography.bodyLarge
        )

        var expanded by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = selectedClothingSize,
                onValueChange = {},
                readOnly = true,
                label = { Text("Clothing Size") },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                listOf(
                    "XS" to "Extra Small",
                    "S" to "Small",
                    "M" to "Medium",
                    "L" to "Large",
                    "XL" to "Extra Large",
                    "XXL" to "Double Extra Large"
                ).forEach { (size, description) ->
                    DropdownMenuItem(
                        text = { Text(description) },
                        onClick = {
                            onClothingSizeSelected(size)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun Step4Content(
    workFocus: Int,
    freeTimeFocus: Int,
    eveningFocus: Int,
    budgetPreference: Int,
    onWorkFocusChange: (Int) -> Unit,
    onFreeTimeFocusChange: (Int) -> Unit,
    onEveningFocusChange: (Int) -> Unit,
    onBudgetPreferenceChange: (Int) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Style Focus",
            style = MaterialTheme.typography.headlineMedium
        )

        // Work Focus Slider
        Text("Work Focus")
        Slider(
            value = workFocus.toFloat(),
            onValueChange = { onWorkFocusChange(it.toInt()) },
            valueRange = 1f..10f,
            steps = 8
        )

        // Free Time Focus Slider
        Text("Free Time Focus")
        Slider(
            value = freeTimeFocus.toFloat(),
            onValueChange = { onFreeTimeFocusChange(it.toInt()) },
            valueRange = 1f..10f,
            steps = 8
        )

        // Evening Focus Slider
        Text("Evening Focus")
        Slider(
            value = eveningFocus.toFloat(),
            onValueChange = { onEveningFocusChange(it.toInt()) },
            valueRange = 1f..10f,
            steps = 8
        )

        // Budget Preference
        OutlinedTextField(
            value = budgetPreference.toString(),
            onValueChange = { 
                it.toIntOrNull()?.let { value ->
                    if (value > 0) onBudgetPreferenceChange(value)
                }
            },
            label = { Text("Monthly Budget") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        NavigationButton(
            onClick = onNext,
            text = "Next"
        )
    }
}

@Composable
fun Step5Content(
    excludedStyles: List<String>,
    excludedColors: List<String>,
    onExcludedStylesChange: (List<String>) -> Unit,
    onExcludedColorsChange: (List<String>) -> Unit,
    onFinish: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Style Exclusions",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Select styles you want to exclude:",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 16.dp)
        )
        
        Column {
            listOf(
                "Casual", "Business", "Formal", "Sporty",
                "Bohemian", "Minimalist", "Vintage", "Streetwear"
            ).forEach { style ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = excludedStyles.contains(style),
                        onCheckedChange = { checked ->
                            if (checked) {
                                onExcludedStylesChange(excludedStyles + listOf(style))
                            } else {
                                onExcludedStylesChange(excludedStyles.filter { it != style })
                            }
                        }
                    )
                    Text(text = style)
                }
            }
        }

        Text(
            text = "Select colors you want to exclude:",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 16.dp)
        )
        
        Column {
            listOf(
                "Black", "White", "Red", "Blue", "Green",
                "Yellow", "Purple", "Pink", "Orange", "Brown"
            ).forEach { color ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = excludedColors.contains(color),
                        onCheckedChange = { checked ->
                            if (checked) {
                                onExcludedColorsChange(excludedColors + listOf(color))
                            } else {
                                onExcludedColorsChange(excludedColors.filter { it != color })
                            }
                        }
                    )
                    Text(text = color)
                }
            }
        }

        var showConfirmDialog by remember { mutableStateOf(false) }

        Button(
            onClick = { showConfirmDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text("Finish Registration")
        }

        if (showConfirmDialog) {
            AlertDialog(
                onDismissRequest = { showConfirmDialog = false },
                title = { Text("Confirm Registration") },
                text = { Text("Are you sure you want to complete registration with your selected preferences?") },
                confirmButton = {
                    TextButton(onClick = {
                        showConfirmDialog = false
                        onFinish()
                    }) {
                        Text("Yes")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showConfirmDialog = false }) {
                        Text("No")
                    }
                }
            )
        }
    }
}
