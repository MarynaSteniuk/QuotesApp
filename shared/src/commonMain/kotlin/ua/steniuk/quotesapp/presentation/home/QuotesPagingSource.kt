package ua.steniuk.quotesapp.presentation.home

import androidx.paging.PagingSource
import androidx.paging.PagingState
import co.touchlab.kermit.Logger
import ua.steniuk.quotesapp.data.common.NetworkError
import ua.steniuk.quotesapp.data.common.Result
import ua.steniuk.quotesapp.data.quotes.model.Quote
import ua.steniuk.quotesapp.domain.quotes.ObtainQuotesPageUseCase

class QuotesPagingSource(
    private val obtainQuotesPageUseCase: ObtainQuotesPageUseCase
) : PagingSource<Int, Quote>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Quote> {
        val skip = params.key ?: 0
        Logger.withTag("Paging").i { "Load quotes: skip=$skip, limit=${params.loadSize}" }

        return when (val result = obtainQuotesPageUseCase(limit = params.loadSize, skip = skip)) {
            is Result.Success -> {
                val page = result.data
                val nextSkip = page.skip + page.quotes.size
                LoadResult.Page(
                    data = page.quotes,
                    prevKey = null,
                    nextKey = if (page.quotes.isEmpty() || nextSkip >= page.total) null else nextSkip
                )
            }
            is Result.Failure -> LoadResult.Error(QuotesLoadException(result.error))
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Quote>): Int? = null
}

class QuotesLoadException(val error: NetworkError) : Exception(error.name)