package net.vplaygames.gbpuat.ui.screens.list

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.common.ListScreenScaffold
import net.vplaygames.gbpuat.ui.components.common.rememberSimpleListState
import net.vplaygames.gbpuat.ui.components.department.DepartmentRow

@Composable
fun DepartmentListScreen(
    onDepartmentClick: (String) -> Unit
) {
    val cachedDepts = remember { Repository.getCachedDepartments() }
    val (departments, isLoading, error, onRetry) = rememberSimpleListState(
        cached = cachedDepts
    ) {
        Repository.getDepartments()
    }

    ListScreenScaffold(
        title = "Academic Departments",
        isLoading = isLoading,
        error = error,
        items = departments,
        onRetry = onRetry,
        shimmerCount = 6,
        listSpacing = 8
    ) { dept ->
        DepartmentRow(department = dept, onClick = { onDepartmentClick(dept.id) })
    }
}
