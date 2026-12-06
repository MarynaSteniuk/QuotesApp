package ua.steniuk.quotesapp.domain.saved

import kotlinx.coroutines.flow.Flow
import ua.steniuk.quotesapp.data.local.entity.QuoteWithAuthor

class ObserveSavedQuotesUseCase(
    private val repository: SavedQuotesRepository
) {
    operator fun invoke(): Flow<List<QuoteWithAuthor>> = repository.observeSavedQuotes()
}