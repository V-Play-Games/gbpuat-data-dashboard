package net.vplaygames.gbpuat.ui.components.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import net.vplaygames.gbpuat.ui.theme.GlowRed

@Composable
fun <T, I> DetailScreenScaffold(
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
    Scaffold(containerColor = Color.Transparent) { paddingValues ->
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
                                .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.08f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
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
                        item {
                            header(data)
                        }
                        item {
                            Text(
                                text = sectionTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = GlowRed,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                        val list = items(data)
                        if (list.isEmpty()) {
                            item {
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = emptyMessage,
                                        modifier = Modifier.padding(16.dp),
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            items(list) { item ->
                                itemContent(item)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun <T, I> DetailScreenScaffold(
    title: String,
    key: String,
    dataFetcher: suspend (String) -> T,
    onBack: () -> Unit,
    header: @Composable (T) -> Unit,
    sectionTitle: String,
    items: (T) -> List<I>,
    emptyMessage: String = "No items found.",
    itemContent: @Composable LazyItemScope.(I) -> Unit
) {
    var data by remember { mutableStateOf<T?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(key) {
        isLoading = true
        error = null
        try {
            data = dataFetcher(key)
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            error = e.message ?: "Unknown server error"
        }
    }

    DetailScreenScaffold(
        title = title,
        isLoading = isLoading,
        error = error,
        data = data,
        onBack = onBack,
        header = { header(it) },
        sectionTitle = sectionTitle,
        items = { items(it) },
        emptyMessage = emptyMessage,
        itemContent = itemContent
    )
}

@Composable
fun <T, I> DetailScreenScaffold(
    title: String,
    key: String,
    dataFetcher: suspend (String) -> T,
    itemsFetcher: suspend (String) -> List<I>,
    onBack: () -> Unit,
    header: @Composable (T) -> Unit,
    sectionTitle: String,
    emptyMessage: String = "No items found.",
    itemContent: @Composable LazyItemScope.(I) -> Unit
) {
    var data by remember { mutableStateOf<T?>(null) }
    var items by remember { mutableStateOf(listOf<I>()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(key) {
        isLoading = true
        error = null
        try {
            data = dataFetcher(key)
            items = itemsFetcher(key)
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            error = e.message ?: "Unknown server error"
        }
    }

    DetailScreenScaffold(
        title = title,
        isLoading = isLoading,
        error = error,
        data = data,
        onBack = onBack,
        header = { header(it) },
        sectionTitle = sectionTitle,
        items = { items },
        emptyMessage = emptyMessage,
        itemContent = itemContent
    )
}
