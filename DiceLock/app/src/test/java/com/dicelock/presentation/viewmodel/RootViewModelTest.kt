package com.dicelock.presentation.viewmodel

import com.dicelock.domain.model.UserSettings
import com.dicelock.domain.usecase.CompleteOnboardingUseCase
import com.dicelock.domain.usecase.CompleteSetupUseCase
import com.dicelock.domain.usecase.ObserveSettingsUseCase
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RootViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val observeSettingsUseCase = mockk<ObserveSettingsUseCase>()
    private val completeOnboardingUseCase = mockk<CompleteOnboardingUseCase>(relaxed = true)
    private val completeSetupUseCase = mockk<CompleteSetupUseCase>(relaxed = true)

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        every { observeSettingsUseCase.invoke() } returns flowOf(UserSettings())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun completeOnboarding_callsUseCase() = runTest {
        val viewModel = RootViewModel(
            observeSettingsUseCase,
            completeOnboardingUseCase,
            completeSetupUseCase,
        )
        viewModel.completeOnboarding()
        dispatcher.scheduler.advanceUntilIdle()
        coVerify { completeOnboardingUseCase.invoke() }
    }
}
