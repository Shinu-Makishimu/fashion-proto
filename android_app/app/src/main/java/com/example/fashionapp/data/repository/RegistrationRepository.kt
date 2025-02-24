package com.example.fashionapp.data.repository

import com.example.fashionapp.data.api.FashionApiService
import com.example.fashionapp.data.model.*
import javax.inject.Inject

class RegistrationRepository @Inject constructor(
    private val apiService: FashionApiService
) {
    suspend fun registerStep1(userAuth: UserAuth): Result<String> = try {
        val response = apiService.registerStep1(userAuth)
        if (response.isSuccessful) {
            Result.success(response.body()?.get("email") ?: "")
        } else {
            Result.failure(Exception("Registration failed"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun registerStep2(email: String, characteristics: PhysicalCharacteristics): Result<Unit> = try {
        val response = apiService.registerStep2(email, characteristics)
        if (response.isSuccessful) {
            Result.success(Unit)
        } else {
            Result.failure(Exception("Step 2 failed"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun registerStep3(email: String, sizes: ClothingSizes): Result<Unit> = try {
        val response = apiService.registerStep3(email, sizes)
        if (response.isSuccessful) {
            Result.success(Unit)
        } else {
            Result.failure(Exception("Step 3 failed"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun registerStep4(email: String, styleFocus: StyleFocus): Result<Unit> = try {
        val response = apiService.registerStep4(email, styleFocus)
        if (response.isSuccessful) {
            Result.success(Unit)
        } else {
            Result.failure(Exception("Step 4 failed"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun registerStep5(email: String, exclusions: StyleExclusions): Result<Unit> = try {
        val response = apiService.registerStep5(email, exclusions)
        if (response.isSuccessful) {
            Result.success(Unit)
        } else {
            Result.failure(Exception("Step 5 failed"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getUserProfile(email: String): Result<UserProfile> = try {
        val response = apiService.getUserProfile(email)
        if (response.isSuccessful) {
            response.body()?.let {
                Result.success(it)
            } ?: Result.failure(Exception("Profile not found"))
        } else {
            Result.failure(Exception("Failed to get profile"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
}
