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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import net.vplaygames.gbpuat.android.data.Repository
import net.vplaygames.gbpuat.android.ui.components.common.FilterChipRow
import net.vplaygames.gbpuat.android.ui.components.common.ListScreenScaffold
import net.vplaygames.gbpuat.android.ui.components.exam.ExamRow
import net.vplaygames.gbpuat.model.Exam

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
            limit = 50
        )
    }

    var exams by remember(cachedExams) {
        mutableStateOf(cachedExams ?: emptyList())
    }
    var isLoading by remember(cachedExams) {
        mutableStateOf(cachedExams == null)
    }
    var error by remember { mutableStateOf<String?>(null) }

    val isDark = isSystemInDarkTheme()
    val semOptions = listOf("I Sem", "II Sem")

    LaunchedEffect(selectedSem, selectedDate) {
        if (cachedExams == null) {
            isLoading = true
        }
        error = null
        try {
            exams = Repository.getExams(
                date = selectedDate,
                semester = selectedSem,
                limit = 50
            )
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            error = e.localizedMessage ?: "Unknown server error"
        }
    }

    ListScreenScaffold(
        title = "Academic Exams",
        isLoading = isLoading,
        error = error,
        items = exams,
        emptyMessage = "No exams scheduled.",
        shimmerCount = 5,
        listSpacing = 12,
        hasBottomNavBar = true,
        onRetry = {
            val currentSem = selectedSem
            selectedSem = null
            selectedSem = currentSem
        },
        filterContent = {
            Column {
                Text(
                    text = "Semester Filter",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    color = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626)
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
