package net.vplaygames.gbpuat.android.ui.components.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import net.vplaygames.gbpuat.android.ui.theme.SurfaceGlass
import net.vplaygames.gbpuat.android.ui.theme.SurfaceGlassLight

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
    isLoadingMore: Boolean = false,
    onLoadMore: (() -> Unit)? = null,
    searchContent: @Composable (() -> Unit)? = null,
    filterContent: @Composable (() -> Unit)? = null,
    itemContent: @Composable LazyItemScope.(T) -> Unit
) {
    val isDark = isSystemInDarkTheme()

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
                    isLoadingMore = isLoadingMore,
                    onLoadMore = onLoadMore,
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
                isLoadingMore = isLoadingMore,
                onLoadMore = onLoadMore,
                itemContent = itemContent
            )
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
    isLoadingMore: Boolean,
    onLoadMore: (() -> Unit)?,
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
                itemsIndexed(items) { index, item ->
                    itemContent(item)
                    if (index >= items.size - 3) {
                        LaunchedEffect(items.size) {
                            onLoadMore?.invoke()
                        }
                    }
                }
                if (isLoadingMore) {
                    item {
                        ShimmerSingleCard()
                    }
                }
            }
        }
    }
}

@Composable
private fun ShimmerSingleCard() {
    val isDark = isSystemInDarkTheme()
    val bg = if (isDark) SurfaceGlass else SurfaceGlassLight
    val borderStroke = BorderStroke(
        1.dp,
        if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .border(borderStroke, RoundedCornerShape(20.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ShimmerItem(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ShimmerItem(
                    modifier = Modifier
                        .height(20.dp)
                        .fillMaxWidth(0.6f)
                        .clip(RoundedCornerShape(4.dp))
                )
                ShimmerItem(
                    modifier = Modifier
                        .height(14.dp)
                        .fillMaxWidth(0.4f)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
        }
    }
}
