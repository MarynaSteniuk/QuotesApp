package ua.steniuk.quotesapp.data.quotes.service

import io.ktor.client.HttpClient
import io.ktor.client.request.accept
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.ContentType
import ua.steniuk.quotesapp.data.auth.service.BASE_URL
import ua.steniuk.quotesapp.data.common.Result
import ua.steniuk.quotesapp.data.common.safeRequest
import ua.steniuk.quotesapp.data.quotes.model.QuotesResponse

class AppQuotesApiService(
    private val client: HttpClient
) : QuotesApiService {

    override suspend fun getQuotes(limit: Int, skip: Int): Result<QuotesResponse> {
        return client.safeRequest {
            get("$BASE_URL$QUOTES") {
                accept(ContentType.Application.Json)
                parameter(LIMIT_PARAM, limit)
                parameter(SKIP_PARAM, skip)
            }
        }
    }
}