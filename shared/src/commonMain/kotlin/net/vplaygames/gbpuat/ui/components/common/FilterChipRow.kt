package net.vplaygames.gbpuat.ui.components.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import net.vplaygames.gbpuat.ui.theme.GlowRed

@Composable
fun <T> FilterChipRow(
    items: List<T>,
    selectedItem: T?,
    onItemSelected: (T?) -> Unit,
    labelMapper: (T) -> String,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(selectedItem, null, onItemSelected, "All")
        }

        items(items) { item ->
            FilterChip(selectedItem, item, onItemSelected, labelMapper(item))
        }
    }
}

@Composable
private fun <T> FilterChip(
    selectedItem: T?,
    item: T?,
    onItemSelected: (T?) -> Unit,
    label: String
) {
    val isSelected = selectedItem == item
    FilterChip(
        selected = isSelected,
        onClick = { onItemSelected(item) },
        label = { Text(label) },
        shape = RoundedCornerShape(50),
        border = if (isSelected) null else FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = false,
            borderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
            borderWidth = 1.dp
        ),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Color.Transparent,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedContainerColor = GlowRed,
            selectedLabelColor = Color.White
        )
    )
}

