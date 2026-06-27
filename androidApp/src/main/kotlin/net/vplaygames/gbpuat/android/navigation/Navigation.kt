package net.vplaygames.gbpuat.android.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import net.vplaygames.gbpuat.android.ui.search.GlobalSearchScreen
import net.vplaygames.gbpuat.android.ui.student.StudentDetailScreen
import net.vplaygames.gbpuat.android.ui.student.StudentListScreen
import net.vplaygames.gbpuat.android.ui.exam.ExamDetailScreen
import net.vplaygames.gbpuat.android.ui.exam.ExamListScreen
import net.vplaygames.gbpuat.android.ui.faculty.FacultyDetailScreen
import net.vplaygames.gbpuat.android.ui.faculty.FacultyListScreen
import net.vplaygames.gbpuat.android.ui.room.RoomDetailScreen
import net.vplaygames.gbpuat.android.ui.room.RoomListScreen
import net.vplaygames.gbpuat.android.ui.course.CourseDetailScreen
import net.vplaygames.gbpuat.android.ui.course.CourseListScreen
import net.vplaygames.gbpuat.android.ui.department.DepartmentDetailScreen
import net.vplaygames.gbpuat.android.ui.department.DepartmentListScreen
import net.vplaygames.gbpuat.android.ui.college.CollegeDetailScreen
import net.vplaygames.gbpuat.android.ui.college.CollegeListScreen

sealed class Screen(val route: String) {
    object Search : Screen("search")
    
    object Students : Screen("students")
    object StudentDetail : Screen("students/{id}") {
        fun createRoute(id: String) = "students/$id"
    }
    
    object Exams : Screen("exams")
    object ExamDetail : Screen("exams/{id}") {
        fun createRoute(id: String) = "exams/$id"
    }
    
    object Faculty : Screen("faculty")
    object FacultyDetail : Screen("faculty/{id}") {
        fun createRoute(id: String) = "faculty/$id"
    }
    
    object Rooms : Screen("rooms")
    object RoomDetail : Screen("rooms/{id}") {
        fun createRoute(id: String) = "rooms/$id"
    }
    
    object Courses : Screen("courses")
    object CourseDetail : Screen("courses/{id}") {
        fun createRoute(id: String) = "courses/$id"
    }
    
    object Departments : Screen("departments")
    object DepartmentDetail : Screen("departments/{id}") {
        fun createRoute(id: String) = "departments/$id"
    }
    
    object Colleges : Screen("colleges")
    object CollegeDetail : Screen("colleges/{id}") {
        fun createRoute(id: String) = "colleges/$id"
    }
}

enum class NavigationTab(val route: String, val icon: ImageVector, val label: String) {
    SEARCH(Screen.Search.route, Icons.Default.Search, "Search"),
    STUDENTS(Screen.Students.route, Icons.Default.People, "Students"),
    EXAMS(Screen.Exams.route, Icons.Default.Event, "Exams"),
    FACULTY(Screen.Faculty.route, Icons.Default.Person, "Faculty"),
    COLLEGES(Screen.Colleges.route, Icons.Default.Domain, "Colleges")
}

