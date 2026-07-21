package net.vplaygames.gbpuat.ui.screens.detail

import androidx.compose.runtime.Composable
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.common.StandardDetailScreenScaffold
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
    val (
        faculty,
        duties,
        isLoading,
        error
    ) = rememberDualDetailState(facultyId) {
        val detail = Repository.getFacultyDetail(facultyId)
        val facultyDuties = Repository.getFacultyDuties(facultyId)
        detail to facultyDuties
    }

    StandardDetailScreenScaffold(
        title = "Faculty Profile",
        isLoading = isLoading,
        error = error,
        data = faculty,
        onBack = onBack,
        header = { f ->
            FacultyProfileCard(
                faculty = f,
                onNavigateToDepartment = onNavigateToDepartment
            )
        },
        sectionTitle = "Invigilation Duties",
        items = { duties },
        emptyMessage = "No duties scheduled."
    ) { duty ->
        DutyTimelineItem(
            duty = duty,
            onNavigateToExam = onNavigateToExam,
            onNavigateToRoom = onNavigateToRoom
        )
    }
}
