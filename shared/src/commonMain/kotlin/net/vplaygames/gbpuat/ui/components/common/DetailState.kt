package net.vplaygames.gbpuat.ui.components.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

data class DetailScreenState<T>(
    val data: T?,
    val isLoading: Boolean,
    val error: String?
)

@Composable
fun <T> rememberDetailState(
    key: Any?,
    fetch: suspend () -> T
): DetailScreenState<T> {
    var data by remember { mutableStateOf<T?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(key) {
        isLoading = true
        error = null
        try {
            data = fetch()
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            error = e.message ?: "Unknown server error"
        }
    }

    return DetailScreenState(data, isLoading, error)
}

data class DualDetailScreenState<T, U>(
    val primary: T?,
    val secondary: U,
    val isLoading: Boolean,
    val error: String?
)

@Composable
fun <T, U> rememberDualDetailState(
    key: Any?,
    initialSecondary: U,
    fetch: suspend () -> Pair<T, U>
): DualDetailScreenState<T, U> {
    var primary by remember { mutableStateOf<T?>(null) }
    var secondary by remember { mutableStateOf(initialSecondary) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(key) {
        isLoading = true
        error = null
        try {
            val (p, s) = fetch()
            primary = p
            secondary = s
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            error = e.message ?: "Unknown server error"
        }
    }

    return DualDetailScreenState(primary, secondary, isLoading, error)
}
