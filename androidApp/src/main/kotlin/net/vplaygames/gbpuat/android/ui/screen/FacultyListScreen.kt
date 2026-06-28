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
import net.vplaygames.gbpuat.android.ui.components.common.FluidSearchField
import net.vplaygames.gbpuat.android.ui.components.common.ShimmerCardList
import net.vplaygames.gbpuat.android.ui.components.faculty.FacultyRow
import net.vplaygames.gbpuat.android.ui.theme.FluidGradientBackground
import net.vplaygames.gbpuat.model.Faculty

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FacultyListScreen(
    onFacultyClick: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }

    var facultyList by remember { mutableStateOf(emptyList<Faculty>()) }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val isDark = isSystemInDarkTheme()

    LaunchedEffect(query) {
        isLoading = true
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

    FluidGradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Faculty Directory", fontWeight = FontWeight.Bold) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = if (isDark) Color.White else Color.Black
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
                    placeholder = "Search by faculty name",
                    modifier = Modifier.padding(16.dp)
                )

                when {
                    isLoading && facultyList.isEmpty() -> {
                        ShimmerCardList(count = 5)
                    }

                    error != null -> {
                        ErrorState(message = error!!) {
                        }
                    }

                    facultyList.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "No faculty found", 
                                color = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6B7280)
                            )
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(facultyList) { faculty ->
                                FacultyRow(faculty = faculty, onClick = { onFacultyClick(faculty.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}

