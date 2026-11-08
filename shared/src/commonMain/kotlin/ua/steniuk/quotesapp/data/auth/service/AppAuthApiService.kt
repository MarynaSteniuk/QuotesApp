package ua.steniuk.quotesapp.data.auth.service

import io.ktor.client.HttpClient
import io.ktor.client.plugins.auth.authProvider
import io.ktor.client.plugins.auth.providers.BearerAuthProvider
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import ua.steniuk.quotesapp.data.auth.model.LoginRequest
import ua.steniuk.quotesapp.data.auth.model.LoginResponse
import ua.steniuk.quotesapp.data.auth.model.RefreshRequest
import ua.steniuk.quotesapp.data.auth.model.RefreshResponse
import ua.steniuk.quotesapp.data.common.Result
import ua.steniuk.quotesapp.data.common.onSuccess
import ua.steniuk.quotesapp.data.common.safeRequest

class AppAuthApiService(
    private val client: HttpClient
) : AuthApiService {

    override suspend fun login(username: String, password: String): Result<LoginResponse> {
        return client.safeRequest<LoginResponse> {
            post("$BASE_URL$AUTH$LOGIN") {
                contentType(ContentType.Application.Json)
                setBody(LoginRequest(username, password))
            }
        }.onSuccess {
            client.authProvider<BearerAuthProvider>()?.clearToken()
        }
    }

    override suspend fun refresh(refreshToken: String): Result<RefreshResponse> {
        return client.safeRequest {
            post("$BASE_URL$AUTH$REFRESH") {
                contentType(ContentType.Application.Json)
                setBody(RefreshRequest(refreshToken))
            }
        }
    }
}