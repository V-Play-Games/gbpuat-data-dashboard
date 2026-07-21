package net.vplaygames.gbpuat.ui.screens.detail

import androidx.compose.runtime.Composable
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.common.DetailScreenScaffold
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
    DetailScreenScaffold(
        title = "Faculty Profile",
        key = facultyId,
        dataFetcher = { Repository.getFacultyDetail(it) },
        itemsFetcher = { Repository.getFacultyDuties(it) },
        onBack = onBack,
        header = { f ->
            FacultyProfileCard(
                faculty = f,
                onNavigateToDepartment = onNavigateToDepartment
            )
        },
        sectionTitle = "Invigilation Duties"
    ) { duty ->
        DutyTimelineItem(
            duty = duty,
            onNavigateToExam = onNavigateToExam,
            onNavigateToRoom = onNavigateToRoom
        )
    }
}
