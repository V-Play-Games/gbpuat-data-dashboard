package net.vplaygames.gbpuat.ui.screens.detail

import androidx.compose.runtime.Composable
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.common.StandardDetailScreenScaffold
import net.vplaygames.gbpuat.ui.components.common.rememberDetailState
import net.vplaygames.gbpuat.ui.components.department.DepartmentHeaderCard
import net.vplaygames.gbpuat.ui.components.department.FacultyMemberItem

@Composable
fun DepartmentDetailScreen(
    departmentId: String,
    onNavigateToFaculty: (String) -> Unit,
    onBack: () -> Unit
) {
    val (
        department,
        isLoading,
        error
    ) = rememberDetailState(departmentId) {
        Repository.getDepartmentDetail(departmentId)
    }

    StandardDetailScreenScaffold(
        title = "Department Directory",
        isLoading = isLoading,
        error = error,
        data = department,
        onBack = onBack,
        header = { d -> DepartmentHeaderCard(department = d) },
        sectionTitle = "Faculty Directory",
        items = { it.faculties },
        emptyMessage = "No faculty listed in this department."
    ) { facId ->
        FacultyMemberItem(
            facultyId = facId,
            onClick = { onNavigateToFaculty(facId) }
        )
    }
}
