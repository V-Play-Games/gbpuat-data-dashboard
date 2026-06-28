package net.vplaygames.gbpuat.android.ui.screen.detail

import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import net.vplaygames.gbpuat.android.data.Repository
import net.vplaygames.gbpuat.android.ui.components.college.CollegeHeaderCard
import net.vplaygames.gbpuat.android.ui.components.college.DepartmentItem
import net.vplaygames.gbpuat.android.ui.components.common.DetailScreenScaffold
import net.vplaygames.gbpuat.android.ui.components.common.DetailSectionHeader
import net.vplaygames.gbpuat.android.ui.components.common.EmptySectionCard
import net.vplaygames.gbpuat.api.CollegeDetail

@Composable
fun CollegeDetailScreen(
    collegeId: String,
    onNavigateToDepartment: (String) -> Unit,
    onBack: () -> Unit
) {
    var detail by remember { mutableStateOf<CollegeDetail?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(collegeId) {
        try {
            detail = Repository.getCollegeDetail(collegeId)
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            error = e.localizedMessage ?: "Unknown server error"
        }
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
