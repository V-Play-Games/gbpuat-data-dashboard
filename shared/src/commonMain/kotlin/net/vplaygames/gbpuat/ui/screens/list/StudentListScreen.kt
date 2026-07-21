package net.vplaygames.gbpuat.ui.screens.list

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.common.FilterChipRow
import net.vplaygames.gbpuat.ui.components.common.FluidSearchField
import net.vplaygames.gbpuat.ui.components.common.ListScreenScaffold
import net.vplaygames.gbpuat.ui.components.common.rememberPaginatedListState
import net.vplaygames.gbpuat.ui.components.student.StudentRow
import net.vplaygames.gbpuat.ui.theme.GlowRed

@Composable
fun StudentListScreen(
    onStudentClick: (String) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedBatch by rememberSaveable { mutableStateOf<String?>(null) }

    val cachedStudents = remember(query, selectedBatch) {
        Repository.getCachedStudents(
            query = query.ifBlank { null },
            batch = selectedBatch,
            limit = 50,
            offset = 0
        )
    }

    val state = rememberPaginatedListState(
        cached = cachedStudents,
        pageSize = 50,
        query, selectedBatch,
        fetchInitial = {
            Repository.getStudents(
                query = query.ifBlank { null },
                batch = selectedBatch,
                limit = 50,
                offset = 0
            )
        },
        fetchMore = { offset ->
            Repository.getStudents(
                query = query.ifBlank { null },
                batch = selectedBatch,
                limit = 50,
                offset = offset
            )
        }
    )

    val batchOptions = listOf(
        "2015", "2016", "2017", "2018", "2019",
        "2020", "2021", "2022", "2023", "2024", "2025"
    )

    ListScreenScaffold(
        title = "Students Directory",
        isLoading = state.isLoading,
        error = state.error,
        items = state.items,
        emptyMessage = "No students found",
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
                placeholder = "Search by name or student ID",
                modifier = Modifier.padding(16.dp)
            )
        },
        filterContent = {
            Column {
                Text(
                    text = "Filter by Batch",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    color = GlowRed
                )
                FilterChipRow(
                    items = batchOptions,
                    selectedItem = selectedBatch,
                    onItemSelected = { selectedBatch = it },
                    labelMapper = { it },
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }
    ) { student ->
        StudentRow(student = student, onClick = { onStudentClick(student.id) })
    }
}
