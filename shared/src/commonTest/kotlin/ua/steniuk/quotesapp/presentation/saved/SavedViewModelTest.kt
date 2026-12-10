package ua.steniuk.quotesapp.presentation.saved

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import ua.steniuk.quotesapp.data.quotes.model.Quote
import ua.steniuk.quotesapp.domain.saved.ObserveSavedQuotesUseCase
import ua.steniuk.quotesapp.domain.saved.RemoveSavedQuoteUseCase
import ua.steniuk.quotesapp.fake.FakeSavedQuotesRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class SavedViewModelTest {

    private val repository = FakeSavedQuotesRepository()
    private val einstein = Quote(id = 1, quote = "Life is like riding a bicycle", author = "Albert Einstein")
    private val rumi = Quote(id = 3, quote = "What you seek is seeking you", author = "Rumi")

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.createViewModel(): SavedViewModel {
        val viewModel = SavedViewModel(
            observeSavedQuotesUseCase = ObserveSavedQuotesUseCase(repository),
            removeSavedQuoteUseCase = RemoveSavedQuoteUseCase(repository),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.savedQuotes.collect {} }
        return viewModel
    }

    @Test
    fun savedQuotes_showQuotesWithAuthors() = runTest {
        repository.saveQuote(einstein)

        val viewModel = createViewModel()

        val saved = viewModel.savedQuotes.value
        assertEquals(1, saved.size)
        assertEquals("Life is like riding a bicycle", saved.first().quote.content)
        assertEquals("Albert Einstein", saved.first().author?.name)
    }

    @Test
    fun remove_deletesOnlyThatQuote() = runTest {
        repository.saveQuote(einstein)
        repository.saveQuote(rumi)
        val viewModel = createViewModel()

        viewModel.onRemove(1)

        assertEquals(listOf(3), viewModel.savedQuotes.value.map { it.quote.id })
    }
}