package net.vplaygames.gbpuat.ui.screens.detail

import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.common.DetailScreenScaffold
import net.vplaygames.gbpuat.ui.components.common.DetailSectionHeader
import net.vplaygames.gbpuat.ui.components.common.EmptySectionCard
import net.vplaygames.gbpuat.ui.components.common.rememberDetailState
import net.vplaygames.gbpuat.ui.components.department.DepartmentHeaderCard
import net.vplaygames.gbpuat.ui.components.department.FacultyMemberItem

@Composable
fun DepartmentDetailScreen(
    departmentId: String,
    onNavigateToFaculty: (String) -> Unit,
    onBack: () -> Unit
) {
    val (department, isLoading, error) = rememberDetailState(departmentId) {
        Repository.getDepartmentDetail(departmentId)
    }

    DetailScreenScaffold(
        title = "Department Directory",
        isLoading = isLoading,
        error = error,
        data = department,
        onBack = onBack
    ) { d ->
        item {
            DepartmentHeaderCard(department = d)
        }

        item {
            DetailSectionHeader(title = "Faculty Directory")
        }

        if (d.faculties.isEmpty()) {
            item {
                EmptySectionCard(message = "No faculty listed in this department.")
            }
        } else {
            items(d.faculties) { facId ->
                FacultyMemberItem(
                    facultyId = facId,
                    onClick = { onNavigateToFaculty(facId) }
                )
            }
        }
    }
}
