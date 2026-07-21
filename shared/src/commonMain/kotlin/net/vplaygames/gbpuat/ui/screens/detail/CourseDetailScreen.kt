package net.vplaygames.gbpuat.ui.screens.detail

import androidx.compose.runtime.Composable
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.common.StandardDetailScreenScaffold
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
    val (
        course,
        exams,
        isLoading,
        error
    ) = rememberDualDetailState(courseId) {
        val detail = Repository.getCourseDetail(courseId)
        val courseExams = Repository.getExams(courseId = courseId)
        detail to courseExams
    }

    StandardDetailScreenScaffold(
        title = "Course Info",
        isLoading = isLoading,
        error = error,
        data = course,
        onBack = onBack,
        header = { c ->
            CourseHeaderCard(
                course = c,
                onNavigateToFaculty = onNavigateToFaculty
            )
        },
        sectionTitle = "Course Exams",
        items = { exams },
        emptyMessage = "No exams scheduled for this course."
    ) { exam ->
        CourseExamItem(exam = exam, onClick = { onNavigateToExam(exam.id) })
    }
}
