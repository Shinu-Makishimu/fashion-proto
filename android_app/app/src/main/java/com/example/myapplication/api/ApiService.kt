package com.example.myapplication.api

import retrofit2.Response
import retrofit2.http.*

data class UserAuthRequest(
    val email: String,
    val password: String
)

data class PhysicalCharacteristicsRequest(
    val bodyType: String,
    val eyeColor: String,
    val hairColor: String,
    val height: Float,
    val weight: Float
)

data class ClothingSizesRequest(
    val topsSize: String,
    val bottomsSize: String,
    val braSize: String
)

data class StyleFocusRequest(
    val workFocus: Int,
    val freeTimeFocus: Int,
    val eveningFocus: Int,
    val budgetPreference: Int
)

data class StyleExclusionsRequest(
    val excludedStyles: List<String>,
    val excludedColors: List<String>
)

data class UserProfileResponse(
    val email: String,
    val height: String,
    val weight: String,
    val bodyType: String,
    val eyeColor: String,
    val hairColor: String,
    val shirtSize: String,
    val pantsSize: String,
    val shoeSize: String,
    val stylePreferences: List<String>,
    val styleExclusions: List<String>
)

interface ApiService {
    @POST("auth/register/step1")
    suspend fun registerStep1(
        @Body request: UserAuthRequest
    ): Response<Map<String, String>>

    @POST("auth/register/step2/{email}")
    suspend fun registerStep2(
        @Path("email") email: String,
        @Body request: PhysicalCharacteristicsRequest
    ): Response<Map<String, String>>

    @POST("auth/register/step3/{email}")
    suspend fun registerStep3(
        @Path("email") email: String,
        @Body request: ClothingSizesRequest
    ): Response<Map<String, String>>

    @POST("auth/register/step4/{email}")
    suspend fun registerStep4(
        @Path("email") email: String,
        @Body request: StyleFocusRequest
    ): Response<Map<String, String>>

    @POST("auth/register/step5/{email}")
    suspend fun registerStep5(
        @Path("email") email: String,
        @Body request: StyleExclusionsRequest
    ): Response<Map<String, String>>

    @GET("auth/profile")
    suspend fun getCurrentUser(
        @Header("Authorization") authToken: String
    ): Response<UserProfileResponse>
}
