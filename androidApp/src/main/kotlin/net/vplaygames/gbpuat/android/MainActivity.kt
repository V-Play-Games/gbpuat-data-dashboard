package net.vplaygames.gbpuat.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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

                // Define separate backstacks for the tabs to enable multi-stack navigation
                val searchBackStack = rememberNavBackStack(ScreenKey.Search)
                val studentsBackStack = rememberNavBackStack(ScreenKey.Students)
                val examsBackStack = rememberNavBackStack(ScreenKey.Exams)
                val facultyBackStack = rememberNavBackStack(ScreenKey.Faculty)
                val collegesBackStack = rememberNavBackStack(ScreenKey.Colleges)

                val currentBackStack = when (currentTab) {
                    NavigationTab.SEARCH -> searchBackStack
                    NavigationTab.STUDENTS -> studentsBackStack
                    NavigationTab.EXAMS -> examsBackStack
                    NavigationTab.FACULTY -> facultyBackStack
                    NavigationTab.COLLEGES -> collegesBackStack
                }

                val currentKey = currentBackStack.lastOrNull()

                // Display bottom navigation only on top-level list screens
                val topLevelKeys = listOf(
                    ScreenKey.Search,
                    ScreenKey.Students,
                    ScreenKey.Exams,
                    ScreenKey.Faculty,
                    ScreenKey.Colleges
                )
                val showBottomBar = currentKey in topLevelKeys
                val tabs = NavigationTab.entries

                FluidGradientBackground {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = Color.Transparent,
                        bottomBar = {
                            if (showBottomBar) {
                                FloatingIslandNavBar(
                                    tabs = tabs,
                                    currentTab = currentTab,
                                    onTabSelected = { tab ->
                                        if (currentTab != tab) {
                                            currentTab = tab
                                        } else {
                                            // If tab is clicked again, pop back to the top-level route of this tab
                                            while (currentBackStack.size > 1) {
                                                currentBackStack.removeAt(currentBackStack.size - 1)
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    ) { innerPadding ->
                        Surface(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                            color = Color.Transparent
                        ) {
                            AppNavigation(
                                backStack = currentBackStack,
                                onBack = {
                                    if (currentBackStack.size > 1) {
                                        currentBackStack.removeAt(currentBackStack.size - 1)
                                    } else if (currentTab != NavigationTab.SEARCH) {
                                        currentTab = NavigationTab.SEARCH
                                    } else {
                                        finish()
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

