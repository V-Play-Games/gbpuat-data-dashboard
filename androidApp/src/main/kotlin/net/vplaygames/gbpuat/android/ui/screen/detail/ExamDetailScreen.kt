package net.vplaygames.gbpuat.android.ui.screen.detail

import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import net.vplaygames.gbpuat.android.data.Repository
import net.vplaygames.gbpuat.android.ui.components.common.DetailScreenScaffold
import net.vplaygames.gbpuat.android.ui.components.common.DetailSectionHeader
import net.vplaygames.gbpuat.android.ui.components.exam.AllocationCard
import net.vplaygames.gbpuat.android.ui.components.exam.ExamHeaderCard
import net.vplaygames.gbpuat.model.Exam

@Composable
fun ExamDetailScreen(
    examId: String,
    onNavigateToCourse: (String) -> Unit,
    onNavigateToRoom: (String) -> Unit,
    onNavigateToFaculty: (String) -> Unit,
    onNavigateToStudent: (String) -> Unit,
    onBack: () -> Unit
) {
    var exam by remember { mutableStateOf<Exam?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(examId) {
        try {
            exam = Repository.getExamDetail(examId)
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            error = e.localizedMessage ?: "Unknown server error"
        }
    }

    DetailScreenScaffold(
        title = "Exam Allocation Info",
        isLoading = isLoading,
        error = error,
        data = exam,
        onBack = onBack
    ) { e ->
        item {
            ExamHeaderCard(exam = e, onNavigateToCourse = onNavigateToCourse)
        }

        item {
            DetailSectionHeader(title = "Seating Allocations")
        }

        items(e.allocations) { allocation ->
            AllocationCard(
                allocation = allocation,
                onNavigateToRoom = onNavigateToRoom,
                onNavigateToFaculty = onNavigateToFaculty,
                onNavigateToStudent = onNavigateToStudent
            )
        }
    }
}
