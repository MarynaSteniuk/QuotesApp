package ua.steniuk.quotesapp.presentation.main

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import ua.steniuk.quotesapp.domain.auth.CheckAuthorizedUseCase
import ua.steniuk.quotesapp.domain.onboarding.CheckOnboardingCompletedUseCase
import ua.steniuk.quotesapp.fake.FakeAuthRepository
import ua.steniuk.quotesapp.fake.FakeOnboardingRepository
import ua.steniuk.quotesapp.navigation.Route
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun createViewModel(onboardingCompleted: Boolean, authorized: Boolean) = MainViewModel(
        checkOnboardingCompletedUseCase = CheckOnboardingCompletedUseCase(FakeOnboardingRepository(onboardingCompleted)),
        checkAuthorizedUseCase = CheckAuthorizedUseCase(FakeAuthRepository(authorized = authorized)),
    )

    @Test
    fun firstLaunch_opensOnboarding() = runTest {
        val viewModel = createViewModel(onboardingCompleted = false, authorized = false)

        assertEquals(Route.Onboarding, viewModel.state.value.startRoute)
    }

    @Test
    fun authorizedUser_opensHome() = runTest {
        val viewModel = createViewModel(onboardingCompleted = true, authorized = true)

        assertEquals(Route.Home, viewModel.state.value.startRoute)
    }

    @Test
    fun notAuthorizedUser_opensAuth() = runTest {
        val viewModel = createViewModel(onboardingCompleted = true, authorized = false)

        assertEquals(Route.Auth, viewModel.state.value.startRoute)
    }
}