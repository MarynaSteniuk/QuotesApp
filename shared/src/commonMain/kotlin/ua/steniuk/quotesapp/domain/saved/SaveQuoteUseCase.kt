package ua.steniuk.quotesapp.domain.saved

import ua.steniuk.quotesapp.data.quotes.model.Quote

class SaveQuoteUseCase(
    private val repository: SavedQuotesRepository
) {
    suspend operator fun invoke(quote: Quote) {
        repository.saveQuote(quote)
    }
}