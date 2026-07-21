package net.vplaygames.gbpuat.ui.screens.detail

import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.common.DetailScreenScaffold
import net.vplaygames.gbpuat.ui.components.common.DetailSectionHeader
import net.vplaygames.gbpuat.ui.components.common.EmptySectionCard
import net.vplaygames.gbpuat.ui.components.common.rememberDualDetailState
import net.vplaygames.gbpuat.ui.components.student.ExamScheduleItem
import net.vplaygames.gbpuat.ui.components.student.ProfileCard

@Composable
fun StudentDetailScreen(
    studentId: String,
    onNavigateToExam: (String) -> Unit,
    onNavigateToRoom: (String) -> Unit,
    onNavigateToFaculty: (String) -> Unit,
    onBack: () -> Unit
) {
    val (student, exams, isLoading, error) = rememberDualDetailState(
        key = studentId,
        initialSecondary = emptyList()
    ) {
        val detail = Repository.getStudentDetail(studentId)
        val studentExams = Repository.getStudentExams(studentId)
        detail to studentExams
    }

    DetailScreenScaffold(
        title = "Student Profile",
        isLoading = isLoading,
        error = error,
        data = student,
        onBack = onBack
    ) { s ->
        item {
            ProfileCard(student = s)
        }

        item {
            DetailSectionHeader(title = "Exam Schedule")
        }

        if (exams.isEmpty()) {
            item {
                EmptySectionCard(message = "No exams scheduled for this student.")
            }
        } else {
            items(exams) { allocation ->
                ExamScheduleItem(
                    allocation = allocation,
                    onNavigateToExam = onNavigateToExam,
                    onNavigateToRoom = onNavigateToRoom,
                    onNavigateToFaculty = onNavigateToFaculty
                )
            }
        }
    }
}
