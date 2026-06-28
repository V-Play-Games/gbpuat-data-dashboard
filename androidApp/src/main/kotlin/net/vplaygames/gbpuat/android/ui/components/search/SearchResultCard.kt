package net.vplaygames.gbpuat.android.ui.components.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CorporateFare
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Room
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import net.vplaygames.gbpuat.android.ui.components.common.capitalizeCompat
import net.vplaygames.gbpuat.android.ui.theme.GlowRed
import net.vplaygames.gbpuat.search.SearchResult
import net.vplaygames.gbpuat.search.SearchResultType

@Composable
fun SearchResultCard(
    result: SearchResult,
    onClick: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val icon = when (result.type) {
        SearchResultType.STUDENT -> Icons.Default.People
        SearchResultType.EXAM -> Icons.Default.Event
        SearchResultType.FACULTY -> Icons.Default.Person
        SearchResultType.ROOM -> Icons.Default.Room
        SearchResultType.COURSE -> Icons.Default.Book
        SearchResultType.DEPARTMENT -> Icons.Default.CorporateFare
        SearchResultType.COLLEGE -> Icons.Default.Domain
    }

    val typeLabel = result.type.name
    val avatarBgColor = if (isDark) GlowRed.copy(alpha = 0.15f) else GlowRed.copy(alpha = 0.08f)
    val iconTintColor = GlowRed
    val textColor = if (isDark) Color.White else Color.Black

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(avatarBgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = typeLabel,
                tint = iconTintColor,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = result.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            if (!result.subtitle.isNullOrBlank()) {
                Text(
                    text = result.subtitle!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6B7280)
                )
            }
        }
        Text(
            text = typeLabel.lowercase().capitalizeCompat(),
            style = MaterialTheme.typography.labelMedium,
            color = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626),
            fontWeight = FontWeight.SemiBold
        )
    }
}

