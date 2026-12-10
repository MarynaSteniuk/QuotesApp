package ua.steniuk.quotesapp.presentation.home

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import ua.steniuk.quotesapp.data.quotes.model.Quote
import ua.steniuk.quotesapp.domain.quotes.ObtainQuotesPageUseCase
import ua.steniuk.quotesapp.domain.saved.ObserveSavedQuoteIdsUseCase
import ua.steniuk.quotesapp.domain.saved.RemoveSavedQuoteUseCase
import ua.steniuk.quotesapp.domain.saved.SaveQuoteUseCase
import ua.steniuk.quotesapp.fake.FakeQuotesRepository
import ua.steniuk.quotesapp.fake.FakeSavedQuotesRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val savedRepository = FakeSavedQuotesRepository()
    private val quote = Quote(id = 1, quote = "Life is like riding a bicycle", author = "Albert Einstein")

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.createViewModel(): HomeViewModel {
        val viewModel = HomeViewModel(
            obtainQuotesPageUseCase = ObtainQuotesPageUseCase(FakeQuotesRepository()),
            observeSavedQuoteIdsUseCase = ObserveSavedQuoteIdsUseCase(savedRepository),
            saveQuoteUseCase = SaveQuoteUseCase(savedRepository),
            removeSavedQuoteUseCase = RemoveSavedQuoteUseCase(savedRepository),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.savedIds.collect {} }
        return viewModel
    }

    @Test
    fun savedIds_showQuotesFromDatabase() = runTest {
        savedRepository.saveQuote(quote)

        val viewModel = createViewModel()

        assertEquals(setOf(1), viewModel.savedIds.value)
    }

    @Test
    fun toggleSave_savesNotSavedQuote() = runTest {
        val viewModel = createViewModel()

        viewModel.onToggleSave(quote)

        assertEquals(setOf(1), viewModel.savedIds.value)
        assertEquals(listOf(1), savedRepository.saved.value.map { it.quote.id })
    }

    @Test
    fun toggleSave_removesSavedQuote() = runTest {
        savedRepository.saveQuote(quote)
        val viewModel = createViewModel()

        viewModel.onToggleSave(quote)

        assertEquals(emptySet(), viewModel.savedIds.value)
        assertEquals(emptyList(), savedRepository.saved.value)
    }
}