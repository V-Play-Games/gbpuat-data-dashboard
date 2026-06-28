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
import net.vplaygames.gbpuat.android.ui.components.course.CourseExamItem
import net.vplaygames.gbpuat.android.ui.components.course.CourseHeaderCard
import net.vplaygames.gbpuat.model.Course
import net.vplaygames.gbpuat.model.Exam

@Composable
fun CourseDetailScreen(
    courseId: String,
    onNavigateToFaculty: (String) -> Unit,
    onNavigateToExam: (String) -> Unit,
    onBack: () -> Unit
) {
    var course by remember { mutableStateOf<Course?>(null) }
    var exams by remember { mutableStateOf(emptyList<Exam>()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(courseId) {
        try {
            course = Repository.getCourseDetail(courseId)
            exams = Repository.getExams(courseId = courseId)
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            error = e.localizedMessage ?: "Unknown server error"
        }
    }

    DetailScreenScaffold(
        title = "Course Info",
        isLoading = isLoading,
        error = error,
        data = course,
        onBack = onBack
    ) { c ->
        item {
            CourseHeaderCard(
                course = c,
                onNavigateToFaculty = onNavigateToFaculty
            )
        }

        item {
            DetailSectionHeader(title = "Course Exams")
        }

        if (exams.isEmpty()) {
            item {
                EmptySectionCard(message = "No exams scheduled for this course.")
            }
        } else {
            items(exams) { exam ->
                CourseExamItem(exam = exam, onClick = { onNavigateToExam(exam.id) })
            }
        }
    }
}
