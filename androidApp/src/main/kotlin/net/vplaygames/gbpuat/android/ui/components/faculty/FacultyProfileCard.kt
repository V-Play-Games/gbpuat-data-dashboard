package net.vplaygames.gbpuat.android.ui.components.faculty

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import net.vplaygames.gbpuat.android.ui.components.common.capitalizeCompat
import net.vplaygames.gbpuat.android.ui.theme.GlowRed
import net.vplaygames.gbpuat.model.Faculty

@Composable
fun FacultyProfileCard(
    faculty: Faculty,
    onNavigateToDepartment: (String) -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val avatarBg = if (isDark) Color(0xFF1F1212) else Color(0xFFFEF2F2)
    val ringBrush = Brush.sweepGradient(
        colors = listOf(
            GlowRed,
            GlowRed.copy(alpha = 0.3f),
            GlowRed
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(avatarBg)
                .border(3.dp, ringBrush, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = faculty.name.replace("Dr. ", "").firstOrNull()?.toString()?.uppercase()
                    ?: "",
                style = MaterialTheme.typography.headlineLarge,
                color = GlowRed,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = faculty.name,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = if (isDark) Color.White else Color.Black,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))

        HorizontalDivider(color = if (isDark) Color(0xFF2A2A2A) else Color(0xFFE5E7EB), thickness = 1.dp)
        Spacer(modifier = Modifier.height(16.dp))

        val deptId = faculty.departmentId
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Department",
                style = MaterialTheme.typography.bodyMedium,
                color = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6B7280)
            )
            if (deptId != null) {
                Text(
                    text = deptId.replace("department_", "").replace("_", " ")
                        .capitalizeCompat(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = GlowRed,
                    modifier = Modifier.clickable { onNavigateToDepartment(deptId) }
                )
            } else {
                Text(
                    text = "N/A",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) Color.White else Color.Black
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = if (isDark) Color(0xFF2A2A2A) else Color(0xFFE5E7EB), thickness = 1.dp)
    }
}

