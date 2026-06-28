package net.vplaygames.gbpuat.android.ui.screen

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import net.vplaygames.gbpuat.android.data.Repository
import net.vplaygames.gbpuat.android.ui.components.common.ErrorState
import net.vplaygames.gbpuat.android.ui.components.common.FilterChipRow
import net.vplaygames.gbpuat.android.ui.components.common.FluidSearchField
import net.vplaygames.gbpuat.android.ui.components.common.ShimmerCardList
import net.vplaygames.gbpuat.android.ui.components.course.CourseRow
import net.vplaygames.gbpuat.android.ui.theme.FluidGradientBackground
import net.vplaygames.gbpuat.android.ui.theme.GlowRed
import net.vplaygames.gbpuat.model.Course

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseListScreen(
    onCourseClick: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCollege by remember { mutableStateOf<String?>(null) }

    var courses by remember { mutableStateOf(emptyList<Course>()) }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val isDark = isSystemInDarkTheme()
    val textPrimary = if (isDark) Color.White else Color.Black
    val textMuted = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6B7280)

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
        isLoading = true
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

    FluidGradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("University Courses", fontWeight = FontWeight.Bold) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = textPrimary
                    )
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Frosted Pill Search Input
                FluidSearchField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = "Search by code or title",
                    modifier = Modifier.padding(16.dp)
                )

                // College Filter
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

                when {
                    isLoading && courses.isEmpty() -> {
                        ShimmerCardList(count = 5)
                    }

                    error != null -> {
                        ErrorState(message = error!!) {
                        }
                    }

                    courses.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No courses found.", color = textMuted)
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(courses) { course ->
                                CourseRow(course = course, onClick = { onCourseClick(course.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}

