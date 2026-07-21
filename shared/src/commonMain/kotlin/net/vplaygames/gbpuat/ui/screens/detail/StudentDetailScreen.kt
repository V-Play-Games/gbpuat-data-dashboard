package net.vplaygames.gbpuat.ui.screens.detail

import androidx.compose.runtime.Composable
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.common.StandardDetailScreenScaffold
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
    val (
        student,
        exams,
        isLoading,
        error
    ) = rememberDualDetailState(studentId) {
        val detail = Repository.getStudentDetail(studentId)
        val studentExams = Repository.getStudentExams(studentId)
        detail to studentExams
    }

    StandardDetailScreenScaffold(
        title = "Student Profile",
        isLoading = isLoading,
        error = error,
        data = student,
        onBack = onBack,
        header = { s -> ProfileCard(student = s) },
        sectionTitle = "Exam Schedule",
        items = { exams },
        emptyMessage = "No exams scheduled for this student."
    ) { allocation ->
        ExamScheduleItem(
            allocation = allocation,
            onNavigateToExam = onNavigateToExam,
            onNavigateToRoom = onNavigateToRoom,
            onNavigateToFaculty = onNavigateToFaculty
        )
    }
}
