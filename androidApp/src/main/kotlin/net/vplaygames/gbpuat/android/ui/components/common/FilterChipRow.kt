package net.vplaygames.gbpuat.android.ui.components.common

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import net.vplaygames.gbpuat.android.ui.theme.GlowRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> FilterChipRow(
    items: List<T>,
    selectedItem: T?,
    onItemSelected: (T?) -> Unit,
    labelMapper: (T) -> String,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val pillShape = RoundedCornerShape(50)

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // "All" Chip Option
        item {
            val isSelected = selectedItem == null
            FilterChip(
                selected = isSelected,
                onClick = { onItemSelected(null) },
                label = { Text("All") },
                shape = pillShape,
                border = if (isSelected) null else FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = false,
                    borderColor = if (isDark) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.1f),
                    borderWidth = 1.dp
                ),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Color.Transparent,
                    labelColor = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6B7280),
                    selectedContainerColor = GlowRed,
                    selectedLabelColor = Color.White
                )
            )
        }

        items(items) { item ->
            val isSelected = selectedItem == item
            FilterChip(
                selected = isSelected,
                onClick = { onItemSelected(item) },
                label = { Text(labelMapper(item)) },
                shape = pillShape,
                border = if (isSelected) null else FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = false,
                    borderColor = if (isDark) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.1f),
                    borderWidth = 1.dp
                ),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Color.Transparent,
                    labelColor = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6B7280),
                    selectedContainerColor = GlowRed,
                    selectedLabelColor = Color.White
                )
            )
        }
    }
}

