package ua.steniuk.quotesapp.data.quotes

import ua.steniuk.quotesapp.data.common.Result
import ua.steniuk.quotesapp.data.quotes.model.QuotesResponse
import ua.steniuk.quotesapp.data.quotes.service.QuotesApiService
import ua.steniuk.quotesapp.domain.quotes.QuotesRepository

class AppQuotesRepository(
    private val quotesApiService: QuotesApiService
) : QuotesRepository {

    override suspend fun getQuotes(limit: Int, skip: Int): Result<QuotesResponse> {
        return quotesApiService.getQuotes(limit = limit, skip = skip)
    }
}