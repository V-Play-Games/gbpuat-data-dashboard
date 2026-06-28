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
import net.vplaygames.gbpuat.android.ui.components.faculty.DutyTimelineItem
import net.vplaygames.gbpuat.android.ui.components.faculty.FacultyProfileCard
import net.vplaygames.gbpuat.api.InvigilationDuty
import net.vplaygames.gbpuat.model.Faculty

@Composable
fun FacultyDetailScreen(
    facultyId: String,
    onNavigateToDepartment: (String) -> Unit,
    onNavigateToExam: (String) -> Unit,
    onNavigateToRoom: (String) -> Unit,
    onBack: () -> Unit
) {
    var faculty by remember { mutableStateOf<Faculty?>(null) }
    var duties by remember { mutableStateOf(emptyList<InvigilationDuty>()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(facultyId) {
        try {
            faculty = Repository.getFacultyDetail(facultyId)
            duties = Repository.getFacultyDuties(facultyId)
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            error = e.localizedMessage ?: "Unknown server error"
        }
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
