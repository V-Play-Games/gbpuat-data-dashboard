package net.vplaygames.gbpuat.ui.screens.detail

import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.college.CollegeHeaderCard
import net.vplaygames.gbpuat.ui.components.college.DepartmentItem
import net.vplaygames.gbpuat.ui.components.common.DetailScreenScaffold
import net.vplaygames.gbpuat.ui.components.common.DetailSectionHeader
import net.vplaygames.gbpuat.ui.components.common.EmptySectionCard
import net.vplaygames.gbpuat.ui.components.common.rememberDetailState

@Composable
fun CollegeDetailScreen(
    collegeId: String,
    onNavigateToDepartment: (String) -> Unit,
    onBack: () -> Unit
) {
    val (detail, isLoading, error) = rememberDetailState(collegeId) {
        Repository.getCollegeDetail(collegeId)
    }

    DetailScreenScaffold(
        title = "College Details",
        isLoading = isLoading,
        error = error,
        data = detail,
        onBack = onBack
    ) { d ->
        item {
            CollegeHeaderCard(detail = d)
        }

        item {
            DetailSectionHeader(title = "Departments")
        }

        if (d.departments.isEmpty()) {
            item {
                EmptySectionCard(message = "No departments associated.")
            }
        } else {
            items(d.departments) { deptId ->
                DepartmentItem(
                    deptId = deptId,
                    onClick = { onNavigateToDepartment(deptId) }
                )
            }
        }
    }
}
