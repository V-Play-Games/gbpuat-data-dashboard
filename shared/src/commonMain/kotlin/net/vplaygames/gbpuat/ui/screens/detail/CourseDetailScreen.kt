package net.vplaygames.gbpuat.ui.screens.detail

import androidx.compose.runtime.Composable
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.common.DetailScreenScaffold
import net.vplaygames.gbpuat.ui.components.course.CourseExamItem
import net.vplaygames.gbpuat.ui.components.course.CourseHeaderCard

@Composable
fun CourseDetailScreen(
    courseId: String,
    onNavigateToFaculty: (String) -> Unit,
    onNavigateToExam: (String) -> Unit,
    onBack: () -> Unit
) {
    DetailScreenScaffold(
        title = "Course Info",
        key = courseId,
        dataFetcher = { Repository.getCourseDetail(it) },
        itemsFetcher = { Repository.getExams(it) },
        onBack = onBack,
        header = { c ->
            CourseHeaderCard(
                course = c,
                onNavigateToFaculty = onNavigateToFaculty
            )
        },
        sectionTitle = "Course Exams"
    ) { exam ->
        CourseExamItem(exam = exam, onClick = { onNavigateToExam(exam.id) })
    }
}
