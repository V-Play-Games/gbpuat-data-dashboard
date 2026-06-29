package net.vplaygames.gbpuat.android.ui.screen.list

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.vplaygames.gbpuat.android.data.Repository
import net.vplaygames.gbpuat.android.ui.components.common.FluidSearchField
import net.vplaygames.gbpuat.android.ui.components.common.ListScreenScaffold
import net.vplaygames.gbpuat.android.ui.components.faculty.FacultyRow
import net.vplaygames.gbpuat.model.Faculty

@Composable
fun FacultyListScreen(
    onFacultyClick: (String) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }

    val cachedFaculty = remember(query) {
        Repository.getCachedFaculty(
            query = query.ifBlank { null },
            limit = 100
        )
    }

    var facultyList by remember(cachedFaculty) {
        mutableStateOf(cachedFaculty ?: emptyList())
    }
    var isLoading by remember(cachedFaculty) {
        mutableStateOf(cachedFaculty == null)
    }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(query) {
        if (cachedFaculty == null) {
            isLoading = true
        }
        error = null
        try {
            facultyList = Repository.getFaculty(
                query = query.ifBlank { null },
                limit = 100
            )
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            error = e.localizedMessage ?: "Unknown server error"
        }
    }

    ListScreenScaffold(
        title = "Faculty Directory",
        isLoading = isLoading,
        error = error,
        items = facultyList,
        emptyMessage = "No faculty found",
        shimmerCount = 5,
        listSpacing = 8,
        hasBottomNavBar = true,
        searchContent = {
            FluidSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "Search by faculty name",
                modifier = Modifier.padding(16.dp)
            )
        }
    ) { faculty ->
        FacultyRow(faculty = faculty, onClick = { onFacultyClick(faculty.id) })
    }
}
