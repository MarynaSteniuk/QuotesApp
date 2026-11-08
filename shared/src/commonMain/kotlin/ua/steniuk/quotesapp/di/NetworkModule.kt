package ua.steniuk.quotesapp.di

import co.touchlab.kermit.Logger as KermitLogger
import io.ktor.client.HttpClient
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.encodedPath
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import ua.steniuk.quotesapp.data.auth.service.AppAuthApiService
import ua.steniuk.quotesapp.data.auth.service.AuthApiService
import ua.steniuk.quotesapp.data.auth.service.LOGIN
import ua.steniuk.quotesapp.data.auth.service.REFRESH
import ua.steniuk.quotesapp.data.common.Result
import ua.steniuk.quotesapp.data.security.SecureStorage

val networkModule = module {
    single {
        val secureStorage: SecureStorage = get()

        HttpClient {
            install(Logging) {
                level = LogLevel.INFO
                logger = object : Logger {
                    override fun log(message: String) {
                        KermitLogger.withTag("Ktor").i { message }
                    }
                }
            }

            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }

            install(Auth) {
                bearer {
                    loadTokens {
                        val accessToken = secureStorage.getAccessToken()
                        if (accessToken.isBlank()) null
                        else BearerTokens(accessToken, secureStorage.getRefreshToken())
                    }

                    refreshTokens {
                        val authApiService: AuthApiService = get()
                        when (val result = authApiService.refresh(secureStorage.getRefreshToken())) {
                            is Result.Success -> {
                                secureStorage.setAccessToken(result.data.accessToken)
                                secureStorage.setRefreshToken(result.data.refreshToken)
                                KermitLogger.withTag("Auth").i { "Tokens refreshed" }
                                BearerTokens(result.data.accessToken, result.data.refreshToken)
                            }
                            is Result.Failure -> null
                        }
                    }

                    sendWithoutRequest { request ->
                        val path = request.url.encodedPath
                        !path.endsWith(LOGIN) && !path.endsWith(REFRESH)
                    }
                }
            }
        }
    }

    singleOf(::AppAuthApiService) { bind<AuthApiService>() }
}