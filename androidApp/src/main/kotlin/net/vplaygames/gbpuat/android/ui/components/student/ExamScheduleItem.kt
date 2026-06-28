package net.vplaygames.gbpuat.android.ui.components.student

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import net.vplaygames.gbpuat.android.ui.components.common.GlassCard
import net.vplaygames.gbpuat.android.ui.theme.GlowRed
import net.vplaygames.gbpuat.api.ExamAllocationDetail

@Composable
fun ExamScheduleItem(
    allocation: ExamAllocationDetail,
    onNavigateToExam: (String) -> Unit,
    onNavigateToRoom: (String) -> Unit,
    onNavigateToFaculty: (String) -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val isComp = allocation.isCompartment

    val textPrimary = if (isDark) Color.White else Color.Black
    val textMuted = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6B7280)
    val dividerColor = if (isDark) Color(0xFF2A2A2A) else Color(0xFFE5E7EB)

    val modifier = if (isComp) {
        Modifier.border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(20.dp))
    } else {
        Modifier
    }

    GlassCard(
        modifier = modifier,
        onClick = { onNavigateToExam(allocation.examId) }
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
                    text = allocation.courseId,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = GlowRed
                )
                if (isComp) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF59E0B).copy(alpha = 0.15f))
                            .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "COMPARTMENT",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFF59E0B),
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Text(
                        text = "Regular",
                        style = MaterialTheme.typography.bodySmall,
                        color = textMuted
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = allocation.courseName,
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
                        "Date & Time",
                        style = MaterialTheme.typography.labelLarge,
                        color = textMuted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        allocation.date,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    Text(
                        allocation.slot.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = textMuted
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Room & Building",
                        style = MaterialTheme.typography.labelLarge,
                        color = textMuted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = allocation.roomName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = GlowRed,
                        modifier = Modifier.clickable { onNavigateToRoom(allocation.roomId) }
                    )
                    Text(
                        allocation.building,
                        style = MaterialTheme.typography.bodySmall,
                        color = textMuted
                    )
                }
            }

            val invName = allocation.invigilatorName
            if (invName != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Invigilator: ",
                        style = MaterialTheme.typography.bodySmall,
                        color = textMuted
                    )
                    Text(
                        text = invName,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = GlowRed,
                        modifier = Modifier.clickable {
                            onNavigateToFaculty(
                                allocation.invigilatorId ?: ""
                            )
                        }
                    )
                }
            }
        }
    }
}

