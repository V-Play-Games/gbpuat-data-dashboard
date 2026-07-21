package net.vplaygames.gbpuat.ui.screens.list

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import net.vplaygames.gbpuat.data.Repository
import net.vplaygames.gbpuat.ui.components.college.CollegeRowCard
import net.vplaygames.gbpuat.ui.components.common.ListScreenScaffold
import net.vplaygames.gbpuat.ui.components.common.rememberSimpleListState

@Composable
fun CollegeListScreen(
    onCollegeClick: (String) -> Unit
) {
    val cachedColleges = remember { Repository.getCachedColleges() }
    val (colleges, isLoading, error, onRetry) = rememberSimpleListState(
        cached = cachedColleges
    ) {
        Repository.getColleges()
    }

    ListScreenScaffold(
        title = "Academic Colleges",
        isLoading = isLoading,
        error = error,
        items = colleges,
        onRetry = onRetry,
        shimmerCount = 5,
        listSpacing = 12,
        hasBottomNavBar = true
    ) { college ->
        CollegeRowCard(college = college, onClick = { onCollegeClick(college.id) })
    }
}
