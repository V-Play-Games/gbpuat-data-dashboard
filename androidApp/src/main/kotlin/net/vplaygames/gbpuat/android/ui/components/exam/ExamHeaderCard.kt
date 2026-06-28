package net.vplaygames.gbpuat.android.ui.components.exam

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import net.vplaygames.gbpuat.android.ui.components.common.GlassCard
import net.vplaygames.gbpuat.android.ui.theme.GlowRed
import net.vplaygames.gbpuat.model.Exam

@Composable
fun ExamHeaderCard(
    exam: Exam,
    onNavigateToCourse: (String) -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val textPrimary = if (isDark) Color.White else Color.Black
    val textMuted = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6B7280)
    val dividerColor = if (isDark) Color(0xFF2A2A2A) else Color(0xFFE5E7EB)

    GlassCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = exam.courseId,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = GlowRed,
                    modifier = Modifier.clickable { onNavigateToCourse(exam.courseId) }
                )
                Text(
                    text = exam.semester,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626),
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Exam Date",
                style = MaterialTheme.typography.labelMedium,
                color = textMuted
            )
            Text(
                text = exam.date,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = textPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Slot Time",
                style = MaterialTheme.typography.labelMedium,
                color = textMuted
            )
            Text(
                text = exam.slot.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = textPrimary
            )
            Text(
                text = "(${exam.slot.start} to ${exam.slot.end})",
                style = MaterialTheme.typography.bodySmall,
                color = textMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Academic Year",
                style = MaterialTheme.typography.labelMedium,
                color = textMuted
            )
            Text(
                text = exam.year,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = textPrimary
            )
        }
    }
}

