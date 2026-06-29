package net.vplaygames.gbpuat.android.ui.screen.list

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import net.vplaygames.gbpuat.android.ui.components.common.FilterChipRow
import net.vplaygames.gbpuat.android.ui.components.common.FluidSearchField
import net.vplaygames.gbpuat.android.ui.components.common.ListScreenScaffold
import net.vplaygames.gbpuat.android.ui.components.course.CourseRow
import net.vplaygames.gbpuat.android.ui.theme.GlowRed
import net.vplaygames.gbpuat.model.Course

@Composable
fun CourseListScreen(
    onCourseClick: (String) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCollege by rememberSaveable { mutableStateOf<String?>(null) }

    val cachedCourses = remember(query, selectedCollege) {
        Repository.getCachedCourses(
            collegeId = selectedCollege,
            query = query.ifBlank { null }
        )
    }

    var courses by remember(cachedCourses) {
        mutableStateOf(cachedCourses ?: emptyList())
    }
    var isLoading by remember(cachedCourses) {
        mutableStateOf(cachedCourses == null)
    }
    var error by remember { mutableStateOf<String?>(null) }

    val collegeOptions = listOf(
        "college_of_technology" to "Technology",
        "college_of_agriculture" to "Agriculture",
        "college_of_basic_sciences_humanities" to "Basic Sciences",
        "college_of_community_science" to "Community Sci",
        "college_of_fishries" to "Fisheries",
        "college_of_veterinary_animal_science" to "Veterinary",
        "college_of_agribusiness_management" to "Agribusiness"
    )

    LaunchedEffect(query, selectedCollege) {
        if (cachedCourses == null) {
            isLoading = true
        }
        error = null
        try {
            courses = Repository.getCourses(
                collegeId = selectedCollege,
                query = query.ifBlank { null }
            )
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            error = e.localizedMessage ?: "Unknown server error"
        }
    }

    ListScreenScaffold(
        title = "University Courses",
        isLoading = isLoading,
        error = error,
        items = courses,
        emptyMessage = "No courses found.",
        shimmerCount = 5,
        listSpacing = 8,
        onRetry = {
            isLoading = true
            error = null
            courses = emptyList()
        },
        searchContent = {
            FluidSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = "Search by code or title",
                modifier = Modifier.padding(16.dp)
            )
        },
        filterContent = {
            Column {
                Text(
                    text = "Filter by College",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    color = GlowRed
                )
                FilterChipRow(
                    items = collegeOptions.map { it.first },
                    selectedItem = selectedCollege,
                    onItemSelected = { selectedCollege = it },
                    labelMapper = { id -> collegeOptions.find { it.first == id }?.second ?: id },
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }
    ) { course ->
        CourseRow(course = course, onClick = { onCourseClick(course.id) })
    }
}
