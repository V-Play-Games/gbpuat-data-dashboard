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
import net.vplaygames.gbpuat.android.ui.components.common.EmptySectionCard
import net.vplaygames.gbpuat.android.ui.components.student.ExamScheduleItem
import net.vplaygames.gbpuat.android.ui.components.student.ProfileCard
import net.vplaygames.gbpuat.api.ExamAllocationDetail
import net.vplaygames.gbpuat.model.ConsolidatedStudent

@Composable
fun StudentDetailScreen(
    studentId: String,
    onNavigateToExam: (String) -> Unit,
    onNavigateToRoom: (String) -> Unit,
    onNavigateToFaculty: (String) -> Unit,
    onBack: () -> Unit
) {
    var student by remember { mutableStateOf<ConsolidatedStudent?>(null) }
    var exams by remember { mutableStateOf(emptyList<ExamAllocationDetail>()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(studentId) {
        try {
            student = Repository.getStudentDetail(studentId)
            exams = Repository.getStudentExams(studentId)
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            error = e.localizedMessage ?: "Unknown server error"
        }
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
