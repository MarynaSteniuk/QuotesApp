package ua.steniuk.quotesapp.data.quotes.model

import kotlinx.serialization.Serializable

@Serializable
data class QuotesResponse(
    val quotes: List<Quote>,
    val total: Int,
    val skip: Int,
    val limit: Int,
)