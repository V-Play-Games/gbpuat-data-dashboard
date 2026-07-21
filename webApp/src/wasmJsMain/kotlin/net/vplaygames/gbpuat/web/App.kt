package net.vplaygames.gbpuat.web

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.kashif_e.backdrop.backdrops.layerBackdrop
import com.kashif_e.backdrop.backdrops.rememberLayerBackdrop
import net.vplaygames.gbpuat.search.SearchResultType
import net.vplaygames.gbpuat.ui.screens.GlobalSearchScreen
import net.vplaygames.gbpuat.ui.screens.detail.*
import net.vplaygames.gbpuat.ui.screens.list.*
import net.vplaygames.gbpuat.ui.theme.FluidGradientBackground
import net.vplaygames.gbpuat.ui.theme.GBPUATTheme
import net.vplaygames.gbpuat.web.navigation.FloatingWebNavBar
import net.vplaygames.gbpuat.web.navigation.WebTab
import net.vplaygames.gbpuat.web.router.Route

@Composable
fun App() {
    GBPUATTheme {
        val backdrop = rememberLayerBackdrop()
        val history = remember { mutableStateListOf<Route>(Route.Search) }
        var currentRoute by remember { mutableStateOf<Route>(Route.Search) }

        val tabs = WebTab.entries
        val topLevelRoutes = tabs.map { it.route }

        // Derive current tab
        val currentTab = remember(currentRoute) {
            when (currentRoute) {
                is Route.Search -> WebTab.SEARCH
                is Route.Students -> WebTab.STUDENTS
                is Route.Exams -> WebTab.EXAMS
                is Route.Faculty -> WebTab.FACULTY
                is Route.Rooms -> WebTab.ROOMS
                is Route.Courses -> WebTab.COURSES
                is Route.Departments -> WebTab.DEPARTMENTS
                is Route.Colleges -> WebTab.COLLEGES
                else -> {
                    // Find matching top level tab in history
                    history.lastOrNull { it in topLevelRoutes }?.let { route ->
                        tabs.find { it.route == route }
                    } ?: WebTab.SEARCH
                }
            }
        }

        val showBottomBar = currentRoute in topLevelRoutes
        val bottomBarOffset by animateDpAsState(
            targetValue = if (showBottomBar) 0.dp else 120.dp,
            animationSpec = tween(400),
            label = "bottom_bar_offset"
        )

        fun navigateTo(route: Route) {
            history.add(route)
            currentRoute = route
        }

        fun navigateBack() {
            if (history.size > 1) {
                history.removeAt(history.size - 1)
                currentRoute = history.last()
            }
        }

        FluidGradientBackground {
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .layerBackdrop(backdrop)
                ) {
                    when (val route = currentRoute) {
                        is Route.Search -> {
                            GlobalSearchScreen(
                                onNavigateToDetail = { type, id ->
                                    val nextRoute = when (type) {
                                        SearchResultType.STUDENT -> Route.StudentDetail(id)
                                        SearchResultType.EXAM -> Route.ExamDetail(id)
                                        SearchResultType.FACULTY -> Route.FacultyDetail(id)
                                        SearchResultType.ROOM -> Route.RoomDetail(id)
                                        SearchResultType.COURSE -> Route.CourseDetail(id)
                                        SearchResultType.DEPARTMENT -> Route.DepartmentDetail(id)
                                        SearchResultType.COLLEGE -> Route.CollegeDetail(id)
                                    }
                                    navigateTo(nextRoute)
                                }
                            )
                        }

                        is Route.Students -> {
                            StudentListScreen(
                                onStudentClick = { id ->
                                    navigateTo(Route.StudentDetail(id))
                                }
                            )
                        }

                        is Route.StudentDetail -> {
                            StudentDetailScreen(
                                studentId = route.id,
                                onNavigateToExam = { id -> navigateTo(Route.ExamDetail(id)) },
                                onNavigateToRoom = { id -> navigateTo(Route.RoomDetail(id)) },
                                onNavigateToFaculty = { id -> navigateTo(Route.FacultyDetail(id)) },
                                onBack = { navigateBack() }
                            )
                        }

                        is Route.Exams -> {
                            ExamListScreen(
                                onExamClick = { id ->
                                    navigateTo(Route.ExamDetail(id))
                                }
                            )
                        }

                        is Route.ExamDetail -> {
                            ExamDetailScreen(
                                examId = route.id,
                                onNavigateToCourse = { id -> navigateTo(Route.CourseDetail(id)) },
                                onNavigateToRoom = { id -> navigateTo(Route.RoomDetail(id)) },
                                onNavigateToFaculty = { id -> navigateTo(Route.FacultyDetail(id)) },
                                onNavigateToStudent = { id -> navigateTo(Route.StudentDetail(id)) },
                                onBack = { navigateBack() }
                            )
                        }

                        is Route.Faculty -> {
                            FacultyListScreen(
                                onFacultyClick = { id ->
                                    navigateTo(Route.FacultyDetail(id))
                                }
                            )
                        }

                        is Route.FacultyDetail -> {
                            FacultyDetailScreen(
                                facultyId = route.id,
                                onNavigateToDepartment = { id -> navigateTo(Route.DepartmentDetail(id)) },
                                onNavigateToExam = { id -> navigateTo(Route.ExamDetail(id)) },
                                onNavigateToRoom = { id -> navigateTo(Route.RoomDetail(id)) },
                                onBack = { navigateBack() }
                            )
                        }

                        is Route.Rooms -> {
                            RoomListScreen(
                                onRoomClick = { id ->
                                    navigateTo(Route.RoomDetail(id))
                                }
                            )
                        }

                        is Route.RoomDetail -> {
                            RoomDetailScreen(
                                roomId = route.id,
                                onNavigateToExam = { id -> navigateTo(Route.ExamDetail(id)) },
                                onNavigateToCourse = { id -> navigateTo(Route.CourseDetail(id)) },
                                onNavigateToFaculty = { id -> navigateTo(Route.FacultyDetail(id)) },
                                onBack = { navigateBack() }
                            )
                        }

                        is Route.Courses -> {
                            CourseListScreen(
                                onCourseClick = { id ->
                                    navigateTo(Route.CourseDetail(id))
                                }
                            )
                        }

                        is Route.CourseDetail -> {
                            CourseDetailScreen(
                                courseId = route.id,
                                onNavigateToFaculty = { id -> navigateTo(Route.FacultyDetail(id)) },
                                onNavigateToExam = { id -> navigateTo(Route.ExamDetail(id)) },
                                onBack = { navigateBack() }
                            )
                        }

                        is Route.Departments -> {
                            DepartmentListScreen(
                                onDepartmentClick = { id ->
                                    navigateTo(Route.DepartmentDetail(id))
                                }
                            )
                        }

                        is Route.DepartmentDetail -> {
                            DepartmentDetailScreen(
                                departmentId = route.id,
                                onNavigateToFaculty = { id -> navigateTo(Route.FacultyDetail(id)) },
                                onBack = { navigateBack() }
                            )
                        }

                        is Route.Colleges -> {
                            CollegeListScreen(
                                onCollegeClick = { id ->
                                    navigateTo(Route.CollegeDetail(id))
                                }
                            )
                        }

                        is Route.CollegeDetail -> {
                            CollegeDetailScreen(
                                collegeId = route.id,
                                onNavigateToDepartment = { id -> navigateTo(Route.DepartmentDetail(id)) },
                                onBack = { navigateBack() }
                            )
                        }
                    }
                }

                FloatingWebNavBar(
                    backdrop = backdrop,
                    tabs = tabs,
                    currentTab = currentTab,
                    onTabSelected = { tab ->
                        // Clear stack and set new route for top level tabs
                        history.clear()
                        navigateTo(tab.route)
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset { IntOffset(x = 0, y = bottomBarOffset.roundToPx()) }
                )
            }
        }
    }
}
