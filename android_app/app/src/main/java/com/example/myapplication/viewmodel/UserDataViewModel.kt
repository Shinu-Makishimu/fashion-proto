package com.example.myapplication.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.api.ApiService
import com.example.myapplication.api.UserProfileResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

class UserDataViewModel : ViewModel() {
    private val _userState = MutableStateFlow<UserState>(UserState.Loading)
    val userState: StateFlow<UserState> = _userState

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    private val apiService = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:8000/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)

    private var authToken: String? = null
    private var userEmail: String? = null

    fun setAuthToken(token: String, email: String) {
        Log.d("UserDataViewModel", "Setting auth token for email: $email")
        authToken = token.trim()
        if (!token.startsWith("bearer ", ignoreCase = true)) {
            authToken = "Bearer $token"
        }
        userEmail = email
        Log.d("UserDataViewModel", "Formatted auth token: $authToken")
        loadUserData()
    }

    private fun loadUserData() {
        viewModelScope.launch {
            _userState.value = UserState.Loading
            try {
                val token = authToken ?: throw Exception("No auth token")
                val email = userEmail ?: throw Exception("No user email")
                Log.d("UserDataViewModel", "Making API call with token: $token for email: $email")
                val response = apiService.getCurrentUser(token, email)
                Log.d("UserDataViewModel", "API response code: ${response.code()}")
                
                if (response.isSuccessful && response.body() != null) {
                    Log.d("UserDataViewModel", "API call successful")
                    _userState.value = UserState.Success(response.body()!!)
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e("UserDataViewModel", "API call failed. Error body: $errorBody")
                    _userState.value = UserState.Error("Failed to load user data: ${response.code()} - $errorBody")
                }
            } catch (e: Exception) {
                Log.e("UserDataViewModel", "Exception in loadUserData", e)
                _userState.value = UserState.Error(e.message ?: "Unknown error")
            }
        }
    }

    sealed class UserState {
        object Loading : UserState()
        data class Success(val user: UserProfileResponse) : UserState()
        data class Error(val message: String) : UserState()
    }
}
