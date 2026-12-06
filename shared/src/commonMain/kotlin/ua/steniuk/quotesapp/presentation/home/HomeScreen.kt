package ua.steniuk.quotesapp.presentation.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import ua.steniuk.quotesapp.data.common.NetworkError
import ua.steniuk.quotesapp.data.quotes.model.Quote
import ua.steniuk.quotesapp.presentation.common.CenteredScrollColumn
import ua.steniuk.quotesapp.resources.*

private val quoteImages = listOf(
    Res.drawable.onboarding_1,
    Res.drawable.onboarding_2,
    Res.drawable.auth_flower,
)

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = koinViewModel(),
) {
    val colors = MaterialTheme.colorScheme

    val quotes = viewModel.quotes.collectAsLazyPagingItems()
    val savedIds by viewModel.savedIds.collectAsStateWithLifecycle()

    val navigator = rememberListDetailPaneScaffoldNavigator<Int>()
    val scope = rememberCoroutineScope()

    val selectedId = navigator.currentDestination?.contentKey
    val selectedQuote = selectedId?.let { id ->
        quotes.itemSnapshotList.items.firstOrNull { it.id == id }
    }
    val isListHidden =
        navigator.scaffoldValue[ListDetailPaneScaffoldRole.List] == PaneAdaptedValue.Hidden

    val backgroundBrush = Brush.verticalGradient(
        listOf(
            colors.background,
            colors.primaryContainer.copy(alpha = 0.12f),
            colors.tertiaryContainer.copy(alpha = 0.35f),
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .systemBarsPadding()
    ) {
        ListDetailPaneScaffold(
            directive = navigator.scaffoldDirective,
            value = navigator.scaffoldValue,
            listPane = {
                AnimatedPane {
                    QuotesList(
                        quotes = quotes,
                        selectedId = selectedId,
                        savedIds = savedIds,
                        onQuoteClick = { quote ->
                            scope.launch {
                                navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, quote.id)
                            }
                        },
                        onToggleSave = viewModel::onToggleSave
                    )
                }
            },
            detailPane = {
                AnimatedPane {
                    QuoteDetail(
                        quote = selectedQuote,
                        showBack = isListHidden,
                        onBack = { scope.launch { navigator.navigateBack() } }
                    )
                }
            }
        )
    }
}

@Composable
private fun QuotesList(
    quotes: LazyPagingItems<Quote>,
    selectedId: Int?,
    savedIds: Set<Int>,
    onQuoteClick: (Quote) -> Unit,
    onToggleSave: (Quote) -> Unit,
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize()) {
        HomeTopBar(
            onRefresh = {
                scope.launch { listState.scrollToItem(0) }
                quotes.refresh()
            }
        )

        if (quotes.loadState.refresh is LoadState.Loading) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            (quotes.loadState.refresh as? LoadState.Error)?.let { refreshError ->
                item(key = "refresh_error") {
                    LoadErrorItem(error = refreshError.error, onRetry = { quotes.retry() })
                }
            }

            items(
                count = quotes.itemCount,
                key = quotes.itemKey { it.id }
            ) { index ->
                quotes[index]?.let { quote ->
                    QuoteListItem(
                        quote = quote,
                        isSelected = quote.id == selectedId,
                        isSaved = quote.id in savedIds,
                        onClick = { onQuoteClick(quote) },
                        onToggleSave = { onToggleSave(quote) }
                    )
                }
            }

            when (val append = quotes.loadState.append) {
                is LoadState.Loading -> item(key = "append_loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is LoadState.Error -> item(key = "append_error") {
                    LoadErrorItem(error = append.error, onRetry = { quotes.retry() })
                }
                is LoadState.NotLoading -> Unit
            }
        }
    }
}

@Composable
private fun HomeTopBar(onRefresh: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = stringResource(Res.string.home_title),
            style = MaterialTheme.typography.headlineMedium,
            color = colors.primary
        )
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(colors.surfaceContainerLowest)
                .clickable(onClick = onRefresh)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Text(
                text = "↻  " + stringResource(Res.string.btn_refresh),
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurface
            )
        }
    }
}

@Composable
private fun QuoteListItem(
    quote: Quote,
    isSelected: Boolean,
    isSaved: Boolean,
    onClick: () -> Unit,
    onToggleSave: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, shape, spotColor = colors.primary)
            .background(colors.surfaceContainerLowest, shape)
            .border(
                width = 2.dp,
                color = if (isSelected) colors.primaryContainer else Color.Transparent,
                shape = shape
            )
            .clip(shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Text(
            text = "❝",
            color = colors.primaryContainer,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = quote.quote,
                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                color = colors.onSurface,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "— " + quote.author,
                style = MaterialTheme.typography.labelLarge,
                color = colors.primary
            )
        }
        Spacer(Modifier.width(8.dp))
        SaveButton(isSaved = isSaved, onClick = onToggleSave)
    }
}

@Composable
private fun SaveButton(
    isSaved: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(colors.primaryContainer.copy(alpha = if (isSaved) 0.18f else 0.08f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (isSaved) "♥" else "♡",
            color = colors.primary,
            fontSize = 20.sp
        )
    }
}

@Composable
private fun QuoteDetail(
    quote: Quote?,
    showBack: Boolean,
    onBack: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        if (showBack) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.surfaceContainerLowest)
                    .clickable(onClick = onBack)
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "← " + stringResource(Res.string.btn_back),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurface
                )
            }
        }

        CenteredScrollColumn(
            spacing = 0.dp,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (quote == null) {
                Text("🌸", fontSize = 48.sp)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(Res.string.quote_select),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            } else {
                Column(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    QuoteImage(quote)

                    Spacer(Modifier.height(16.dp))

                    val shape = RoundedCornerShape(28.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(12.dp, shape, spotColor = colors.primary)
                            .background(colors.surfaceContainerLowest, shape)
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "❝",
                            color = colors.primaryContainer,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = quote.quote,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 22.sp,
                                lineHeight = 32.sp,
                                fontStyle = FontStyle.Italic
                            ),
                            color = colors.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "— " + quote.author,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp),
                            color = colors.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuoteImage(quote: Quote) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier.size(230.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.radialGradient(
                        listOf(colors.primaryContainer.copy(alpha = 0.35f), Color.Transparent)
                    ),
                    CircleShape
                )
        )
        Box(
            Modifier
                .size(190.dp)
                .shadow(20.dp, CircleShape, spotColor = colors.primary)
                .background(colors.surfaceContainerLowest, CircleShape)
                .padding(8.dp)
                .clip(CircleShape)
        ) {
            Image(
                painter = painterResource(quoteImages[quote.id % quoteImages.size]),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun LoadErrorItem(
    error: Throwable,
    onRetry: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val message = when ((error as? QuotesLoadException)?.error) {
        NetworkError.NO_INTERNET -> Res.string.error_no_internet
        else -> Res.string.error_unknown
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.error.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(message),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.error,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        listOf(colors.primaryContainer, colors.secondaryContainer)
                    )
                )
                .clickable(onClick = onRetry)
                .padding(horizontal = 24.dp, vertical = 10.dp)
        ) {
            Text(
                text = stringResource(Res.string.btn_retry),
                style = MaterialTheme.typography.labelLarge,
                color = Color.White
            )
        }
    }
}