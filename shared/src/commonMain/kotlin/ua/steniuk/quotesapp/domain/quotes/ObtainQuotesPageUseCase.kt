package ua.steniuk.quotesapp.domain.quotes

import ua.steniuk.quotesapp.data.common.Result
import ua.steniuk.quotesapp.data.quotes.model.QuotesResponse

class ObtainQuotesPageUseCase(
    private val quotesRepository: QuotesRepository
) {
    suspend operator fun invoke(limit: Int, skip: Int): Result<QuotesResponse> {
        return quotesRepository.getQuotes(limit = limit, skip = skip)
    }
}