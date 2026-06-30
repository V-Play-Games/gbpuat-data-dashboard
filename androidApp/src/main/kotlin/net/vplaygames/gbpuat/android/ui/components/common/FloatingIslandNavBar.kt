package net.vplaygames.gbpuat.android.ui.components.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kashif_e.backdrop.backdrops.LayerBackdrop
import com.kashif_e.backdrop.drawBackdrop
import com.kashif_e.backdrop.effects.blur
import net.vplaygames.gbpuat.android.navigation.NavigationTab
import net.vplaygames.gbpuat.android.ui.theme.Background
import net.vplaygames.gbpuat.android.ui.theme.BackgroundDark
import net.vplaygames.gbpuat.android.ui.theme.GlowRed
import net.vplaygames.gbpuat.android.ui.theme.SurfaceGlass
import net.vplaygames.gbpuat.android.ui.theme.SurfaceGlassLight

@Composable
fun FloatingIslandNavBar(
    backdrop: LayerBackdrop,
    tabs: List<NavigationTab>,
    currentTab: NavigationTab,
    onTabSelected: (NavigationTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val containerBg = if (isDark) SurfaceGlass else SurfaceGlassLight
    val borderStrokeColor =
        if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)
    val fadeColor = if (isDark) BackgroundDark else Background

    val density = LocalDensity.current
    val blurRadiusPx = remember(density) {
        with(density) { 20.dp.toPx() }
    }

    // Outer Box: receives the caller's modifier (e.g. align(BottomCenter))
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter
    ) {
        val navBarPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

        // Telegram-style gradient scrim — fades content behind the island smoothly
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp + navBarPadding)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            fadeColor.copy(alpha = 0.7f),
                            fadeColor
                        )
                    )
                )
        )

        // The floating island pill with backdrop blur
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .navigationBarsPadding()
                .padding(bottom = 12.dp)
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { RoundedCornerShape(32.dp) },
                    effects = {
                        blur(blurRadiusPx)
                    }
                )
                .background(containerBg)
                .border(1.dp, borderStrokeColor, RoundedCornerShape(32.dp))
                .padding(vertical = 10.dp, horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    key(tab.name) {
                        NavBarTabItem(
                            tab = tab,
                            isSelected = currentTab == tab,
                            isDark = isDark,
                            onClick = { onTabSelected(tab) }
                        )
                    }
                }
            }
        } // end pill Box
    } // end outer Box
}

@Composable
private fun NavBarTabItem(
    tab: NavigationTab,
    isSelected: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedIconColor by animateColorAsState(
        targetValue = if (isSelected) GlowRed else (if (isDark) Color(0xFF9CA3AF) else Color(
            0xFF6B7280
        )),
        animationSpec = tween(300),
        label = "icon_color"
    )

    val animatedPillBgColor by animateColorAsState(
        targetValue = if (isSelected) GlowRed.copy(alpha = 0.12f) else Color.Transparent,
        animationSpec = tween(300),
        label = "pill_bg_color"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(animatedPillBgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = tab.icon,
                contentDescription = tab.label,
                tint = animatedIconColor,
                modifier = Modifier.size(24.dp)
            )
            AnimatedVisibility(visible = isSelected) {
                Row {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tab.label,
                        color = GlowRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
