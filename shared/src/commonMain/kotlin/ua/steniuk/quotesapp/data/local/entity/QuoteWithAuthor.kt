package ua.steniuk.quotesapp.data.local.entity

import androidx.room3.Embedded
import androidx.room3.Relation

data class QuoteWithAuthor(
    @Embedded val quote: QuoteEntity,
    @Relation(
        parentColumns = ["authorName"],
        entityColumns = ["name"],
    )
    val author: AuthorEntity?,
)