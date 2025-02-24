package com.example.fashionapp.data.api

import com.example.fashionapp.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface FashionApiService {
    @POST("auth/register/step1")
    suspend fun registerStep1(@Body userAuth: UserAuth): Response<Map<String, String>>

    @POST("auth/register/step2/{email}")
    suspend fun registerStep2(
        @Path("email") email: String,
        @Body characteristics: PhysicalCharacteristics
    ): Response<Map<String, String>>

    @POST("auth/register/step3/{email}")
    suspend fun registerStep3(
        @Path("email") email: String,
        @Body sizes: ClothingSizes
    ): Response<Map<String, String>>

    @POST("auth/register/step4/{email}")
    suspend fun registerStep4(
        @Path("email") email: String,
        @Body styleFocus: StyleFocus
    ): Response<Map<String, String>>

    @POST("auth/register/step5/{email}")
    suspend fun registerStep5(
        @Path("email") email: String,
        @Body exclusions: StyleExclusions
    ): Response<Map<String, String>>

    @GET("auth/profile/{email}")
    suspend fun getUserProfile(@Path("email") email: String): Response<UserProfile>
}