@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Search.route
    ) {
        // Search
        composable(Screen.Search.route) {
            GlobalSearchScreen(
                onNavigateToDetail = { type, id ->
                    val route = when (type) {
                        net.vplaygames.gbpuat.search.SearchResultType.STUDENT -> Screen.StudentDetail.createRoute(id)
                        net.vplaygames.gbpuat.search.SearchResultType.EXAM -> Screen.ExamDetail.createRoute(id)
                        net.vplaygames.gbpuat.search.SearchResultType.FACULTY -> Screen.FacultyDetail.createRoute(id)
                        net.vplaygames.gbpuat.search.SearchResultType.ROOM -> Screen.RoomDetail.createRoute(id)
                        net.vplaygames.gbpuat.search.SearchResultType.COURSE -> Screen.CourseDetail.createRoute(id)
                        net.vplaygames.gbpuat.search.SearchResultType.DEPARTMENT -> Screen.DepartmentDetail.createRoute(id)
                        net.vplaygames.gbpuat.search.SearchResultType.COLLEGE -> Screen.CollegeDetail.createRoute(id)
                    }
                    navController.navigate(route)
                }
            )
        }

        // Students
        composable(Screen.Students.route) {
            StudentListScreen(
                onStudentClick = { id ->
                    navController.navigate(Screen.StudentDetail.createRoute(id))
                }
            )
        }
        composable(Screen.StudentDetail.route) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: ""
            StudentDetailScreen(
                studentId = id,
                onNavigateToExam = { examId ->
                    navController.navigate(Screen.ExamDetail.createRoute(examId))
                },
                onNavigateToRoom = { roomId ->
                    navController.navigate(Screen.RoomDetail.createRoute(roomId))
                },
                onNavigateToFaculty = { facultyId ->
                    navController.navigate(Screen.FacultyDetail.createRoute(facultyId))
                },
                onBack = { navController.popBackStack() }
            )
        }

        // Exams
        composable(Screen.Exams.route) {
            ExamListScreen(
                onExamClick = { id ->
                    navController.navigate(Screen.ExamDetail.createRoute(id))
                }
            )
        }
        composable(Screen.ExamDetail.route) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: ""
            ExamDetailScreen(
                examId = id,
                onNavigateToCourse = { courseId ->
                    navController.navigate(Screen.CourseDetail.createRoute(courseId))
                },
                onNavigateToRoom = { roomId ->
                    navController.navigate(Screen.RoomDetail.createRoute(roomId))
                },
                onNavigateToFaculty = { facultyId ->
                    navController.navigate(Screen.FacultyDetail.createRoute(facultyId))
                },
                onNavigateToStudent = { studentId ->
                    navController.navigate(Screen.StudentDetail.createRoute(studentId))
                },
                onBack = { navController.popBackStack() }
            )
        }

        // Faculty
        composable(Screen.Faculty.route) {
            FacultyListScreen(
                onFacultyClick = { id ->
                    navController.navigate(Screen.FacultyDetail.createRoute(id))
                }
            )
        }
        composable(Screen.FacultyDetail.route) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: ""
            FacultyDetailScreen(
                facultyId = id,
                onNavigateToDepartment = { deptId ->
                    navController.navigate(Screen.DepartmentDetail.createRoute(deptId))
                },
                onNavigateToExam = { examId ->
                    navController.navigate(Screen.ExamDetail.createRoute(examId))
                },
                onNavigateToRoom = { roomId ->
                    navController.navigate(Screen.RoomDetail.createRoute(roomId))
                },
                onBack = { navController.popBackStack() }
            )
        }

        // Rooms
        composable(Screen.Rooms.route) {
            RoomListScreen(
                onRoomClick = { id ->
                    navController.navigate(Screen.RoomDetail.createRoute(id))
                }
            )
        }
        composable(Screen.RoomDetail.route) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: ""
            RoomDetailScreen(
                roomId = id,
                onNavigateToExam = { examId ->
                    navController.navigate(Screen.ExamDetail.createRoute(examId))
                },
                onNavigateToCourse = { courseId ->
                    navController.navigate(Screen.CourseDetail.createRoute(courseId))
                },
                onNavigateToFaculty = { facultyId ->
                    navController.navigate(Screen.FacultyDetail.createRoute(facultyId))
                },
                onBack = { navController.popBackStack() }
            )
        }

        // Courses
        composable(Screen.Courses.route) {
            CourseListScreen(
                onCourseClick = { id ->
                    navController.navigate(Screen.CourseDetail.createRoute(id))
                }
            )
        }
        composable(Screen.CourseDetail.route) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: ""
            CourseDetailScreen(
                courseId = id,
                onNavigateToCollege = { collegeId ->
                    navController.navigate(Screen.CollegeDetail.createRoute(collegeId))
                },
                onNavigateToFaculty = { facultyId ->
                    navController.navigate(Screen.FacultyDetail.createRoute(facultyId))
                },
                onNavigateToExam = { examId ->
                    navController.navigate(Screen.ExamDetail.createRoute(examId))
                },
                onBack = { navController.popBackStack() }
            )
        }

        // Departments
        composable(Screen.Departments.route) {
            DepartmentListScreen(
                onDepartmentClick = { id ->
                    navController.navigate(Screen.DepartmentDetail.createRoute(id))
                }
            )
        }
        composable(Screen.DepartmentDetail.route) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: ""
            DepartmentDetailScreen(
                departmentId = id,
                onNavigateToFaculty = { facultyId ->
                    navController.navigate(Screen.FacultyDetail.createRoute(facultyId))
                },
                onBack = { navController.popBackStack() }
            )
        }

        // Colleges
        composable(Screen.Colleges.route) {
            CollegeListScreen(
                onCollegeClick = { id ->
                    navController.navigate(Screen.CollegeDetail.createRoute(id))
                }
            )
        }
        composable(Screen.CollegeDetail.route) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: ""
            CollegeDetailScreen(
                collegeId = id,
                onNavigateToDepartment = { deptId ->
                    navController.navigate(Screen.DepartmentDetail.createRoute(deptId))
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
