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
import net.vplaygames.gbpuat.android.ui.components.room.RoomHeaderCard
import net.vplaygames.gbpuat.android.ui.components.room.RoomScheduleItem
import net.vplaygames.gbpuat.api.RoomSlot
import net.vplaygames.gbpuat.model.Room

@Composable
fun RoomDetailScreen(
    roomId: String,
    onNavigateToExam: (String) -> Unit,
    onNavigateToCourse: (String) -> Unit,
    onNavigateToFaculty: (String) -> Unit,
    onBack: () -> Unit
) {
    var room by remember { mutableStateOf<Room?>(null) }
    var schedule by remember { mutableStateOf(emptyList<RoomSlot>()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(roomId) {
        try {
            room = Repository.getRoomDetail(roomId)
            schedule = Repository.getRoomSchedule(roomId)
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            error = e.localizedMessage ?: "Unknown server error"
        }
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
