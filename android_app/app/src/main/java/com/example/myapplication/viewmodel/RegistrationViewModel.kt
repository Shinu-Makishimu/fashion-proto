package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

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
    val isLoading: Boolean = false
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
}
