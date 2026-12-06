package ua.steniuk.quotesapp.data.local

import kotlinx.coroutines.flow.Flow
import ua.steniuk.quotesapp.data.local.dao.AuthorDao
import ua.steniuk.quotesapp.data.local.dao.QuoteDao
import ua.steniuk.quotesapp.data.local.entity.AuthorEntity
import ua.steniuk.quotesapp.data.local.entity.QuoteEntity
import ua.steniuk.quotesapp.data.local.entity.QuoteWithAuthor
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
        authorDao.insert(
            AuthorEntity(
                name = quote.author,
                firstName = quote.author.substringBefore(" "),
                lastName = quote.author.substringAfter(" ", ""),
            )
        )
        quoteDao.insert(
            QuoteEntity(
                id = quote.id,
                content = quote.quote,
                authorName = quote.author,
                savedAt = Clock.System.now().toEpochMilliseconds(),
            )
        )
    }

    override suspend fun removeQuote(id: Int) {
        quoteDao.deleteById(id)
    }

    override fun observeSavedIds(): Flow<List<Int>> = quoteDao.observeIds()

    override fun observeSavedQuotes(): Flow<List<QuoteWithAuthor>> = quoteDao.observeQuotesWithAuthor()
}