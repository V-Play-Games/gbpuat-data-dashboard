package net.vplaygames.gbpuat.android.ui.screen.list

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
import kotlinx.coroutines.launch
import net.vplaygames.gbpuat.android.data.Repository
import net.vplaygames.gbpuat.android.ui.components.common.FluidSearchField
import net.vplaygames.gbpuat.android.ui.components.common.ListScreenScaffold
import net.vplaygames.gbpuat.android.ui.components.faculty.FacultyRow
import net.vplaygames.gbpuat.model.Faculty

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

    var facultyList by remember(cachedFaculty) {
        mutableStateOf(cachedFaculty ?: emptyList())
    }
    var isLoading by remember(cachedFaculty) {
        mutableStateOf(cachedFaculty == null)
    }
    var error by remember { mutableStateOf<String?>(null) }

    var offset by rememberSaveable(query) { mutableStateOf(0) }
    var hasMore by rememberSaveable(query) { mutableStateOf(true) }
    var isLoadingMore by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(query) {
        if (cachedFaculty == null) {
            isLoading = true
        }
        error = null
        try {
            val result = Repository.getFaculty(
                query = query.ifBlank { null },
                limit = 50,
                offset = 0
            )
            facultyList = result
            offset = result.size
            hasMore = result.size == 50
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            error = e.localizedMessage ?: "Unknown server error"
        }
    }

    ListScreenScaffold(
        title = "Faculty Directory",
        isLoading = isLoading,
        error = error,
        items = facultyList,
        emptyMessage = "No faculty found",
        shimmerCount = 5,
        listSpacing = 8,
        hasBottomNavBar = true,
        isLoadingMore = isLoadingMore,
        onLoadMore = {
            if (!isLoading && !isLoadingMore && hasMore) {
                isLoadingMore = true
                scope.launch {
                    try {
                        val result = Repository.getFaculty(
                            query = query.ifBlank { null },
                            limit = 50,
                            offset = offset
                        )
                        facultyList = facultyList + result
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
