package ua.steniuk.quotesapp.domain.saved

import kotlinx.coroutines.flow.Flow
import ua.steniuk.quotesapp.data.local.entity.QuoteWithAuthor
import ua.steniuk.quotesapp.data.quotes.model.Quote

interface SavedQuotesRepository {
    suspend fun saveQuote(quote: Quote)
    suspend fun removeQuote(id: Int)
    fun observeSavedIds(): Flow<List<Int>>
    fun observeSavedQuotes(): Flow<List<QuoteWithAuthor>>
}