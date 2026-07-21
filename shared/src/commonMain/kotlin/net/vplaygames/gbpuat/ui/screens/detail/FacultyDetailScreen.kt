package net.vplaygames.gbpuat.ui.screens.detail

import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.common.DetailScreenScaffold
import net.vplaygames.gbpuat.ui.components.common.DetailSectionHeader
import net.vplaygames.gbpuat.ui.components.common.EmptySectionCard
import net.vplaygames.gbpuat.ui.components.common.rememberDualDetailState
import net.vplaygames.gbpuat.ui.components.faculty.DutyTimelineItem
import net.vplaygames.gbpuat.ui.components.faculty.FacultyProfileCard

@Composable
fun FacultyDetailScreen(
    facultyId: String,
    onNavigateToDepartment: (String) -> Unit,
    onNavigateToExam: (String) -> Unit,
    onNavigateToRoom: (String) -> Unit,
    onBack: () -> Unit
) {
    val (faculty, duties, isLoading, error) = rememberDualDetailState(
        key = facultyId,
        initialSecondary = emptyList()
    ) {
        val detail = Repository.getFacultyDetail(facultyId)
        val facultyDuties = Repository.getFacultyDuties(facultyId)
        detail to facultyDuties
    }

    DetailScreenScaffold(
        title = "Faculty Profile",
        isLoading = isLoading,
        error = error,
        data = faculty,
        onBack = onBack
    ) { f ->
        item {
            FacultyProfileCard(
                faculty = f,
                onNavigateToDepartment = onNavigateToDepartment
            )
        }

        item {
            DetailSectionHeader(title = "Invigilation Duties")
        }

        if (duties.isEmpty()) {
            item {
                EmptySectionCard(message = "No duties scheduled.")
            }
        } else {
            items(duties) { duty ->
                DutyTimelineItem(
                    duty = duty,
                    onNavigateToExam = onNavigateToExam,
                    onNavigateToRoom = onNavigateToRoom
                )
            }
        }
    }
}
