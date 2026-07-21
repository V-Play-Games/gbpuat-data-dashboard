package net.vplaygames.gbpuat.ui.screens.detail

import androidx.compose.runtime.Composable
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.college.CollegeHeaderCard
import net.vplaygames.gbpuat.ui.components.college.DepartmentItem
import net.vplaygames.gbpuat.ui.components.common.StandardDetailScreenScaffold
import net.vplaygames.gbpuat.ui.components.common.rememberDetailState

@Composable
fun CollegeDetailScreen(
    collegeId: String,
    onNavigateToDepartment: (String) -> Unit,
    onBack: () -> Unit
) {
    val (
        detail,
        isLoading,
        error
    ) = rememberDetailState(collegeId) {
        Repository.getCollegeDetail(collegeId)
    }

    StandardDetailScreenScaffold(
        title = "College Details",
        isLoading = isLoading,
        error = error,
        data = detail,
        onBack = onBack,
        header = { CollegeHeaderCard(it) },
        sectionTitle = "Departments",
        items = { it.departments },
        emptyMessage = "No departments associated."
    ) { deptId ->
        DepartmentItem(
            deptId = deptId,
            onClick = { onNavigateToDepartment(deptId) }
        )
    }
}
