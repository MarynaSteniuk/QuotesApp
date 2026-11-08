package ua.steniuk.quotesapp.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.steniuk.quotesapp.domain.auth.CheckAuthorizedUseCase
import ua.steniuk.quotesapp.domain.onboarding.CheckOnboardingCompletedUseCase
import ua.steniuk.quotesapp.navigation.Route

data class MainState(
    val startRoute: Route? = null
)

class MainViewModel(
    private val checkOnboardingCompletedUseCase: CheckOnboardingCompletedUseCase,
    private val checkAuthorizedUseCase: CheckAuthorizedUseCase,
) : ViewModel() {

    private val log = Logger.withTag("Main")

    private val _state = MutableStateFlow(MainState())
    val state: StateFlow<MainState> = _state.asStateFlow()

    init {
        selectStartRoute()
    }

    private fun selectStartRoute() {
        viewModelScope.launch {
            val isOnboardingCompleted = checkOnboardingCompletedUseCase()
            val isAuthorized = checkAuthorizedUseCase()
            log.i { "Onboarding completed: $isOnboardingCompleted, authorized: $isAuthorized" }

            val startRoute = when {
                !isOnboardingCompleted -> Route.Onboarding
                isAuthorized -> Route.Home
                else -> Route.Auth
            }
            _state.update { it.copy(startRoute = startRoute) }
        }
    }
}