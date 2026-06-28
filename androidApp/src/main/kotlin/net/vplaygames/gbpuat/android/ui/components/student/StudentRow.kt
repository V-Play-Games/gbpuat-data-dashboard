package net.vplaygames.gbpuat.android.ui.components.student

import androidx.compose.runtime.Composable
import net.vplaygames.gbpuat.android.ui.components.common.AvatarRowCard
import net.vplaygames.gbpuat.android.ui.components.common.AvatarRowLayout
import net.vplaygames.gbpuat.model.ConsolidatedStudent

@Composable
fun StudentRow(
    student: ConsolidatedStudent,
    onClick: () -> Unit
) {
    val initial = student.name.firstOrNull()?.toString()?.uppercase() ?: ""

    AvatarRowCard(
        title = student.name,
        onClick = onClick,
        layout = AvatarRowLayout.AVATAR,
        initial = initial,
        subtitle = "${student.course} • Batch ${student.batch}"
    )
}
