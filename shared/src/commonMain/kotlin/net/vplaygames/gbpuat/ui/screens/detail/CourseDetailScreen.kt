package net.vplaygames.gbpuat.ui.screens.detail

import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.common.DetailScreenScaffold
import net.vplaygames.gbpuat.ui.components.common.DetailSectionHeader
import net.vplaygames.gbpuat.ui.components.common.EmptySectionCard
import net.vplaygames.gbpuat.ui.components.common.rememberDualDetailState
import net.vplaygames.gbpuat.ui.components.course.CourseExamItem
import net.vplaygames.gbpuat.ui.components.course.CourseHeaderCard

@Composable
fun CourseDetailScreen(
    courseId: String,
    onNavigateToFaculty: (String) -> Unit,
    onNavigateToExam: (String) -> Unit,
    onBack: () -> Unit
) {
    val (course, exams, isLoading, error) = rememberDualDetailState(
        key = courseId,
        initialSecondary = emptyList()
    ) {
        val detail = Repository.getCourseDetail(courseId)
        val courseExams = Repository.getExams(courseId = courseId)
        detail to courseExams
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
