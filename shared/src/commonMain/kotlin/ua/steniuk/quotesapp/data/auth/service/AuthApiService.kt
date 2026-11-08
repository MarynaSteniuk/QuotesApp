package ua.steniuk.quotesapp.data.auth.service

import ua.steniuk.quotesapp.data.auth.model.LoginResponse
import ua.steniuk.quotesapp.data.auth.model.RefreshResponse
import ua.steniuk.quotesapp.data.common.Result

const val BASE_URL = "https://dummyjson.com/"
const val AUTH = "auth"
const val LOGIN = "/login"
const val REFRESH = "/refresh"

interface AuthApiService {
    suspend fun login(username: String, password: String): Result<LoginResponse>
    suspend fun refresh(refreshToken: String): Result<RefreshResponse>
}