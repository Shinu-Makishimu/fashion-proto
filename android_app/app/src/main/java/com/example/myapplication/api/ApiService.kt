package com.example.myapplication.api

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.*
import com.example.myapplication.api.model.LoginRequest
import com.example.myapplication.api.model.LoginResponse

data class UserRegistrationRequest(
    val email: String,
    val password: String,
    @SerializedName("body_type") val bodyType: String,
    @SerializedName("eye_color") val eyeColor: String,
    @SerializedName("hair_color") val hairColor: String,
    val height: Float,
    val weight: Float,
    @SerializedName("tops_size") val topsSize: String,
    @SerializedName("bottoms_size") val bottomsSize: String,
    @SerializedName("bra_size") val braSize: String,
    @SerializedName("work_focus") val workFocus: Int,
    @SerializedName("free_time_focus") val freeTimeFocus: Int,
    @SerializedName("evening_focus") val eveningFocus: Int,
    @SerializedName("budget_preference") val budgetPreference: Int,
    @SerializedName("excluded_styles") val excludedStyles: List<String>,
    @SerializedName("excluded_colors") val excludedColors: List<String>
)

data class UserProfileResponse(
    val email: String,
    val height: Float,
    val weight: Float,
    @SerializedName("body_type") val bodyType: String,
    @SerializedName("eye_color") val eyeColor: String,
    @SerializedName("hair_color") val hairColor: String,
    @SerializedName("tops_size") val topsSize: String,
    @SerializedName("bottoms_size") val bottomsSize: String,
    @SerializedName("bra_size") val braSize: String,
    @SerializedName("work_focus") val workFocus: Int,
    @SerializedName("free_time_focus") val freeTimeFocus: Int,
    @SerializedName("evening_focus") val eveningFocus: Int,
    @SerializedName("budget_preference") val budgetPreference: Int,
    @SerializedName("excluded_styles") val excludedStyles: List<String>,
    @SerializedName("excluded_colors") val excludedColors: List<String>
)

interface ApiService {
    @POST("/register")
    suspend fun register(@Body request: UserRegistrationRequest): Response<Unit>

    @POST("/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("/auth/profile/{email}")
    suspend fun getCurrentUser(
        @Header("Authorization") token: String,
        @Path("email") email: String
    ): Response<UserProfileResponse>
}
