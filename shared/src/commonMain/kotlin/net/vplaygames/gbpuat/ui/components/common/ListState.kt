package net.vplaygames.gbpuat.ui.components.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

data class SimpleListScreenState<T>(
    val items: List<T>,
    val isLoading: Boolean,
    val error: String?,
    val onRetry: () -> Unit
)

@Composable
fun <T> rememberSimpleListState(
    cached: List<T>?,
    vararg keys: Any?,
    fetch: suspend () -> List<T>
): SimpleListScreenState<T> {
    var items by remember(cached) { mutableStateOf(cached ?: emptyList()) }
    var isLoading by remember(cached) { mutableStateOf(cached == null) }
    var error by remember { mutableStateOf<String?>(null) }
    var retryKey by remember { mutableStateOf(0) }

    LaunchedEffect(retryKey, *keys) {
        if (cached == null || retryKey > 0) {
            isLoading = true
        }
        error = null
        try {
            items = fetch()
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            error = e.message ?: "Unknown server error"
        }
    }

    return SimpleListScreenState(
        items = items,
        isLoading = isLoading,
        error = error,
        onRetry = { retryKey++ }
    )
}
