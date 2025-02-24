package com.example.fashionapp

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RegistrationFlowTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule&lt;MainActivity&gt;()

    @Test
    fun testRegistrationFlow() {
        // Step 1: Basic Information
        composeTestRule.onNodeWithText("Email").performTextInput("test@example.com")
        composeTestRule.onNodeWithText("Password").performTextInput("password123")
        composeTestRule.onNodeWithText("Next").performClick()

        // Step 2: Physical Characteristics
        composeTestRule.onNodeWithText("Body Type").performClick()
        composeTestRule.onNodeWithText("RECTANGLE").performClick()
        composeTestRule.onNodeWithText("Eye Color").performClick()
        composeTestRule.onNodeWithText("BLUE").performClick()
        composeTestRule.onNodeWithText("Hair Color").performClick()
        composeTestRule.onNodeWithText("BLONDE").performClick()
        composeTestRule.onNodeWithText("Height (cm)").performTextInput("170")
        composeTestRule.onNodeWithText("Weight (kg)").performTextInput("65")
        composeTestRule.onNodeWithText("Next").performClick()

        // Step 3: Clothing Sizes
        composeTestRule.onNodeWithText("Tops Size").performClick()
        composeTestRule.onNodeWithText("M").performClick()
        composeTestRule.onNodeWithText("Bottoms Size").performClick()
        composeTestRule.onNodeWithText("M").performClick()
        composeTestRule.onNodeWithText("Bra Size (e.g., 34B)").performTextInput("34B")
        composeTestRule.onNodeWithText("Next").performClick()

        // Step 4: Style Focus
        composeTestRule.onNodeWithText("Monthly Budget").performTextInput("500")
        composeTestRule.onNodeWithText("Next").performClick()

        // Step 5: Style Exclusions
        composeTestRule.onNodeWithText("Crop Tops").performClick()
        composeTestRule.onNodeWithText("Neon").performClick()
        composeTestRule.onNodeWithText("Complete Registration").performClick()

        // Verify success
        composeTestRule.onNodeWithText("Registration Successful!").assertExists()
    }
}
