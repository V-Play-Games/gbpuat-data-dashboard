package net.vplaygames.gbpuat.android.ui.screen.list

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import net.vplaygames.gbpuat.android.data.Repository
import net.vplaygames.gbpuat.android.ui.components.common.FilterChipRow
import net.vplaygames.gbpuat.android.ui.components.common.FluidSearchField
import net.vplaygames.gbpuat.android.ui.components.common.ListScreenScaffold
import net.vplaygames.gbpuat.android.ui.components.student.StudentRow
import net.vplaygames.gbpuat.model.ConsolidatedStudent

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

    var students by remember(cachedStudents) {
        mutableStateOf(cachedStudents ?: emptyList())
    }
    var isLoading by remember(cachedStudents) {
        mutableStateOf(cachedStudents == null)
    }
    var error by remember { mutableStateOf<String?>(null) }

    var offset by rememberSaveable(query, selectedBatch) { mutableStateOf(0) }
    var hasMore by rememberSaveable(query, selectedBatch) { mutableStateOf(true) }
    var isLoadingMore by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val isDark = isSystemInDarkTheme()

    val batchOptions = listOf(
        "2015", "2016", "2017", "2018", "2019",
        "2020", "2021", "2022", "2023", "2024", "2025"
    )

    LaunchedEffect(query, selectedBatch) {
        if (cachedStudents == null) {
            isLoading = true
        }
        error = null
        try {
            val result = Repository.getStudents(
                query = query.ifBlank { null },
                batch = selectedBatch,
                limit = 50,
                offset = 0
            )
            students = result
            offset = result.size
            hasMore = result.size == 50
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            error = e.localizedMessage ?: "Unknown server error"
        }
    }

    ListScreenScaffold(
        title = "Students Directory",
        isLoading = isLoading,
        error = error,
        items = students,
        emptyMessage = "No students found",
        shimmerCount = 5,
        listSpacing = 8,
        hasBottomNavBar = true,
        isLoadingMore = isLoadingMore,
        onLoadMore = {
            if (!isLoading && !isLoadingMore && hasMore) {
                isLoadingMore = true
                scope.launch {
                    try {
                        val result = Repository.getStudents(
                            query = query.ifBlank { null },
                            batch = selectedBatch,
                            limit = 50,
                            offset = offset
                        )
                        students = students + result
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
                    color = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626)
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
