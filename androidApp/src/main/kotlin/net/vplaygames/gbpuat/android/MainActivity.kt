package net.vplaygames.gbpuat.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
                var currentTab by rememberSaveable { mutableStateOf(NavigationTab.SEARCH) }

                val backstack = rememberNavBackStack(ScreenKey.Search)

                val currentKey = backstack.lastOrNull()

                // Display bottom navigation only on top-level list screens
                val tabs = NavigationTab.entries
                val topLevelKeys = tabs.map { it.key }
                val showBottomBar = currentKey in topLevelKeys

                FluidGradientBackground {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AppNavigation(
                            backStack = backstack,
                            onBack = {
                                if (backstack.size > 1) {
                                    backstack.removeAt(backstack.size - 1)
                                } else if (currentTab != NavigationTab.SEARCH) {
                                    currentTab = NavigationTab.SEARCH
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
                                        currentTab = tab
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

