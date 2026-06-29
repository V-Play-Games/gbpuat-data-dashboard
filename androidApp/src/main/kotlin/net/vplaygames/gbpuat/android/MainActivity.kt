package net.vplaygames.gbpuat.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.rememberNavBackStack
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
        setContent {
            GBPUATTheme {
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

                FluidGradientBackground {
                    Box(modifier = Modifier.fillMaxSize()) {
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

                        if (showBottomBar) {
                            FloatingIslandNavBar(
                                tabs = tabs,
                                currentTab = currentTab,
                                onTabSelected = { tab ->
                                    if (currentTab != tab) {
                                        backstack.add(tab.key)
                                    }
                                },
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )
                        }
                    }
                }
            }
        }
    }
}

