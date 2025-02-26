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
    
    // Physical characteristics
    val bodyType: String = "",
    val eyeColor: String = "",
    val hairColor: String = "",
    val height: String = "",
    val weight: String = "",
    
    // Sizing
    val topsSize: String = "",
    val bottomsSize: String = "",
    val braSize: String = "",
    
    // Style preferences
    val workFocus: Int = 5,
    val freeTimeFocus: Int = 5,
    val eveningFocus: Int = 5,
    val budgetPreference: Int = 1000,
    
    // Exclusions
    val excludedStyles: List<String> = emptyList(),
    val excludedColors: List<String> = emptyList(),
    
    val error: String? = null,
    val isLoading: Boolean = false,
    val registrationComplete: Boolean = false
)

class RegistrationViewModel : ViewModel() {
    private val _state = MutableStateFlow(RegistrationState())
    val state: StateFlow<RegistrationState> = _state.asStateFlow()
    
    private val apiService = NetworkModule.apiService

    fun updateField(field: String, value: String) {
        _state.value = when (field) {
            "email" -> _state.value.copy(email = value)
            "password" -> _state.value.copy(password = value)
            "bodyType" -> _state.value.copy(bodyType = value)
            "eyeColor" -> _state.value.copy(eyeColor = value)
            "hairColor" -> _state.value.copy(hairColor = value)
            "height" -> _state.value.copy(height = value)
            "weight" -> _state.value.copy(weight = value)
            "topsSize" -> _state.value.copy(topsSize = value)
            "bottomsSize" -> _state.value.copy(bottomsSize = value)
            "braSize" -> _state.value.copy(braSize = value)
            else -> _state.value
        }
    }

    fun updateNumericField(field: String, value: Int) {
        _state.value = when (field) {
            "workFocus" -> _state.value.copy(workFocus = value)
            "freeTimeFocus" -> _state.value.copy(freeTimeFocus = value)
            "eveningFocus" -> _state.value.copy(eveningFocus = value)
            "budgetPreference" -> _state.value.copy(budgetPreference = value)
            else -> _state.value
        }
    }

    fun updateExcludedStyles(styles: List<String>) {
        _state.value = _state.value.copy(excludedStyles = styles)
    }

    fun updateExcludedColors(colors: List<String>) {
        _state.value = _state.value.copy(excludedColors = colors)
    }

    fun submitRegistration(onComplete: () -> Unit) {
        viewModelScope.launch {
            try {
                _state.value = _state.value.copy(isLoading = true, error = null)
                
                val request = UserRegistrationRequest(
                    email = state.value.email,
                    password = state.value.password,
                    bodyType = state.value.bodyType,
                    eyeColor = state.value.eyeColor,
                    hairColor = state.value.hairColor,
                    height = state.value.height.toFloatOrNull() ?: 0f,
                    weight = state.value.weight.toFloatOrNull() ?: 0f,
                    topsSize = state.value.topsSize,
                    bottomsSize = state.value.bottomsSize,
                    braSize = state.value.braSize,
                    workFocus = state.value.workFocus,
                    freeTimeFocus = state.value.freeTimeFocus,
                    eveningFocus = state.value.eveningFocus,
                    budgetPreference = state.value.budgetPreference,
                    excludedStyles = state.value.excludedStyles,
                    excludedColors = state.value.excludedColors
                )
                
                apiService.register(request)
                _state.value = _state.value.copy(registrationComplete = true)
                onComplete()
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            } finally {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
