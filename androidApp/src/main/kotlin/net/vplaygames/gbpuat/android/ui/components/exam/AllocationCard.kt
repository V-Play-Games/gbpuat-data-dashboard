package net.vplaygames.gbpuat.android.ui.components.exam

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import net.vplaygames.gbpuat.android.ui.components.common.GlassCard
import net.vplaygames.gbpuat.android.ui.components.common.capitalizeCompat
import net.vplaygames.gbpuat.android.ui.theme.GlowRed
import net.vplaygames.gbpuat.model.Allocation

@Composable
fun AllocationCard(
    allocation: Allocation,
    onNavigateToRoom: (String) -> Unit,
    onNavigateToFaculty: (String) -> Unit,
    onNavigateToStudent: (String) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    val totalStudents = allocation.studentIds.size + allocation.compartmentStudentIds.size
    val isDark = isSystemInDarkTheme()
    val textPrimary = if (isDark) Color.White else Color.Black
    val textMuted = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6B7280)
    val dividerColor = if (isDark) Color(0xFF2A2A2A) else Color(0xFFE5E7EB)

    GlassCard {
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
                Column {
                    Text(
                        text = "Room",
                        style = MaterialTheme.typography.labelMedium,
                        color = textMuted
                    )
                    Text(
                        text = allocation.roomId,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GlowRed,
                        modifier = Modifier.clickable { onNavigateToRoom(allocation.roomId) }
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Seated Students",
                        style = MaterialTheme.typography.labelMedium,
                        color = textMuted
                    )
                    Text(
                        text = totalStudents.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            // Invigilator info
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Invigilator: ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = textMuted
                )
                Text(
                    text = allocation.invigilator.replace("faculty_dr_", "Dr. ").replace("_", " ")
                        .capitalizeCompat(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = GlowRed,
                    modifier = Modifier.clickable { onNavigateToFaculty(allocation.invigilator) }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Expand button for student IDs
            OutlinedButton(
                onClick = { isExpanded = !isExpanded },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = GlowRed
                ),
                border = BorderStroke(
                    1.dp,
                    if (isDark) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.1f)
                )
            ) {
                Text(if (isExpanded) "Hide Student Seating List" else "View Student Seating List")
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = "Expand Seating"
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                ) {
                    // Regular Students list
                    if (allocation.studentIds.isNotEmpty()) {
                        Text(
                            text = "Regular Candidates (${allocation.studentIds.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFEF4444),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        StudentIdGrid(
                            studentIds = allocation.studentIds,
                            onNavigateToStudent = onNavigateToStudent
                        )
                    }

                    // Compartment Students list
                    if (allocation.compartmentStudentIds.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Compartment Candidates (${allocation.compartmentStudentIds.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF59E0B), // Amber color
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        StudentIdGrid(
                            studentIds = allocation.compartmentStudentIds,
                            onNavigateToStudent = onNavigateToStudent
                        )
                    }
                }
            }
        }
    }
}

