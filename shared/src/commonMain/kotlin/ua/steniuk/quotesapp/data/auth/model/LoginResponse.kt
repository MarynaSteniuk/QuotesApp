package ua.steniuk.quotesapp.data.auth.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(
    val username: String,
    val accessToken: String,
    val refreshToken: String,
)