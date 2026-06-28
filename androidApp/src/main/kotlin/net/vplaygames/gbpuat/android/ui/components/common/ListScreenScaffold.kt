package net.vplaygames.gbpuat.android.ui.components.common

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import net.vplaygames.gbpuat.android.ui.theme.FluidGradientBackground

/**
 * Generic scaffold for list screens.
 *
 * @param title         TopAppBar title text.
 * @param isLoading     Shows [ShimmerCardList] when true and [items] is empty.
 * @param error         Shows [ErrorState] when non-null.
 * @param items         Data list to render.
 * @param onRetry       Optional retry callback forwarded to [ErrorState].
 * @param emptyMessage  Fallback text shown when [items] is empty after loading.
 * @param shimmerCount  Number of shimmer cards to show while loading.
 * @param listSpacing   Vertical spacing between list items.
 * @param searchContent Optional slot rendered above [filterContent] (e.g. a search field).
 * @param filterContent Optional slot rendered below [searchContent] (e.g. filter chips).
 * @param itemContent   Composable for each item in [items].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> ListScreenScaffold(
    title: String,
    isLoading: Boolean,
    error: String?,
    items: List<T>,
    onRetry: (() -> Unit)? = null,
    emptyMessage: String = "No items found",
    shimmerCount: Int = 5,
    listSpacing: Int = 8,
    hasBottomNavBar: Boolean = false,
    searchContent: @Composable (() -> Unit)? = null,
    filterContent: @Composable (() -> Unit)? = null,
    itemContent: @Composable LazyItemScope.(T) -> Unit
) {
    val isDark = isSystemInDarkTheme()

    FluidGradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text(title, fontWeight = FontWeight.Bold) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = if (isDark) Color.White else Color.Black
                    )
                )
            }
        ) { paddingValues ->
            val hasHeader = searchContent != null || filterContent != null

            if (hasHeader) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = paddingValues.calculateTopPadding() - 20.dp)
                ) {
                    searchContent?.invoke()
                    filterContent?.invoke()
                    ListBody(
                        isLoading = isLoading,
                        error = error,
                        items = items,
                        onRetry = onRetry,
                        emptyMessage = emptyMessage,
                        shimmerCount = shimmerCount,
                        listSpacing = listSpacing,
                        hasBottomNavBar = hasBottomNavBar,
                        paddingValues = PaddingValues(bottom = paddingValues.calculateBottomPadding()),
                        applyPaddingToColumn = false,
                        itemContent = itemContent
                    )
                }
            } else {
                ListBody(
                    isLoading = isLoading,
                    error = error,
                    items = items,
                    onRetry = onRetry,
                    emptyMessage = emptyMessage,
                    shimmerCount = shimmerCount,
                    listSpacing = listSpacing,
                    hasBottomNavBar = hasBottomNavBar,
                    paddingValues = paddingValues,
                    applyPaddingToColumn = true,
                    itemContent = itemContent
                )
            }
        }
    }
}

@Composable
private fun <T> ListBody(
    isLoading: Boolean,
    error: String?,
    items: List<T>,
    onRetry: (() -> Unit)?,
    emptyMessage: String,
    shimmerCount: Int,
    listSpacing: Int,
    hasBottomNavBar: Boolean,
    paddingValues: PaddingValues,
    applyPaddingToColumn: Boolean,
    itemContent: @Composable LazyItemScope.(T) -> Unit
) {
    val isDark = isSystemInDarkTheme()

    when {
        isLoading && items.isEmpty() -> {
            ShimmerCardList(count = shimmerCount)
        }

        error != null -> {
            ErrorState(
                message = error,
                onRetry = onRetry ?: {}
            )
        }

        items.isEmpty() -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emptyMessage,
                    color = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6B7280),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        else -> {
            val columnModifier = if (applyPaddingToColumn) {
                Modifier.fillMaxSize().padding(top = paddingValues.calculateTopPadding())
            } else {
                Modifier.fillMaxSize()
            }

            // Bottom contentPadding must clear the floating island nav bar when present.
            // When hasBottomNavBar is false (detail sub-screens), only clear the system nav bar.
            val bottomContentPad = if (hasBottomNavBar) {
                paddingValues.calculateBottomPadding() + 84.dp
            } else {
                paddingValues.calculateBottomPadding() + 16.dp
            }


            LazyColumn(
                modifier = columnModifier,
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = bottomContentPad
                ),
                verticalArrangement = Arrangement.spacedBy(listSpacing.dp)
            ) {
                items(items, itemContent = itemContent)
            }
        }
    }
}
