package ua.steniuk.quotesapp.data.local.mapper

import ua.steniuk.quotesapp.data.local.entity.AuthorEntity
import ua.steniuk.quotesapp.data.local.entity.QuoteEntity
import ua.steniuk.quotesapp.data.quotes.model.Quote

fun Quote.toAuthorEntity(): AuthorEntity = AuthorEntity(
    name = author,
    firstName = author.substringBefore(" "),
    lastName = author.substringAfter(" ", ""),
)

fun Quote.toQuoteEntity(savedAt: Long): QuoteEntity = QuoteEntity(
    id = id,
    content = quote,
    authorName = author,
    savedAt = savedAt,
)