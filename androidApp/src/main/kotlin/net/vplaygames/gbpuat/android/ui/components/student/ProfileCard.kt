package net.vplaygames.gbpuat.android.ui.components.student

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import net.vplaygames.gbpuat.android.ui.theme.GlowRed
import net.vplaygames.gbpuat.model.ConsolidatedStudent

@Composable
fun ProfileCard(student: ConsolidatedStudent) {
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
        // Larger initial avatar with glowing border ring
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(avatarBg)
                .border(3.dp, ringBrush, CircleShape),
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
            color = if (isDark) Color.White else Color.Black,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "ID: ${student.id}  |  Batch ${student.batch}",
            style = MaterialTheme.typography.bodyMedium,
            color = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6B7280)
        )
        Spacer(modifier = Modifier.height(32.dp))

        // Details list layout sits openly on the background
        ProfileDetailRow(label = "Course", value = student.course)
        ProfileDetailRow(label = "Semester", value = student.lastSem)
        ProfileDetailRow(label = "College Code", value = student.college ?: "N/A")
        ProfileDetailRow(label = "Advisor", value = student.advisor ?: "N/A")
        ProfileDetailRow(label = "CCF ID", value = student.ccfId ?: "N/A")
        ProfileDetailRow(label = "Email", value = student.email ?: "N/A")
        ProfileDetailRow(label = "Phone", value = student.phoneNo?.toString() ?: "N/A")
    }
}

