package net.vplaygames.gbpuat.ui.screens.detail

import androidx.compose.runtime.Composable
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.common.DetailScreenScaffold
import net.vplaygames.gbpuat.ui.components.department.DepartmentHeaderCard
import net.vplaygames.gbpuat.ui.components.department.FacultyMemberItem

@Composable
fun DepartmentDetailScreen(
    departmentId: String,
    onNavigateToFaculty: (String) -> Unit,
    onBack: () -> Unit
) {
    DetailScreenScaffold(
        title = "Department Directory",
        key = departmentId,
        dataFetcher = { Repository.getDepartmentDetail(it) },
        onBack = onBack,
        header = { d -> DepartmentHeaderCard(department = d) },
        sectionTitle = "Faculty Directory",
        items = { it.faculties }
    ) { facId ->
        FacultyMemberItem(
            facultyId = facId,
            onClick = { onNavigateToFaculty(facId) }
        )
    }
}
