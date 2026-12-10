package ua.steniuk.quotesapp.data.local.mapper

import ua.steniuk.quotesapp.data.quotes.model.Quote
import kotlin.test.Test
import kotlin.test.assertEquals

class QuoteMapperTest {

    @Test
    fun toAuthorEntity_splitsNameIntoFirstAndLastName() {
        val quote = Quote(id = 1, quote = "Life is like riding a bicycle", author = "Albert Einstein")

        val author = quote.toAuthorEntity()

        assertEquals("Albert Einstein", author.name)
        assertEquals("Albert", author.firstName)
        assertEquals("Einstein", author.lastName)
    }

    @Test
    fun toAuthorEntity_oneWordName_hasEmptyLastName() {
        val quote = Quote(id = 2, quote = "What you seek is seeking you", author = "Rumi")

        val author = quote.toAuthorEntity()

        assertEquals("Rumi", author.firstName)
        assertEquals("", author.lastName)
    }

    @Test
    fun toAuthorEntity_longName_keepsRestInLastName() {
        val quote = Quote(id = 3, quote = "I have a dream", author = "Martin Luther King")

        val author = quote.toAuthorEntity()

        assertEquals("Martin", author.firstName)
        assertEquals("Luther King", author.lastName)
    }

    @Test
    fun toQuoteEntity_copiesAllFields() {
        val quote = Quote(id = 7, quote = "Stay hungry, stay foolish", author = "Steve Jobs")

        val entity = quote.toQuoteEntity(savedAt = 500)

        assertEquals(7, entity.id)
        assertEquals("Stay hungry, stay foolish", entity.content)
        assertEquals("Steve Jobs", entity.authorName)
        assertEquals(500, entity.savedAt)
    }
}