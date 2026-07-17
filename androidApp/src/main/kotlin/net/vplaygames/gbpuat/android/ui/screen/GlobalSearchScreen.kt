package net.vplaygames.gbpuat.android.ui.screen

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import net.vplaygames.gbpuat.android.data.Repository
import net.vplaygames.gbpuat.android.ui.components.common.FilterChipRow
import net.vplaygames.gbpuat.android.ui.components.common.FluidSearchField
import net.vplaygames.gbpuat.android.ui.components.common.ListScreenScaffold
import net.vplaygames.gbpuat.android.ui.components.common.capitalizeCompat
import net.vplaygames.gbpuat.android.ui.components.search.SearchResultCard
import net.vplaygames.gbpuat.search.SearchResult
import net.vplaygames.gbpuat.search.SearchResultType
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun GlobalSearchScreen(
    onNavigateToDetail: (SearchResultType, String) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedType by rememberSaveable { mutableStateOf<SearchResultType?>(null) }

    val cachedResults = remember(query, selectedType) {
        if (query.isBlank()) emptyList()
        else Repository.getCachedSearch(query, selectedType?.let { setOf(it) }, limit = 50, offset = 0)
    }

    var searchResults by remember(cachedResults) {
        mutableStateOf(cachedResults ?: emptyList())
    }
    var isLoading by remember(cachedResults) {
        mutableStateOf(!query.isBlank() && cachedResults == null)
    }
    var error by remember { mutableStateOf<String?>(null) }

    var offset by rememberSaveable(query, selectedType) { mutableStateOf(0) }
    var hasMore by rememberSaveable(query, selectedType) { mutableStateOf(true) }
    var isLoadingMore by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Debounced search logic
    LaunchedEffect(query, selectedType) {
        if (query.isBlank()) {
            searchResults = emptyList()
            isLoading = false
            error = null
            return@LaunchedEffect
        }

        if (cachedResults == null) {
            isLoading = true
        }
        error = null
        delay(300.milliseconds) // 300ms debounce
        try {
            val types = if (selectedType != null) setOf(selectedType!!) else null
            val result = Repository.search(query, types, limit = 50, offset = 0)
            searchResults = result
            offset = result.size
            hasMore = result.size == 50
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            error = e.localizedMessage ?: "Unknown server error"
        }
    }

    ListScreenScaffold(
        title = "GBPUAT Portal",
        isLoading = isLoading,
        error = error,
        items = searchResults,
        emptyMessage = if (query.isBlank()) "Type to start searching" else "No results found",
        shimmerCount = 5,
        listSpacing = 8,
        hasBottomNavBar = true,
        isLoadingMore = isLoadingMore,
        onLoadMore = {
            if (!isLoading && !isLoadingMore && hasMore && query.isNotBlank()) {
                isLoadingMore = true
                scope.launch {
                    try {
                        val types = if (selectedType != null) setOf(selectedType!!) else null
                        val result = Repository.search(query, types, limit = 50, offset = offset)
                        searchResults = searchResults + result
                        offset += result.size
                        hasMore = result.size == 50
                    } catch (e: Exception) {
                        // ignore
                    } finally {
                        isLoadingMore = false
                    }
                }
            }
        },
        onRetry = {
            val currentQuery = query
            query = ""
            query = currentQuery
        },
        searchContent = {
            FluidSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "Search Students, Exams, Rooms, Faculty...",
                modifier = Modifier.padding(16.dp)
            )
        },
        filterContent = {
            FilterChipRow(
                items = SearchResultType.entries,
                selectedItem = selectedType,
                onItemSelected = { selectedType = it },
                labelMapper = { it.name.lowercase().capitalizeCompat() },
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
    ) { result ->
        SearchResultCard(
            result = result,
            onClick = { onNavigateToDetail(result.type, result.id) }
        )
    }
}
