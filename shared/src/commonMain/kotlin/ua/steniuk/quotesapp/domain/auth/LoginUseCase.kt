package ua.steniuk.quotesapp.domain.auth

import ua.steniuk.quotesapp.data.common.Result

class LoginUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(username: String, password: String): Result<Unit> {
        return authRepository.login(username, password)
    }
}