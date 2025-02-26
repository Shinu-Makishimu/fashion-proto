package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.api.NetworkModule
import com.example.myapplication.api.UserProfileResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UserState(
    val email: String = "",
    val height: Float = 0f,
    val weight: Float = 0f,
    val eyeColor: String = "",
    val hairColor: String = "",
    val bodyType: String = "",
    val topsSize: String = "",
    val bottomsSize: String = "",
    val braSize: String = "",
    val workFocus: Int = 0,
    val freeTimeFocus: Int = 0,
    val eveningFocus: Int = 0,
    val budgetPreference: Int = 0,
    val excludedStyles: List<String> = emptyList(),
    val excludedColors: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class UserViewModel : ViewModel() {
    private val _userState = MutableStateFlow(UserState())
    val userState: StateFlow<UserState> = _userState.asStateFlow()

    private var authToken: String? = null
    private var userEmail: String? = null

    fun setAuthToken(token: String, email: String) {
        authToken = token
        userEmail = email
        fetchUserProfile()
    }

    fun clearError() {
        _userState.value = _userState.value.copy(error = null)
    }

    fun fetchUserProfile() {
        viewModelScope.launch {
            try {
                _userState.value = _userState.value.copy(isLoading = true)
                
                val token = authToken ?: throw Exception("No auth token")
                val email = userEmail ?: throw Exception("No user email")
                val response = NetworkModule.apiService.getCurrentUser("Bearer $token", email)
                
                if (response.isSuccessful) {
                    response.body()?.let { profile ->
                        _userState.value = UserState(
                            email = profile.email,
                            height = profile.height.toFloat(),
                            weight = profile.weight.toFloat(),
                            eyeColor = profile.eyeColor,
                            hairColor = profile.hairColor,
                            bodyType = profile.bodyType,
                            topsSize = profile.topsSize,
                            bottomsSize = profile.bottomsSize,
                            braSize = profile.braSize,
                            workFocus = profile.workFocus,
                            freeTimeFocus = profile.freeTimeFocus,
                            eveningFocus = profile.eveningFocus,
                            budgetPreference = profile.budgetPreference,
                            excludedStyles = profile.excludedStyles,
                            excludedColors = profile.excludedColors,
                            isLoading = false
                        )
                    } ?: throw Exception("Empty response")
                } else {
                    throw Exception("Failed to fetch user profile")
                }
            } catch (e: Exception) {
                _userState.value = _userState.value.copy(
                    isLoading = false,
                    error = e.message ?: "An error occurred"
                )
            }
        }
    }

    fun clearUser() {
        authToken = null
        userEmail = null
        _userState.value = UserState()
    }
}
