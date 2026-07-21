package net.vplaygames.gbpuat.ui.screens.detail

import androidx.compose.runtime.Composable
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.common.StandardDetailScreenScaffold
import net.vplaygames.gbpuat.ui.components.common.rememberDetailState
import net.vplaygames.gbpuat.ui.components.exam.AllocationCard
import net.vplaygames.gbpuat.ui.components.exam.ExamHeaderCard

@Composable
fun ExamDetailScreen(
    examId: String,
    onNavigateToCourse: (String) -> Unit,
    onNavigateToRoom: (String) -> Unit,
    onNavigateToFaculty: (String) -> Unit,
    onNavigateToStudent: (String) -> Unit,
    onBack: () -> Unit
) {
    val (
        exam,
        isLoading,
        error
    ) = rememberDetailState(examId) {
        Repository.getExamDetail(examId)
    }

    StandardDetailScreenScaffold(
        title = "Exam Allocation Info",
        isLoading = isLoading,
        error = error,
        data = exam,
        onBack = onBack,
        header = { e -> ExamHeaderCard(exam = e, onNavigateToCourse = onNavigateToCourse) },
        sectionTitle = "Seating Allocations",
        items = { it.allocations },
        emptyMessage = "No allocations listed."
    ) { allocation ->
        AllocationCard(
            allocation = allocation,
            onNavigateToRoom = onNavigateToRoom,
            onNavigateToFaculty = onNavigateToFaculty,
            onNavigateToStudent = onNavigateToStudent
        )
    }
}
