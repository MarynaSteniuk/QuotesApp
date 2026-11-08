package ua.steniuk.quotesapp.domain.auth

import ua.steniuk.quotesapp.data.common.Result

interface AuthRepository {
    suspend fun login(username: String, password: String): Result<Unit>
    suspend fun isAuthorized(): Boolean
}