package net.vplaygames.gbpuat.android.ui.components.course

import androidx.compose.runtime.Composable
import net.vplaygames.gbpuat.android.ui.components.common.AvatarRowCard
import net.vplaygames.gbpuat.android.ui.components.common.AvatarRowLayout
import net.vplaygames.gbpuat.model.Course

@Composable
fun CourseRow(course: Course, onClick: () -> Unit) {
    AvatarRowCard(
        title = course.name,
        onClick = onClick,
        layout = AvatarRowLayout.TEXT_ONLY,
        accentHeader = course.id,
        subtitle = "Students: ${course.studentCount}"
    )
}
