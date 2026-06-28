package net.vplaygames.gbpuat.android.ui.components.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import net.vplaygames.gbpuat.android.ui.theme.GlowRed

enum class AvatarRowLayout {
    AVATAR,       // Left circle avatar (initial), title, subtitle
    TEXT_ONLY     // No avatar, title, optional subtitle, optional description (e.g., CourseRow style)
}

@Composable
fun AvatarRowCard(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    layout: AvatarRowLayout = AvatarRowLayout.AVATAR,
    initial: String = "",
    subtitle: String? = null,
    description: String? = null,
    titleColor: Color? = null,
    accentHeader: String? = null, // e.g. "Id" on top for CourseRow
    isGlassCard: Boolean = false
) {
    val isDark = isSystemInDarkTheme()
    val textPrimary = titleColor ?: (if (isDark) Color.White else Color.Black)
    val textMuted = if (isDark) Color(0xFF9CA3AF) else Color(0xFF6B7280)
    val avatarBg = if (isDark) GlowRed.copy(alpha = 0.15f) else GlowRed.copy(alpha = 0.08f)

    val rowContent = @Composable {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (layout == AvatarRowLayout.AVATAR) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(avatarBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initial.uppercase(),
                        style = MaterialTheme.typography.titleLarge,
                        color = GlowRed,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                if (accentHeader != null) {
                    Text(
                        text = accentHeader,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GlowRed
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )

                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = textMuted
                    )
                }

                if (description != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = textMuted
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Details",
                tint = textMuted
            )
        }
    }

    if (isGlassCard) {
        GlassCard(
            onClick = onClick,
            modifier = modifier
        ) {
            rowContent()
        }
    } else {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onClick() }
        ) {
            rowContent()
        }
    }
}
