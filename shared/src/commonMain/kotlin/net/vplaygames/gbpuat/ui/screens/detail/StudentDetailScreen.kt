package net.vplaygames.gbpuat.ui.screens.detail

import androidx.compose.runtime.Composable
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.common.DetailScreenScaffold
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
    DetailScreenScaffold(
        title = "Student Profile",
        key = studentId,
        dataFetcher = { Repository.getStudentDetail(it) },
        itemsFetcher = { Repository.getStudentExams(it) },
        onBack = onBack,
        header = { s -> ProfileCard(student = s) },
        sectionTitle = "Exam Schedule"
    ) { allocation ->
        ExamScheduleItem(
            allocation = allocation,
            onNavigateToExam = onNavigateToExam,
            onNavigateToRoom = onNavigateToRoom,
            onNavigateToFaculty = onNavigateToFaculty
        )
    }
}
