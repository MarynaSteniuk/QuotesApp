package ua.steniuk.quotesapp.domain.quotes

import ua.steniuk.quotesapp.data.common.Result
import ua.steniuk.quotesapp.data.quotes.model.QuotesResponse

interface QuotesRepository {
    suspend fun getQuotes(limit: Int, skip: Int): Result<QuotesResponse>
}