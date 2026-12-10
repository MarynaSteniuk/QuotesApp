package ua.steniuk.quotesapp.fake

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import ua.steniuk.quotesapp.data.common.Result
import ua.steniuk.quotesapp.data.local.entity.QuoteWithAuthor
import ua.steniuk.quotesapp.data.local.mapper.toAuthorEntity
import ua.steniuk.quotesapp.data.local.mapper.toQuoteEntity
import ua.steniuk.quotesapp.data.quotes.model.Quote
import ua.steniuk.quotesapp.data.quotes.model.QuotesResponse
import ua.steniuk.quotesapp.domain.auth.AuthRepository
import ua.steniuk.quotesapp.domain.onboarding.OnboardingRepository
import ua.steniuk.quotesapp.domain.quotes.QuotesRepository
import ua.steniuk.quotesapp.domain.saved.SavedQuotesRepository

class FakeOnboardingRepository(
    var completed: Boolean = false,
) : OnboardingRepository {

    override fun isOnboardingCompleted(): Boolean = completed

    override fun setOnboardingCompleted() {
        completed = true
    }
}

class FakeAuthRepository(
    var authorized: Boolean = false,
    var loginResult: Result<Unit> = Result.Success(Unit),
) : AuthRepository {

    var loginCalls = 0
        private set

    override suspend fun login(username: String, password: String): Result<Unit> {
        loginCalls++
        return loginResult
    }

    override suspend fun isAuthorized(): Boolean = authorized
}

class FakeQuotesRepository : QuotesRepository {

    override suspend fun getQuotes(limit: Int, skip: Int): Result<QuotesResponse> =
        Result.Success(QuotesResponse(quotes = emptyList(), total = 0, skip = skip, limit = limit))
}

class FakeSavedQuotesRepository : SavedQuotesRepository {

    val saved = MutableStateFlow<List<QuoteWithAuthor>>(emptyList())

    override suspend fun saveQuote(quote: Quote) {
        saved.update { list ->
            list.filterNot { it.quote.id == quote.id } +
                    QuoteWithAuthor(quote = quote.toQuoteEntity(savedAt = 0), author = quote.toAuthorEntity())
        }
    }

    override suspend fun removeQuote(id: Int) {
        saved.update { list -> list.filterNot { it.quote.id == id } }
    }

    override fun observeSavedIds(): Flow<List<Int>> = saved.map { list -> list.map { it.quote.id } }

    override fun observeSavedQuotes(): Flow<List<QuoteWithAuthor>> = saved
}