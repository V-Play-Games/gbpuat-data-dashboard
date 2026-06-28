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
import net.vplaygames.gbpuat.android.ui.components.department.DepartmentHeaderCard
import net.vplaygames.gbpuat.android.ui.components.department.FacultyMemberItem
import net.vplaygames.gbpuat.model.Department

@Composable
fun DepartmentDetailScreen(
    departmentId: String,
    onNavigateToFaculty: (String) -> Unit,
    onBack: () -> Unit
) {
    var department by remember { mutableStateOf<Department?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(departmentId) {
        try {
            department = Repository.getDepartmentDetail(departmentId)
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            error = e.localizedMessage ?: "Unknown server error"
        }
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
