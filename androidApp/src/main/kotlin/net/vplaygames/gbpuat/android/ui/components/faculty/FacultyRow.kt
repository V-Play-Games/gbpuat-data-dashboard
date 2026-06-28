package net.vplaygames.gbpuat.android.ui.components.faculty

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
import androidx.compose.material.icons.filled.ChevronRight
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
import net.vplaygames.gbpuat.model.Faculty

@Composable
fun FacultyRow(
    faculty: Faculty,
    onClick: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val avatarBg = if (isDark) GlowRed.copy(alpha = 0.15f) else GlowRed.copy(alpha = 0.08f)
    val textColor = if (isDark) Color.White else Color.Black
    val subtitleColor = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6B7280)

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
                .background(avatarBg),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = faculty.name.replace("Dr. ", "").firstOrNull()?.toString()?.uppercase()
                    ?: "",
                style = MaterialTheme.typography.titleLarge,
                color = GlowRed,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = faculty.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            val deptLabel = faculty.departmentId?.replace("department_", "")?.replace("_", " ")
                ?.capitalizeCompat() ?: "N/A"
            Text(
                text = deptLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = subtitleColor
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = "Details",
            tint = subtitleColor
        )
    }
}

