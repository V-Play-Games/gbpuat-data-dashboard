package net.vplaygames.gbpuat.ui.components.student

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import net.vplaygames.gbpuat.model.ConsolidatedStudent
import net.vplaygames.gbpuat.ui.theme.GlowRed

@Composable
fun ProfileCard(student: ConsolidatedStudent) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Larger initial avatar with glowing border ring
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .border(
                    width = 3.dp,
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            GlowRed,
                            GlowRed.copy(alpha = 0.3f),
                            GlowRed
                        )
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = student.name.firstOrNull()?.toString()?.uppercase() ?: "",
                style = MaterialTheme.typography.headlineLarge,
                color = GlowRed,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = student.name,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "ID: ${student.id}  |  Batch ${student.batch}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(32.dp))

        // Details list layout sits openly on the background
        StudentDetailRow(label = "Course", value = student.course)
        StudentDetailRow(label = "Semester", value = student.lastSem)
        StudentDetailRow(label = "College Code", value = student.college ?: "N/A")
        StudentDetailRow(label = "Advisor", value = student.advisor ?: "N/A")
        StudentDetailRow(label = "CCF ID", value = student.ccfId ?: "N/A")
        StudentDetailRow(label = "Email", value = student.email ?: "N/A")
        StudentDetailRow(label = "Phone", value = student.phoneNo?.toString() ?: "N/A")
    }
}

