package ua.steniuk.quotesapp.data.local.entity

import androidx.room3.Embedded
import androidx.room3.Relation

data class AuthorWithQuotes(
    @Embedded val author: AuthorEntity,
    @Relation(
        parentColumns = ["name"],
        entityColumns = ["authorName"],
    )
    val quotes: List<QuoteEntity>,
)