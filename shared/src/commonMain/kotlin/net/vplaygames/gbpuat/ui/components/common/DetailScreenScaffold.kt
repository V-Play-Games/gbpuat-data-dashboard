package net.vplaygames.gbpuat.ui.components.common

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import net.vplaygames.gbpuat.ui.theme.GlowRed

/**
 * Generic scaffold for detail screens.
 *
 * Handles the loading spinner, error state, and the back-button header row.
 * The [content] lambda receives the non-null [data] and a [LazyListScope] receiver so
 * callers can add items directly to the inner LazyColumn.
 */
@Composable
fun <T> DetailScreenScaffold(
    title: String,
    isLoading: Boolean,
    error: String?,
    data: T?,
    onBack: () -> Unit,
    content: LazyListScope.(T) -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val textPrimary = if (isDark) Color.White else Color.Black

    Scaffold(
        containerColor = Color.Transparent
    ) { paddingValues ->
        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = GlowRed)
                }
            }

            error != null -> {
                ErrorState(message = error, onRetry = onBack)
            }

            data != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            top = paddingValues.calculateTopPadding(),
                            bottom = 0.dp
                        )
                ) {
                    // Back button header row — shared across all detail screens
                    val buttonBg = if (isDark) {
                        Color.White.copy(alpha = 0.08f)
                    } else {
                        Color.Black.copy(alpha = 0.04f)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(buttonBg)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = textPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 16.dp,
                            bottom = paddingValues.calculateBottomPadding() + 16.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        content(data)
                    }
                }
            }
        }
    }
}

/**
 * Extension on [LazyListScope] to add a section header followed by
 * a list of items or an empty state card if the items list is empty.
 */
fun <I> LazyListScope.detailSection(
    title: String,
    items: List<I>,
    emptyMessage: String = "No items found.",
    itemContent: @Composable LazyItemScope.(I) -> Unit
) {
    item {
        DetailSectionHeader(title = title)
    }
    if (items.isEmpty()) {
        item {
            EmptySectionCard(message = emptyMessage)
        }
    } else {
        items(items) { item ->
            itemContent(item)
        }
    }
}

/**
 * Standardized detail screen scaffold that renders a header card
 * and a single detailed section with items (or an empty card).
 */
@Composable
fun <T, I> StandardDetailScreenScaffold(
    title: String,
    isLoading: Boolean,
    error: String?,
    data: T?,
    onBack: () -> Unit,
    header: @Composable (T) -> Unit,
    sectionTitle: String,
    items: (T) -> List<I>,
    emptyMessage: String = "No items found.",
    itemContent: @Composable LazyItemScope.(I) -> Unit
) {
    DetailScreenScaffold(
        title = title,
        isLoading = isLoading,
        error = error,
        data = data,
        onBack = onBack
    ) { d ->
        item { header(d) }
        detailSection(
            title = sectionTitle,
            items = items(data!!),
            emptyMessage = emptyMessage,
            itemContent = itemContent
        )
    }
}
