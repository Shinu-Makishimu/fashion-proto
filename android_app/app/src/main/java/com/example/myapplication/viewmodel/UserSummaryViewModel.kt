package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserSummaryState(
    val topsSize: String = "",
    val bottomsSize: String = "",
    val braSize: String = "",
    val workFocus: Int = 5,
    val freeTimeFocus: Int = 5,
    val eveningFocus: Int = 5,
    val budgetPreference: Int = 1000,
    val excludedStyles: List<String> = emptyList(),
    val excludedColors: List<String> = emptyList()
)

class UserSummaryViewModel : ViewModel() {
    private val _state = MutableStateFlow(UserSummaryState())
    val state: StateFlow<UserSummaryState> = _state.asStateFlow()
}
