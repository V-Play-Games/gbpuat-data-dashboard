package net.vplaygames.gbpuat.android.ui.components.course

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import net.vplaygames.gbpuat.android.ui.components.common.capitalizeCompat
import net.vplaygames.gbpuat.android.ui.theme.GlowRed
import net.vplaygames.gbpuat.model.Course

@Composable
fun CourseHeaderCard(
    course: Course,
    onNavigateToFaculty: (String) -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val textPrimary = if (isDark) Color.White else Color.Black
    val textMuted = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6B7280)
    val dividerColor = if (isDark) Color(0xFF2A2A2A) else Color(0xFFE5E7EB)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = course.id,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = GlowRed
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = course.name,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = textPrimary
        )
        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = dividerColor, thickness = 1.dp)
        Spacer(modifier = Modifier.height(16.dp))

        ProfileDetailRow(
            label = "College",
            value = course.collegeId.replace("college_of_", "").replace("_", " ").uppercase()
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Instructor",
                style = MaterialTheme.typography.bodyMedium,
                color = textMuted
            )
            Text(
                text = course.facultyId.replace("faculty_dr_", "Dr. ").replace("_", " ")
                    .capitalizeCompat(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = GlowRed,
                modifier = Modifier.clickable { onNavigateToFaculty(course.facultyId) }
            )
        }
        ProfileDetailRow(
            label = "Total Students",
            value = course.studentCount.toString()
        )
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = dividerColor, thickness = 1.dp)
    }
}

