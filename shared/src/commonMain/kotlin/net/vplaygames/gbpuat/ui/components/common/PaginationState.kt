package net.vplaygames.gbpuat.ui.components.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch

data class PaginatedListScreenState<T>(
    val items: List<T>,
    val isLoading: Boolean,
    val isLoadingMore: Boolean,
    val error: String?,
    val onRetry: () -> Unit,
    val onLoadMore: () -> Unit
)

@Composable
fun <T> rememberPaginatedListState(
    cached: List<T>?,
    pageSize: Int = 50,
    vararg keys: Any?,
    fetchInitial: suspend () -> List<T>,
    fetchMore: suspend (offset: Int) -> List<T>
): PaginatedListScreenState<T> {
    var items by remember(cached) { mutableStateOf(cached ?: emptyList()) }
    var isLoading by remember(cached) { mutableStateOf(cached == null) }
    var error by remember { mutableStateOf<String?>(null) }
    var retryKey by remember { mutableStateOf(0) }

    var offset by rememberSaveable(*keys) { mutableStateOf(0) }
    var hasMore by rememberSaveable(*keys) { mutableStateOf(true) }
    var isLoadingMore by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(retryKey, *keys) {
        if (cached == null || retryKey > 0) {
            isLoading = true
        }
        error = null
        try {
            val result = fetchInitial()
            items = result
            offset = result.size
            hasMore = result.size == pageSize
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            error = e.message ?: "Unknown server error"
        }
    }

    val onLoadMore: () -> Unit = {
        if (!isLoading && !isLoadingMore && hasMore) {
            isLoadingMore = true
            scope.launch {
                try {
                    val result = fetchMore(offset)
                    items = items + result
                    offset += result.size
                    hasMore = result.size == pageSize
                } catch (_: Exception) {
                    // Ignore pagination fetch errors
                } finally {
                    isLoadingMore = false
                }
            }
        }
    }

    return PaginatedListScreenState(
        items = items,
        isLoading = isLoading,
        isLoadingMore = isLoadingMore,
        error = error,
        onRetry = { retryKey++ },
        onLoadMore = onLoadMore
    )
}
