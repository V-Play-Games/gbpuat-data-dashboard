package net.vplaygames.gbpuat.ui.screens.detail

import androidx.compose.runtime.Composable
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.common.DetailScreenScaffold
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
    DetailScreenScaffold(
        title = "Exam Allocation Info",
        key = examId,
        dataFetcher = { Repository.getExamDetail(it) },
        onBack = onBack,
        header = { e -> ExamHeaderCard(exam = e, onNavigateToCourse = onNavigateToCourse) },
        sectionTitle = "Seating Allocations",
        items = { it.allocations }
    ) { allocation ->
        AllocationCard(
            allocation = allocation,
            onNavigateToRoom = onNavigateToRoom,
            onNavigateToFaculty = onNavigateToFaculty,
            onNavigateToStudent = onNavigateToStudent
        )
    }
}
