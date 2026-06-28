package net.vplaygames.gbpuat.android.ui.components.room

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
import net.vplaygames.gbpuat.api.RoomSlot

@Composable
fun RoomScheduleItem(
    slot: RoomSlot,
    onNavigateToExam: () -> Unit,
    onNavigateToCourse: (String) -> Unit,
    onNavigateToFaculty: (String) -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val textPrimary = if (isDark) Color.White else Color.Black
    val textMuted = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6B7280)
    val dividerColor = if (isDark) Color(0xFF2A2A2A) else Color(0xFFE5E7EB)

    GlassCard(
        onClick = { onNavigateToExam() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = slot.courseId,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = GlowRed,
                    modifier = Modifier.clickable { onNavigateToCourse(slot.courseId) }
                )
                Text(
                    text = "${slot.studentCount} Students",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = textMuted
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = slot.courseName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = textPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Date & Slot",
                        style = MaterialTheme.typography.labelLarge,
                        color = textMuted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        slot.date,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    Text(
                        slot.slot.name, 
                        style = MaterialTheme.typography.bodySmall,
                        color = textMuted
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Invigilator",
                        style = MaterialTheme.typography.labelLarge,
                        color = textMuted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    val invName = slot.invigilatorName
                    if (invName != null) {
                        Text(
                            text = invName,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = GlowRed,
                            modifier = Modifier.clickable {
                                onNavigateToFaculty(
                                    slot.invigilatorId ?: ""
                                )
                            }
                        )
                    } else {
                        Text(
                            "Unassigned", 
                            style = MaterialTheme.typography.bodyMedium,
                            color = textPrimary
                        )
                    }
                }
            }
        }
    }
}

