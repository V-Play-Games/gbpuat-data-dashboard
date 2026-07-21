package net.vplaygames.gbpuat.ui.screens.detail

import androidx.compose.runtime.Composable
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.common.StandardDetailScreenScaffold
import net.vplaygames.gbpuat.ui.components.common.rememberDualDetailState
import net.vplaygames.gbpuat.ui.components.room.RoomHeaderCard
import net.vplaygames.gbpuat.ui.components.room.RoomScheduleItem

@Composable
fun RoomDetailScreen(
    roomId: String,
    onNavigateToExam: (String) -> Unit,
    onNavigateToCourse: (String) -> Unit,
    onNavigateToFaculty: (String) -> Unit,
    onBack: () -> Unit
) {
    val (
        room,
        schedule,
        isLoading,
        error
    ) = rememberDualDetailState(roomId) {
        val detail = Repository.getRoomDetail(roomId)
        val roomSchedule = Repository.getRoomSchedule(roomId)
        detail to roomSchedule
    }

    StandardDetailScreenScaffold(
        title = "Room Details",
        isLoading = isLoading,
        error = error,
        data = room,
        onBack = onBack,
        header = { r -> RoomHeaderCard(room = r) },
        sectionTitle = "Room Schedule Timeline",
        items = { schedule },
        emptyMessage = "No exams scheduled in this room."
    ) { slot ->
        RoomScheduleItem(
            slot = slot,
            onNavigateToExam = {
                val formattedCourseId = slot.courseId.lowercase().replace("/", "_")
                val formattedDate = slot.date.replace("-", "_")
                onNavigateToExam("exam_${formattedDate}_$formattedCourseId")
            },
            onNavigateToCourse = onNavigateToCourse,
            onNavigateToFaculty = onNavigateToFaculty
        )
    }
}
