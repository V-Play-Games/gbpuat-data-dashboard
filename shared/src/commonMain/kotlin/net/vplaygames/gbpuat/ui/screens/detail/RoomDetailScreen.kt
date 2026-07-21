package net.vplaygames.gbpuat.ui.screens.detail

import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.common.DetailScreenScaffold
import net.vplaygames.gbpuat.ui.components.common.DetailSectionHeader
import net.vplaygames.gbpuat.ui.components.common.EmptySectionCard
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
    val (room, schedule, isLoading, error) = rememberDualDetailState(
        key = roomId,
        initialSecondary = emptyList()
    ) {
        val detail = Repository.getRoomDetail(roomId)
        val roomSchedule = Repository.getRoomSchedule(roomId)
        detail to roomSchedule
    }

    DetailScreenScaffold(
        title = "Room Details",
        isLoading = isLoading,
        error = error,
        data = room,
        onBack = onBack
    ) { r ->
        item {
            RoomHeaderCard(room = r)
        }

        item {
            DetailSectionHeader(title = "Room Schedule Timeline")
        }

        if (schedule.isEmpty()) {
            item {
                EmptySectionCard(message = "No exams scheduled in this room.")
            }
        } else {
            items(schedule) { slot ->
                RoomScheduleItem(
                    slot = slot,
                    onNavigateToExam = {
                        val formattedCourseId =
                            slot.courseId.lowercase().replace("/", "_")
                        val formattedDate = slot.date.replace("-", "_")
                        onNavigateToExam("exam_${formattedDate}_$formattedCourseId")
                    },
                    onNavigateToCourse = onNavigateToCourse,
                    onNavigateToFaculty = onNavigateToFaculty
                )
            }
        }
    }
}
