package net.vplaygames.gbpuat.ui.screens.detail

import androidx.compose.runtime.Composable
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.college.CollegeHeaderCard
import net.vplaygames.gbpuat.ui.components.college.DepartmentItem
import net.vplaygames.gbpuat.ui.components.common.DetailScreenScaffold

@Composable
fun CollegeDetailScreen(
    collegeId: String,
    onNavigateToDepartment: (String) -> Unit,
    onBack: () -> Unit
) {
    DetailScreenScaffold(
        title = "College Details",
        key = collegeId,
        dataFetcher = { Repository.getCollegeDetail(it) },
        onBack = onBack,
        header = { CollegeHeaderCard(it) },
        sectionTitle = "Departments",
        items = { it.departments }
    ) { deptId ->
        DepartmentItem(
            deptId = deptId,
            onClick = { onNavigateToDepartment(deptId) }
        )
    }
}
