package com.example.fashionapp

import com.example.fashionapp.data.model.*
import com.example.fashionapp.data.repository.RegistrationRepository
import com.example.fashionapp.ui.screens.registration.RegistrationViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class RegistrationViewModelTest {
    private lateinit var viewModel: RegistrationViewModel
    private lateinit var repository: RegistrationRepository
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mock()
        viewModel = RegistrationViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `test successful registration flow`() = runTest {
        // Given
        val email = "test@example.com"
        val password = "password123"
        whenever(repository.registerStep1(email, password)).thenReturn(true)

        // When
        viewModel.registerStep1(email, password)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        assert(viewModel.uiState.first() is RegistrationUiState.Step2)

        // Test remaining steps...
        val physicalCharacteristics = PhysicalCharacteristics(
            bodyType = BodyType.RECTANGLE,
            eyeColor = EyeColor.BLUE,
            hairColor = HairColor.BLONDE,
            height = 170f,
            weight = 65f
        )
        whenever(repository.registerStep2(physicalCharacteristics)).thenReturn(true)
        viewModel.registerStep2(physicalCharacteristics)
        testDispatcher.scheduler.advanceUntilIdle()
        assert(viewModel.uiState.first() is RegistrationUiState.Step3)
    }

    @Test
    fun `test registration failure`() = runTest {
        // Given
        val email = "test@example.com"
        val password = "password123"
        whenever(repository.registerStep1(email, password)).thenReturn(false)

        // When
        viewModel.registerStep1(email, password)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        assert(viewModel.uiState.first() is RegistrationUiState.Error)
    }
}
