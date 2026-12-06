package ua.steniuk.quotesapp.presentation.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ua.steniuk.quotesapp.data.local.entity.QuoteWithAuthor
import ua.steniuk.quotesapp.domain.saved.ObserveSavedQuotesUseCase
import ua.steniuk.quotesapp.domain.saved.RemoveSavedQuoteUseCase

class SavedViewModel(
    observeSavedQuotesUseCase: ObserveSavedQuotesUseCase,
    private val removeSavedQuoteUseCase: RemoveSavedQuoteUseCase,
) : ViewModel() {

    val savedQuotes: StateFlow<List<QuoteWithAuthor>> = observeSavedQuotesUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun onRemove(id: Int) {
        viewModelScope.launch {
            removeSavedQuoteUseCase(id)
        }
    }
}