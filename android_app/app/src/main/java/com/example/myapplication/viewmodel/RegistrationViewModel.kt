package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.api.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RegistrationState(
    val email: String = "",
    val password: String = "",
    val height: String = "",
    val weight: String = "",
    val bodyType: String = "",
    val eyeColor: String = "",
    val hairColor: String = "",
    val shirtSize: String = "",
    val pantsSize: String = "",
    val shoeSize: String = "",
    val stylePreferences: List<String> = emptyList(),
    val styleExclusions: List<String> = emptyList(),
    val error: String? = null,
    val isLoading: Boolean = false,
    val registrationComplete: Boolean = false
)

class RegistrationViewModel : ViewModel() {
    private val _state = MutableStateFlow(RegistrationState())
    val state: StateFlow<RegistrationState> = _state.asStateFlow()

    fun updateEmail(email: String) {
        _state.value = _state.value.copy(email = email)
    }

    fun updatePassword(password: String) {
        _state.value = _state.value.copy(password = password)
    }

    fun updateHeight(height: String) {
        _state.value = _state.value.copy(height = height)
    }

    fun updateWeight(weight: String) {
        _state.value = _state.value.copy(weight = weight)
    }

    fun updateBodyType(bodyType: String) {
        _state.value = _state.value.copy(bodyType = bodyType)
    }

    fun updateEyeColor(eyeColor: String) {
        _state.value = _state.value.copy(eyeColor = eyeColor)
    }

    fun updateHairColor(hairColor: String) {
        _state.value = _state.value.copy(hairColor = hairColor)
    }

    fun updateShirtSize(shirtSize: String) {
        _state.value = _state.value.copy(shirtSize = shirtSize)
    }

    fun updatePantsSize(pantsSize: String) {
        _state.value = _state.value.copy(pantsSize = pantsSize)
    }

    fun updateShoeSize(shoeSize: String) {
        _state.value = _state.value.copy(shoeSize = shoeSize)
    }

    fun updateStylePreferences(preferences: List<String>) {
        _state.value = _state.value.copy(stylePreferences = preferences)
    }

    fun updateStyleExclusions(exclusions: List<String>) {
        _state.value = _state.value.copy(styleExclusions = exclusions)
    }

    fun setError(error: String?) {
        _state.value = _state.value.copy(error = error)
    }

    fun setLoading(isLoading: Boolean) {
        _state.value = _state.value.copy(isLoading = isLoading)
    }

    fun submitRegistration() {
        viewModelScope.launch {
            try {
                setLoading(true)
                
                // Step 1: Register credentials
                val step1Response = NetworkModule.apiService.registerStep1(
                    UserAuthRequest(
                        email = state.value.email,
                        password = state.value.password
                    )
                )
                if (!step1Response.isSuccessful) {
                    throw Exception("Failed to register credentials")
                }

                // Step 2: Physical characteristics
                val step2Response = NetworkModule.apiService.registerStep2(
                    email = state.value.email,
                    request = PhysicalCharacteristicsRequest(
                        bodyType = state.value.bodyType,
                        eyeColor = state.value.eyeColor,
                        hairColor = state.value.hairColor,
                        height = state.value.height.toFloatOrNull() ?: 0f,
                        weight = state.value.weight.toFloatOrNull() ?: 0f
                    )
                )
                if (!step2Response.isSuccessful) {
                    throw Exception("Failed to register physical characteristics")
                }

                // Step 3: Clothing sizes
                val step3Response = NetworkModule.apiService.registerStep3(
                    email = state.value.email,
                    request = ClothingSizesRequest(
                        topsSize = state.value.shirtSize,
                        bottomsSize = state.value.pantsSize,
                        braSize = "" // Optional, can be added later if needed
                    )
                )
                if (!step3Response.isSuccessful) {
                    throw Exception("Failed to register clothing sizes")
                }

                // Step 4: Style preferences
                val step4Response = NetworkModule.apiService.registerStep4(
                    email = state.value.email,
                    request = StyleFocusRequest(
                        workFocus = 1, // Default values, can be customized later
                        freeTimeFocus = 1,
                        eveningFocus = 1,
                        budgetPreference = 1
                    )
                )
                if (!step4Response.isSuccessful) {
                    throw Exception("Failed to register style preferences")
                }

                // Step 5: Style exclusions
                val step5Response = NetworkModule.apiService.registerStep5(
                    email = state.value.email,
                    request = StyleExclusionsRequest(
                        excludedStyles = state.value.styleExclusions,
                        excludedColors = emptyList() // Can be added later if needed
                    )
                )
                if (!step5Response.isSuccessful) {
                    throw Exception("Failed to register style exclusions")
                }

                // Registration successful
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = null,
                    registrationComplete = true
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Registration failed"
                )
            }
        }
    }
}
