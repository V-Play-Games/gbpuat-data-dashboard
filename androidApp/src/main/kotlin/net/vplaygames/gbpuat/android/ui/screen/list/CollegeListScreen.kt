package net.vplaygames.gbpuat.android.ui.screen.list

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import net.vplaygames.gbpuat.android.data.Repository
import net.vplaygames.gbpuat.android.ui.components.college.CollegeRowCard
import net.vplaygames.gbpuat.android.ui.components.common.ListScreenScaffold
import net.vplaygames.gbpuat.model.College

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
            error = e.localizedMessage ?: "Unknown server error"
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
