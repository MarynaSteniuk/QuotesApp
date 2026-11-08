package ua.steniuk.quotesapp.data.auth

import ua.steniuk.quotesapp.data.auth.service.AuthApiService
import ua.steniuk.quotesapp.data.common.Result
import ua.steniuk.quotesapp.data.common.map
import ua.steniuk.quotesapp.data.security.SecureStorage
import ua.steniuk.quotesapp.domain.auth.AuthRepository

class AppAuthRepository(
    private val authApiService: AuthApiService,
    private val secureStorage: SecureStorage,
) : AuthRepository {

    override suspend fun login(username: String, password: String): Result<Unit> {
        return authApiService.login(username, password).map { response ->
            secureStorage.setAccessToken(response.accessToken)
            secureStorage.setRefreshToken(response.refreshToken)
        }
    }

    override suspend fun isAuthorized(): Boolean {
        return secureStorage.getAccessToken().isNotBlank()
    }
}