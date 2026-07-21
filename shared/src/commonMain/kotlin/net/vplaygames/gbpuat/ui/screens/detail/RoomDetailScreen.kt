package net.vplaygames.gbpuat.ui.screens.detail

import androidx.compose.runtime.Composable
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.common.DetailScreenScaffold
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
    DetailScreenScaffold(
        title = "Room Details",
        key = roomId,
        dataFetcher = { Repository.getRoomDetail(it) },
        itemsFetcher = { Repository.getRoomSchedule(it) },
        onBack = onBack,
        header = { r -> RoomHeaderCard(room = r) },
        sectionTitle = "Room Schedule Timeline"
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
