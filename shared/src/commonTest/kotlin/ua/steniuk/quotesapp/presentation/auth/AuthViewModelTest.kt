package ua.steniuk.quotesapp.presentation.auth

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import ua.steniuk.quotesapp.data.common.NetworkError
import ua.steniuk.quotesapp.data.common.Result
import ua.steniuk.quotesapp.domain.auth.LoginUseCase
import ua.steniuk.quotesapp.fake.FakeAuthRepository
import ua.steniuk.quotesapp.resources.*
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val authRepository = FakeAuthRepository()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun createViewModel() = AuthViewModel(LoginUseCase(authRepository))

    @Test
    fun emptyFields_showErrorsAndDoNotLogin() = runTest {
        val viewModel = createViewModel()

        viewModel.onAction(AuthAction.OnSignInClick)

        assertEquals(Res.string.error_username_empty, viewModel.state.value.usernameError)
        assertEquals(Res.string.error_password_empty, viewModel.state.value.passwordError)
        assertEquals(0, authRepository.loginCalls)
    }

    @Test
    fun shortValues_showShortErrors() = runTest {
        val viewModel = createViewModel()

        viewModel.onAction(AuthAction.OnUsernameChange("ab"))
        viewModel.onAction(AuthAction.OnPasswordChange("123"))
        viewModel.onAction(AuthAction.OnSignInClick)

        assertEquals(Res.string.error_username_short, viewModel.state.value.usernameError)
        assertEquals(Res.string.error_password_short, viewModel.state.value.passwordError)
        assertEquals(0, authRepository.loginCalls)
    }

    @Test
    fun typing_clearsFieldError() = runTest {
        val viewModel = createViewModel()
        viewModel.onAction(AuthAction.OnSignInClick)

        viewModel.onAction(AuthAction.OnUsernameChange("emilys"))

        assertNull(viewModel.state.value.usernameError)
        assertNotNull(viewModel.state.value.passwordError)
    }

    @Test
    fun validCredentials_navigateToHome() = runTest {
        val viewModel = createViewModel()

        viewModel.onAction(AuthAction.OnUsernameChange("emilys"))
        viewModel.onAction(AuthAction.OnPasswordChange("emilyspass"))
        viewModel.onAction(AuthAction.OnSignInClick)

        assertEquals(1, authRepository.loginCalls)
        assertEquals(AuthEvent.NavigateToHome, viewModel.events.first())
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun wrongCredentials_showErrorSnackbar() = runTest {
        authRepository.loginResult = Result.Failure(NetworkError.UNAUTHORIZED)
        val viewModel = createViewModel()

        viewModel.onAction(AuthAction.OnUsernameChange("emilys"))
        viewModel.onAction(AuthAction.OnPasswordChange("wrongpass"))
        viewModel.onAction(AuthAction.OnSignInClick)

        assertEquals(AuthEvent.ShowErrorSnackbar(Res.string.error_invalid_credentials), viewModel.events.first())
        assertFalse(viewModel.state.value.isLoading)
    }
}