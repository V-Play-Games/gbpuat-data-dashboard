package net.vplaygames.gbpuat.ui.screens.list

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.common.FluidSearchField
import net.vplaygames.gbpuat.ui.components.common.ListScreenScaffold
import net.vplaygames.gbpuat.ui.components.common.rememberPaginatedListState
import net.vplaygames.gbpuat.ui.components.faculty.FacultyRow

@Composable
fun FacultyListScreen(
    onFacultyClick: (String) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }

    val cachedFaculty = remember(query) {
        Repository.getCachedFaculty(
            query = query.ifBlank { null },
            limit = 50,
            offset = 0
        )
    }

    val state = rememberPaginatedListState(
        cached = cachedFaculty,
        pageSize = 50,
        query,
        fetchInitial = {
            Repository.getFaculty(
                query = query.ifBlank { null },
                limit = 50,
                offset = 0
            )
        },
        fetchMore = { offset ->
            Repository.getFaculty(
                query = query.ifBlank { null },
                limit = 50,
                offset = offset
            )
        }
    )

    ListScreenScaffold(
        title = "Faculty Directory",
        isLoading = state.isLoading,
        error = state.error,
        items = state.items,
        emptyMessage = "No faculty found",
        shimmerCount = 5,
        listSpacing = 8,
        hasBottomNavBar = true,
        isLoadingMore = state.isLoadingMore,
        onLoadMore = state.onLoadMore,
        onRetry = state.onRetry,
        searchContent = {
            FluidSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "Search by faculty name",
                modifier = Modifier.padding(16.dp)
            )
        }
    ) { faculty ->
        FacultyRow(faculty = faculty, onClick = { onFacultyClick(faculty.id) })
    }
}
