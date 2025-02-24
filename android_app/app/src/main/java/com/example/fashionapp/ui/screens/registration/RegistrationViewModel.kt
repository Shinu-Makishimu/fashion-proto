package com.example.fashionapp.ui.screens.registration

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fashionapp.data.model.*
import com.example.fashionapp.data.repository.RegistrationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegistrationViewModel @Inject constructor(
    private val repository: RegistrationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<RegistrationUiState>(RegistrationUiState.Initial)
    val uiState: StateFlow<RegistrationUiState> = _uiState

    var currentEmail by mutableStateOf("")
        private set

    fun registerStep1(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = RegistrationUiState.Loading
            repository.registerStep1(UserAuth(email, password))
                .onSuccess { email ->
                    currentEmail = email
                    _uiState.value = RegistrationUiState.Step2
                }
                .onFailure { error ->
                    _uiState.value = RegistrationUiState.Error(error.message ?: "Registration failed")
                }
        }
    }

    fun registerStep2(characteristics: PhysicalCharacteristics) {
        viewModelScope.launch {
            _uiState.value = RegistrationUiState.Loading
            repository.registerStep2(currentEmail, characteristics)
                .onSuccess {
                    _uiState.value = RegistrationUiState.Step3
                }
                .onFailure { error ->
                    _uiState.value = RegistrationUiState.Error(error.message ?: "Step 2 failed")
                }
        }
    }

    fun registerStep3(sizes: ClothingSizes) {
        viewModelScope.launch {
            _uiState.value = RegistrationUiState.Loading
            repository.registerStep3(currentEmail, sizes)
                .onSuccess {
                    _uiState.value = RegistrationUiState.Step4
                }
                .onFailure { error ->
                    _uiState.value = RegistrationUiState.Error(error.message ?: "Step 3 failed")
                }
        }
    }

    fun registerStep4(styleFocus: StyleFocus) {
        viewModelScope.launch {
            _uiState.value = RegistrationUiState.Loading
            repository.registerStep4(currentEmail, styleFocus)
                .onSuccess {
                    _uiState.value = RegistrationUiState.Step5
                }
                .onFailure { error ->
                    _uiState.value = RegistrationUiState.Error(error.message ?: "Step 4 failed")
                }
        }
    }

    fun registerStep5(exclusions: StyleExclusions) {
        viewModelScope.launch {
            _uiState.value = RegistrationUiState.Loading
            repository.registerStep5(currentEmail, exclusions)
                .onSuccess {
                    _uiState.value = RegistrationUiState.Success
                }
                .onFailure { error ->
                    _uiState.value = RegistrationUiState.Error(error.message ?: "Step 5 failed")
                }
        }
    }
}

sealed class RegistrationUiState {
    object Initial : RegistrationUiState()
    object Loading : RegistrationUiState()
    object Step2 : RegistrationUiState()
    object Step3 : RegistrationUiState()
    object Step4 : RegistrationUiState()
    object Step5 : RegistrationUiState()
    object Success : RegistrationUiState()
    data class Error(val message: String) : RegistrationUiState()
}
