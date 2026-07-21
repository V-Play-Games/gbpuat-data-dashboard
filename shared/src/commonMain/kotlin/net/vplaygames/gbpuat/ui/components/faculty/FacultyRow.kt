package net.vplaygames.gbpuat.ui.components.faculty

import androidx.compose.runtime.Composable
import net.vplaygames.gbpuat.ui.components.common.AvatarRowCard
import net.vplaygames.gbpuat.ui.components.common.AvatarRowLayout
import net.vplaygames.gbpuat.ui.components.common.capitalizeCompat
import net.vplaygames.gbpuat.model.Faculty

@Composable
fun FacultyRow(
    faculty: Faculty,
    onClick: () -> Unit
) {
    val initial = faculty.name.replace("Dr. ", "").firstOrNull()?.toString()?.uppercase() ?: ""
    val deptLabel = faculty.departmentId?.replace("department_", "")?.replace("_", " ")
        ?.capitalizeCompat() ?: "N/A"

    AvatarRowCard(
        title = faculty.name,
        onClick = onClick,
        layout = AvatarRowLayout.AVATAR,
        initial = initial,
        subtitle = deptLabel
    )
}
