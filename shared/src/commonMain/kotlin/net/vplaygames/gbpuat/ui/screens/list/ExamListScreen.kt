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
import net.vplaygames.gbpuat.ui.components.common.ListScreenScaffold
import net.vplaygames.gbpuat.ui.components.common.rememberPaginatedListState
import net.vplaygames.gbpuat.ui.components.exam.ExamRow
import net.vplaygames.gbpuat.ui.theme.GlowRed

@Composable
fun ExamListScreen(
    onExamClick: (String) -> Unit
) {
    var selectedSem by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedDate by rememberSaveable { mutableStateOf<String?>(null) }

    val cachedExams = remember(selectedSem, selectedDate) {
        Repository.getCachedExams(
            date = selectedDate,
            semester = selectedSem,
            limit = 50,
            offset = 0
        )
    }

    val state = rememberPaginatedListState(
        cached = cachedExams,
        pageSize = 50,
        selectedSem, selectedDate,
        fetchInitial = {
            Repository.getExams(
                date = selectedDate,
                semester = selectedSem,
                limit = 50,
                offset = 0
            )
        },
        fetchMore = { offset ->
            Repository.getExams(
                date = selectedDate,
                semester = selectedSem,
                limit = 50,
                offset = offset
            )
        }
    )

    val semOptions = listOf("I Sem", "II Sem")

    ListScreenScaffold(
        title = "Academic Exams",
        isLoading = state.isLoading,
        error = state.error,
        items = state.items,
        emptyMessage = "No exams scheduled.",
        shimmerCount = 5,
        listSpacing = 12,
        hasBottomNavBar = true,
        isLoadingMore = state.isLoadingMore,
        onLoadMore = state.onLoadMore,
        onRetry = state.onRetry,
        filterContent = {
            Column {
                Text(
                    text = "Semester Filter",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    color = GlowRed
                )
                FilterChipRow(
                    items = semOptions,
                    selectedItem = selectedSem,
                    onItemSelected = { selectedSem = it },
                    labelMapper = { it },
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }
    ) { exam ->
        ExamRow(exam = exam, onClick = { onExamClick(exam.id) })
    }
}
