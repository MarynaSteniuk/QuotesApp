package ua.steniuk.quotesapp.data.quotes.service

import ua.steniuk.quotesapp.data.common.Result
import ua.steniuk.quotesapp.data.quotes.model.QuotesResponse

const val QUOTES = "quotes"
const val LIMIT_PARAM = "limit"
const val SKIP_PARAM = "skip"

interface QuotesApiService {
    suspend fun getQuotes(limit: Int, skip: Int): Result<QuotesResponse>
}