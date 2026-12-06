package ua.steniuk.quotesapp.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ua.steniuk.quotesapp.data.quotes.model.Quote
import ua.steniuk.quotesapp.domain.quotes.ObtainQuotesPageUseCase
import ua.steniuk.quotesapp.domain.saved.ObserveSavedQuoteIdsUseCase
import ua.steniuk.quotesapp.domain.saved.RemoveSavedQuoteUseCase
import ua.steniuk.quotesapp.domain.saved.SaveQuoteUseCase

private const val QUOTES_PAGE_SIZE = 10

class HomeViewModel(
    private val obtainQuotesPageUseCase: ObtainQuotesPageUseCase,
    observeSavedQuoteIdsUseCase: ObserveSavedQuoteIdsUseCase,
    private val saveQuoteUseCase: SaveQuoteUseCase,
    private val removeSavedQuoteUseCase: RemoveSavedQuoteUseCase,
) : ViewModel() {

    val quotes: Flow<PagingData<Quote>> = Pager(
        config = PagingConfig(
            pageSize = QUOTES_PAGE_SIZE,
            initialLoadSize = QUOTES_PAGE_SIZE,
            enablePlaceholders = false,
        ),
        pagingSourceFactory = { QuotesPagingSource(obtainQuotesPageUseCase) }
    ).flow.cachedIn(viewModelScope)

    val savedIds: StateFlow<Set<Int>> = observeSavedQuoteIdsUseCase()
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    fun onToggleSave(quote: Quote) {
        viewModelScope.launch {
            if (quote.id in savedIds.value) {
                removeSavedQuoteUseCase(quote.id)
            } else {
                saveQuoteUseCase(quote)
            }
        }
    }
}