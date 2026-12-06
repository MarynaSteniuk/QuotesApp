package ua.steniuk.quotesapp.domain.saved

class RemoveSavedQuoteUseCase(
    private val repository: SavedQuotesRepository
) {
    suspend operator fun invoke(id: Int) {
        repository.removeQuote(id)
    }
}