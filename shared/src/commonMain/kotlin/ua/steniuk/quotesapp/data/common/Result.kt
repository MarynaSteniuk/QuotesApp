package ua.steniuk.quotesapp.data.common

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.statement.HttpResponse

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Failure(val error: NetworkError) : Result<Nothing>()
}

enum class NetworkError {
    UNAUTHORIZED,
    NO_INTERNET,
    UNKNOWN,
}

inline fun <T> Result<T>.onSuccess(action: (T) -> Unit): Result<T> {
    if (this is Result.Success) action(data)
    return this
}

inline fun <T> Result<T>.onFailure(action: (NetworkError) -> Unit): Result<T> {
    if (this is Result.Failure) action(error)
    return this
}

inline fun <T, R> Result<T>.map(transform: (T) -> R): Result<R> {
    return when (this) {
        is Result.Success -> Result.Success(transform(data))
        is Result.Failure -> this
    }
}

suspend inline fun <reified T> HttpClient.safeRequest(
    crossinline block: suspend HttpClient.() -> HttpResponse
): Result<T> {
    val response = try {
        block()
    } catch (e: Exception) {
        return Result.Failure(NetworkError.NO_INTERNET)
    }

    return when (response.status.value) {
        in 200..299 -> try {
            Result.Success(response.body<T>())
        } catch (e: Exception) {
            Result.Failure(NetworkError.UNKNOWN)
        }
        400, 401, 403 -> Result.Failure(NetworkError.UNAUTHORIZED)
        else -> Result.Failure(NetworkError.UNKNOWN)
    }
}