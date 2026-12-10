package ua.steniuk.quotesapp.presentation.onboarding

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import ua.steniuk.quotesapp.domain.onboarding.SaveOnboardingCompletedUseCase
import ua.steniuk.quotesapp.fake.FakeOnboardingRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OnboardingViewModelTest {

    private val repository = FakeOnboardingRepository()

    private fun createViewModel() = OnboardingViewModel(SaveOnboardingCompletedUseCase(repository))

    @Test
    fun pageChange_updatesCurrentPage() {
        val viewModel = createViewModel()

        viewModel.onAction(OnboardingAction.OnPageChanged(2))

        assertEquals(2, viewModel.state.value.currentPage)
        assertFalse(viewModel.state.value.isLastPage)
    }

    @Test
    fun lastPage_isDetected() {
        val viewModel = createViewModel()

        viewModel.onAction(OnboardingAction.OnPageChanged(3))

        assertTrue(viewModel.state.value.isLastPage)
    }

    @Test
    fun skip_completesOnboardingAndNavigatesToAuth() = runTest {
        val viewModel = createViewModel()

        viewModel.onAction(OnboardingAction.OnSkipClick)

        assertTrue(repository.completed)
        assertEquals(OnboardingEvent.NavigateToAuth, viewModel.events.first())
    }

    @Test
    fun getStarted_completesOnboardingAndNavigatesToAuth() = runTest {
        val viewModel = createViewModel()

        viewModel.onAction(OnboardingAction.OnGetStartedClick)

        assertTrue(repository.completed)
        assertEquals(OnboardingEvent.NavigateToAuth, viewModel.events.first())
    }
}