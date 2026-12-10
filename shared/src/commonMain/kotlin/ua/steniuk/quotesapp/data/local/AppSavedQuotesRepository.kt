package ua.steniuk.quotesapp.data.local

import kotlinx.coroutines.flow.Flow
import ua.steniuk.quotesapp.data.local.dao.AuthorDao
import ua.steniuk.quotesapp.data.local.dao.QuoteDao
import ua.steniuk.quotesapp.data.local.entity.QuoteWithAuthor
import ua.steniuk.quotesapp.data.local.mapper.toAuthorEntity
import ua.steniuk.quotesapp.data.local.mapper.toQuoteEntity
import ua.steniuk.quotesapp.data.quotes.model.Quote
import ua.steniuk.quotesapp.domain.saved.SavedQuotesRepository
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class AppSavedQuotesRepository(
    private val authorDao: AuthorDao,
    private val quoteDao: QuoteDao,
) : SavedQuotesRepository {

    @OptIn(ExperimentalTime::class)
    override suspend fun saveQuote(quote: Quote) {
        authorDao.insert(quote.toAuthorEntity())
        quoteDao.insert(quote.toQuoteEntity(savedAt = Clock.System.now().toEpochMilliseconds()))
    }

    override suspend fun removeQuote(id: Int) {
        quoteDao.deleteById(id)
    }

    override fun observeSavedIds(): Flow<List<Int>> = quoteDao.observeIds()

    override fun observeSavedQuotes(): Flow<List<QuoteWithAuthor>> = quoteDao.observeQuotesWithAuthor()
}