package ua.steniuk.quotesapp.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.flow.Flow
import ua.steniuk.quotesapp.data.quotes.model.Quote
import ua.steniuk.quotesapp.domain.quotes.ObtainQuotesPageUseCase

private const val QUOTES_PAGE_SIZE = 10

class HomeViewModel(
    private val obtainQuotesPageUseCase: ObtainQuotesPageUseCase
) : ViewModel() {

    val quotes: Flow<PagingData<Quote>> = Pager(
        config = PagingConfig(
            pageSize = QUOTES_PAGE_SIZE,
            initialLoadSize = QUOTES_PAGE_SIZE,
            enablePlaceholders = false,
        ),
        pagingSourceFactory = { QuotesPagingSource(obtainQuotesPageUseCase) }
    ).flow.cachedIn(viewModelScope)
}