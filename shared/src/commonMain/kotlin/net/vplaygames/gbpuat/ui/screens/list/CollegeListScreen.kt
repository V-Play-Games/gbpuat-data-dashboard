package net.vplaygames.gbpuat.ui.screens.list

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.college.CollegeRowCard
import net.vplaygames.gbpuat.ui.components.common.ListScreenScaffold

@Composable
fun CollegeListScreen(
    onCollegeClick: (String) -> Unit
) {
    val cachedColleges = remember { Repository.getCachedColleges() }
    var colleges by remember(cachedColleges) { mutableStateOf(cachedColleges ?: emptyList()) }
    var isLoading by remember(cachedColleges) { mutableStateOf(cachedColleges == null) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (cachedColleges == null) {
            isLoading = true
        }
        try {
            colleges = Repository.getColleges()
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
            error = e.message ?: "Unknown server error"
        }
    }

    ListScreenScaffold(
        title = "Academic Colleges",
        isLoading = isLoading,
        error = error,
        items = colleges,
        onRetry = {
            isLoading = true
            error = null
            // Re-trigger LaunchedEffect
            colleges = emptyList()
        },
        shimmerCount = 5,
        listSpacing = 12,
        hasBottomNavBar = true
    ) { college ->
        CollegeRowCard(college = college, onClick = { onCollegeClick(college.id) })
    }
}
