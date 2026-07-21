package net.vplaygames.gbpuat.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.PI

@Composable
fun FluidGradientBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val isDark = isSystemInDarkTheme()

    // Base background colors and soft glows
    val baseBgColor = if (isDark) BackgroundDark else Background
    val glowColor1 = if (isDark) Color(0xFF990000).copy(alpha = 0.35f) else Color(0xFFFEE2E2).copy(alpha = 0.6f)
    val glowColor2 = if (isDark) Color(0xFF450A0A).copy(alpha = 0.3f) else Color(0xFFFFECEC).copy(alpha = 0.5f)
    val glowColor3 = if (isDark) Color(0xFF7F1D1D).copy(alpha = 0.2f) else Color(0xFFFAF2F0).copy(alpha = 0.4f)

    val infiniteTransition = rememberInfiniteTransition(label = "background_glow")

    // Slow floating position animation
    val time by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "time"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(color = baseBgColor)

            val width = size.width
            val height = size.height

            // Glow 1: Top Right floating
            val cx1 = width * 0.7f + (width * 0.15f) * cos(time)
            val cy1 = height * 0.2f + (height * 0.08f) * sin(time)
            val radius1 = width * 1.1f

            // Glow 2: Center Left floating
            val cx2 = width * 0.15f + (width * 0.08f) * sin(time + 1.2f)
            val cy2 = height * 0.55f + (height * 0.1f) * cos(time + 1.2f)
            val radius2 = width * 1.2f

            // Glow 3: Bottom Right floating
            val cx3 = width * 0.85f + (width * 0.12f) * cos(time - 1.5f)
            val cy3 = height * 0.8f + (height * 0.05f) * sin(time - 1.5f)
            val radius3 = width * 1.0f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowColor1, Color.Transparent),
                    center = Offset(cx1, cy1),
                    radius = radius1
                ),
                center = Offset(cx1, cy1),
                radius = radius1
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowColor2, Color.Transparent),
                    center = Offset(cx2, cy2),
                    radius = radius2
                ),
                center = Offset(cx2, cy2),
                radius = radius2
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowColor3, Color.Transparent),
                    center = Offset(cx3, cy3),
                    radius = radius3
                ),
                center = Offset(cx3, cy3),
                radius = radius3
            )
        }
        content()
    }
}
