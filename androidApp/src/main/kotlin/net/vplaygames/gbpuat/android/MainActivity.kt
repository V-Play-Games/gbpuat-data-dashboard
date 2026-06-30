package net.vplaygames.gbpuat.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.rememberNavBackStack
import com.kashif_e.backdrop.backdrops.layerBackdrop
import com.kashif_e.backdrop.backdrops.rememberLayerBackdrop
import net.vplaygames.gbpuat.android.navigation.AppNavigation
import net.vplaygames.gbpuat.android.navigation.NavigationTab
import net.vplaygames.gbpuat.android.navigation.ScreenKey
import net.vplaygames.gbpuat.android.ui.components.common.FloatingIslandNavBar
import net.vplaygames.gbpuat.android.ui.theme.FluidGradientBackground
import net.vplaygames.gbpuat.android.ui.theme.GBPUATTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.isNavigationBarContrastEnforced = false
        setContent {
            GBPUATTheme {
                val backdrop = rememberLayerBackdrop()
                val backstack = rememberNavBackStack(ScreenKey.Search)

                val tabs = NavigationTab.entries
                val topLevelKeys = tabs.map { it.key }

                // Derive currentTab from backstack history
                val currentTab = remember(backstack.toList()) {
                    backstack.lastOrNull { it in topLevelKeys }
                        ?.let { key -> tabs.find { it.key == key } }
                        ?: NavigationTab.SEARCH
                }

                val currentKey = backstack.lastOrNull()

                // Display bottom navigation only on top-level list screens
                val showBottomBar = currentKey in topLevelKeys

                // Animate bottom bar offset to slide down when not on a top-level list screen.
                // This keeps FloatingIslandNavBar in the composition tree, preserving its scroll state!
                val bottomBarOffset by animateDpAsState(
                    targetValue = if (showBottomBar) 0.dp else 120.dp,
                    animationSpec = tween(400),
                    label = "bottom_bar_offset"
                )

                FluidGradientBackground {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .layerBackdrop(backdrop)
                        ) {
                            AppNavigation(
                                backStack = backstack,
                                onBack = {
                                    if (backstack.size > 1) {
                                        backstack.removeAt(backstack.size - 1)
                                    } else {
                                        finish()
                                    }
                                }
                            )
                        }

                        FloatingIslandNavBar(
                            backdrop = backdrop,
                            tabs = tabs,
                            currentTab = currentTab,
                            onTabSelected = { tab ->
                                if (currentTab != tab) {
                                    backstack.add(tab.key)
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .offset { IntOffset(x = 0, y = bottomBarOffset.roundToPx()) }
                        )
                    }
                }
            }
        }
    }
}


