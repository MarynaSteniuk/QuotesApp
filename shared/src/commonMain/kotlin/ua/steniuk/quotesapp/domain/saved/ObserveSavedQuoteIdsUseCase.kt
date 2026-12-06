package ua.steniuk.quotesapp.domain.saved

import kotlinx.coroutines.flow.Flow

class ObserveSavedQuoteIdsUseCase(
    private val repository: SavedQuotesRepository
) {
    operator fun invoke(): Flow<List<Int>> = repository.observeSavedIds()
}