package ua.steniuk.quotesapp.presentation.saved

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import ua.steniuk.quotesapp.data.local.entity.QuoteWithAuthor
import ua.steniuk.quotesapp.resources.*

@Composable
fun SavedScreen(
    viewModel: SavedViewModel = koinViewModel(),
) {
    val colors = MaterialTheme.colorScheme
    val savedQuotes by viewModel.savedQuotes.collectAsStateWithLifecycle()

    val backgroundBrush = Brush.verticalGradient(
        listOf(
            colors.background,
            colors.primaryContainer.copy(alpha = 0.12f),
            colors.tertiaryContainer.copy(alpha = 0.35f),
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .systemBarsPadding()
    ) {
        Text(
            text = stringResource(Res.string.saved_title),
            style = MaterialTheme.typography.headlineMedium,
            color = colors.primary,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp)
        )

        if (savedQuotes.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🌸", fontSize = 48.sp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = stringResource(Res.string.saved_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items = savedQuotes, key = { it.quote.id }) { item ->
                    SavedQuoteItem(
                        item = item,
                        onRemove = { viewModel.onRemove(item.quote.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedQuoteItem(
    item: QuoteWithAuthor,
    onRemove: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, shape, spotColor = colors.primary)
            .background(colors.surfaceContainerLowest, shape)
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
                text = item.quote.content,
                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                color = colors.onSurface
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "— " + (item.author?.name ?: item.quote.authorName),
                style = MaterialTheme.typography.labelLarge,
                color = colors.primary
            )
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(colors.primaryContainer.copy(alpha = 0.18f))
                .clickable(onClick = onRemove),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "♥", color = colors.primary, fontSize = 20.sp)
        }
    }
}