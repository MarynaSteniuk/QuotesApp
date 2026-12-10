package ua.steniuk.quotesapp.data.local

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import ua.steniuk.quotesapp.data.local.dao.AuthorDao
import ua.steniuk.quotesapp.data.local.dao.QuoteDao
import ua.steniuk.quotesapp.data.local.entity.AuthorEntity
import ua.steniuk.quotesapp.data.local.entity.QuoteEntity
import ua.steniuk.quotesapp.data.quotes.model.Quote

@RunWith(AndroidJUnit4::class)
class QuotesDatabaseTest {

    private lateinit var db: QuotesDatabase
    private lateinit var authorDao: AuthorDao
    private lateinit var quoteDao: QuoteDao
    private lateinit var repository: AppSavedQuotesRepository

    private val einstein1 = Quote(id = 1, quote = "Life is like riding a bicycle", author = "Albert Einstein")
    private val einstein2 = Quote(id = 2, quote = "Imagination is more important than knowledge", author = "Albert Einstein")
    private val rumi = Quote(id = 3, quote = "What you seek is seeking you", author = "Rumi")

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder<QuotesDatabase>(context)
            .setDriver(BundledSQLiteDriver())
            .build()
        authorDao = db.authorDao()
        quoteDao = db.quoteDao()
        repository = AppSavedQuotesRepository(authorDao, quoteDao)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun saveQuote_storesQuoteWithAuthor(): Unit = runBlocking {
        repository.saveQuote(einstein1)

        val saved = repository.observeSavedQuotes().first()

        assertEquals(1, saved.size)
        assertEquals("Life is like riding a bicycle", saved[0].quote.content)
        assertEquals("Albert", saved[0].author?.firstName)
        assertEquals("Einstein", saved[0].author?.lastName)
    }

    @Test
    fun observeSavedIds_returnsIdsOfSavedQuotes(): Unit = runBlocking {
        repository.saveQuote(einstein1)
        repository.saveQuote(rumi)

        assertEquals(setOf(1, 3), repository.observeSavedIds().first().toSet())
    }

    @Test
    fun saveSameQuoteTwice_keepsOneRow(): Unit = runBlocking {
        repository.saveQuote(einstein1)
        repository.saveQuote(einstein1)

        assertEquals(listOf(1), repository.observeSavedIds().first())
    }

    @Test
    fun removeQuote_deletesOnlyThatQuote(): Unit = runBlocking {
        repository.saveQuote(einstein1)
        repository.saveQuote(rumi)

        repository.removeQuote(1)

        assertEquals(listOf(3), repository.observeSavedIds().first())
    }

    @Test
    fun authorWithQuotes_groupsQuotesByAuthor(): Unit = runBlocking {
        repository.saveQuote(einstein1)
        repository.saveQuote(einstein2)
        repository.saveQuote(rumi)

        val authors = authorDao.observeAuthorsWithQuotes().first()

        assertEquals(listOf("Albert Einstein", "Rumi"), authors.map { it.author.name })
        assertEquals(2, authors[0].quotes.size)
        assertEquals(1, authors[1].quotes.size)
    }

    @Test
    fun savedQuotes_newestFirst(): Unit = runBlocking {
        authorDao.insert(AuthorEntity(name = "Rumi", firstName = "Rumi", lastName = ""))
        quoteDao.insert(QuoteEntity(id = 10, content = "Old", authorName = "Rumi", savedAt = 100))
        quoteDao.insert(QuoteEntity(id = 11, content = "New", authorName = "Rumi", savedAt = 200))

        val ids = quoteDao.observeQuotesWithAuthor().first().map { it.quote.id }

        assertEquals(listOf(11, 10), ids)
    }

    @Test
    fun quoteWithoutAuthor_isRejectedByForeignKey(): Unit = runBlocking {
        val result = runCatching {
            quoteDao.insert(QuoteEntity(id = 20, content = "No author", authorName = "Nobody", savedAt = 0))
        }

        assertTrue(result.isFailure)
        assertTrue(quoteDao.observeIds().first().isEmpty())
    }
}