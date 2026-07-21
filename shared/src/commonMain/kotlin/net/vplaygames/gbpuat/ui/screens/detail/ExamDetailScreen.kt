package net.vplaygames.gbpuat.ui.screens.detail

import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.common.DetailScreenScaffold
import net.vplaygames.gbpuat.ui.components.common.DetailSectionHeader
import net.vplaygames.gbpuat.ui.components.common.EmptySectionCard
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
    val (exam, isLoading, error) = rememberDetailState(examId) {
        Repository.getExamDetail(examId)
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

        if (e.allocations.isEmpty()) {
            item {
                EmptySectionCard(message = "No duties scheduled.")
            }
        } else {
            items(e.allocations) { allocation ->
                AllocationCard(
                    allocation = allocation,
                    onNavigateToRoom = onNavigateToRoom,
                    onNavigateToFaculty = onNavigateToFaculty,
                    onNavigateToStudent = onNavigateToStudent
                )
            }
        }    }
}
