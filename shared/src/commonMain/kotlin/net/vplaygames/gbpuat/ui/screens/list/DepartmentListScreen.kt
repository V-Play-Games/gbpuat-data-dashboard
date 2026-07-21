package net.vplaygames.gbpuat.ui.screens.list

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.common.ListScreenScaffold
import net.vplaygames.gbpuat.ui.components.department.DepartmentRow

@Composable
fun DepartmentListScreen(
    onDepartmentClick: (String) -> Unit
) {
    val cachedDepts = remember { Repository.getCachedDepartments() }
    var departments by remember(cachedDepts) { mutableStateOf(cachedDepts ?: emptyList()) }
    var isLoading by remember(cachedDepts) { mutableStateOf(cachedDepts == null) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (cachedDepts == null) {
            isLoading = true
        }
        try {
            departments = Repository.getDepartments()
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            error = e.message ?: "Unknown server error"
        }
    }

    ListScreenScaffold(
        title = "Academic Departments",
        isLoading = isLoading,
        error = error,
        items = departments,
        onRetry = {
            isLoading = true
            error = null
            departments = emptyList()
        },
        shimmerCount = 6,
        listSpacing = 8
    ) { dept ->
        DepartmentRow(department = dept, onClick = { onDepartmentClick(dept.id) })
    }
}
