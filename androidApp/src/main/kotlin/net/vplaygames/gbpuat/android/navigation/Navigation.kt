package net.vplaygames.gbpuat.android.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Room
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable
import net.vplaygames.gbpuat.android.ui.screen.detail.CollegeDetailScreen
import net.vplaygames.gbpuat.android.ui.screen.detail.CourseDetailScreen
import net.vplaygames.gbpuat.android.ui.screen.detail.DepartmentDetailScreen
import net.vplaygames.gbpuat.android.ui.screen.detail.ExamDetailScreen
import net.vplaygames.gbpuat.android.ui.screen.detail.FacultyDetailScreen
import net.vplaygames.gbpuat.android.ui.screen.GlobalSearchScreen
import net.vplaygames.gbpuat.android.ui.screen.detail.RoomDetailScreen
import net.vplaygames.gbpuat.android.ui.screen.detail.StudentDetailScreen
import net.vplaygames.gbpuat.android.ui.screen.list.CollegeListScreen
import net.vplaygames.gbpuat.android.ui.screen.list.CourseListScreen
import net.vplaygames.gbpuat.android.ui.screen.list.DepartmentListScreen
import net.vplaygames.gbpuat.android.ui.screen.list.ExamListScreen
import net.vplaygames.gbpuat.android.ui.screen.list.FacultyListScreen
import net.vplaygames.gbpuat.android.ui.screen.list.RoomListScreen
import net.vplaygames.gbpuat.android.ui.screen.list.StudentListScreen
import net.vplaygames.gbpuat.search.SearchResultType

@Serializable
sealed interface ScreenKey : NavKey {
    @Serializable
    data object Search : ScreenKey

    @Serializable
    data object Students : ScreenKey

    @Serializable
    data class StudentDetail(val id: String) : ScreenKey

    @Serializable
    data object Exams : ScreenKey

    @Serializable
    data class ExamDetail(val id: String) : ScreenKey

    @Serializable
    data object Faculty : ScreenKey

    @Serializable
    data class FacultyDetail(val id: String) : ScreenKey

    @Serializable
    data object Rooms : ScreenKey

    @Serializable
    data class RoomDetail(val id: String) : ScreenKey

    @Serializable
    data object Courses : ScreenKey

    @Serializable
    data class CourseDetail(val id: String) : ScreenKey

    @Serializable
    data object Departments : ScreenKey

    @Serializable
    data class DepartmentDetail(val id: String) : ScreenKey

    @Serializable
    data object Colleges : ScreenKey

    @Serializable
    data class CollegeDetail(val id: String) : ScreenKey
}

enum class NavigationTab(val key: ScreenKey, val icon: ImageVector, val label: String) {
    SEARCH(ScreenKey.Search, Icons.Default.Search, "Search"),
    STUDENTS(ScreenKey.Students, Icons.Default.People, "Students"),
    EXAMS(ScreenKey.Exams, Icons.Default.Event, "Exams"),
    FACULTY(ScreenKey.Faculty, Icons.Default.Person, "Faculty"),
    ROOMS(ScreenKey.Rooms, Icons.Default.Room, "Rooms"),
    COURSES(ScreenKey.Courses, Icons.Default.Book, "Courses"),
    DEPARTMENTS(ScreenKey.Departments, Icons.Default.Apartment, "Departments"),
    COLLEGES(ScreenKey.Colleges, Icons.Default.Domain, "Colleges")
}

@Composable
fun AppNavigation(
    backStack: MutableList<NavKey>,
    onBack: () -> Unit
) {
    NavDisplay(
        backStack = backStack,
        onBack = onBack,
        entryProvider = entryProvider {
            entry<ScreenKey.Search> {
                GlobalSearchScreen(
                    onNavigateToDetail = { type, id ->
                        val key = when (type) {
                            SearchResultType.STUDENT -> ScreenKey.StudentDetail(id)
                            SearchResultType.EXAM -> ScreenKey.ExamDetail(id)
                            SearchResultType.FACULTY -> ScreenKey.FacultyDetail(id)
                            SearchResultType.ROOM -> ScreenKey.RoomDetail(id)
                            SearchResultType.COURSE -> ScreenKey.CourseDetail(id)
                            SearchResultType.DEPARTMENT -> ScreenKey.DepartmentDetail(id)
                            SearchResultType.COLLEGE -> ScreenKey.CollegeDetail(id)
                        }
                        backStack.add(key)
                    }
                )
            }

            entry<ScreenKey.Students> {
                StudentListScreen(
                    onStudentClick = { id ->
                        backStack.add(ScreenKey.StudentDetail(id))
                    }
                )
            }
            entry<ScreenKey.StudentDetail> { key ->
                StudentDetailScreen(
                    studentId = key.id,
                    onNavigateToExam = { examId ->
                        backStack.add(ScreenKey.ExamDetail(examId))
                    },
                    onNavigateToRoom = { roomId ->
                        backStack.add(ScreenKey.RoomDetail(roomId))
                    },
                    onNavigateToFaculty = { facultyId ->
                        backStack.add(ScreenKey.FacultyDetail(facultyId))
                    },
                    onBack = onBack
                )
            }

            entry<ScreenKey.Exams> {
                ExamListScreen(
                    onExamClick = { id ->
                        backStack.add(ScreenKey.ExamDetail(id))
                    }
                )
            }
            entry<ScreenKey.ExamDetail> { key ->
                ExamDetailScreen(
                    examId = key.id,
                    onNavigateToCourse = { courseId ->
                        backStack.add(ScreenKey.CourseDetail(courseId))
                    },
                    onNavigateToRoom = { roomId ->
                        backStack.add(ScreenKey.RoomDetail(roomId))
                    },
                    onNavigateToFaculty = { facultyId ->
                        backStack.add(ScreenKey.FacultyDetail(facultyId))
                    },
                    onNavigateToStudent = { studentId ->
                        backStack.add(ScreenKey.StudentDetail(studentId))
                    },
                    onBack = onBack
                )
            }

            entry<ScreenKey.Faculty> {
                FacultyListScreen(
                    onFacultyClick = { id ->
                        backStack.add(ScreenKey.FacultyDetail(id))
                    }
                )
            }
            entry<ScreenKey.FacultyDetail> { key ->
                FacultyDetailScreen(
                    facultyId = key.id,
                    onNavigateToDepartment = { deptId ->
                        backStack.add(ScreenKey.DepartmentDetail(deptId))
                    },
                    onNavigateToExam = { examId ->
                        backStack.add(ScreenKey.ExamDetail(examId))
                    },
                    onNavigateToRoom = { roomId ->
                        backStack.add(ScreenKey.RoomDetail(roomId))
                    },
                    onBack = onBack
                )
            }

            entry<ScreenKey.Rooms> {
                RoomListScreen(
                    onRoomClick = { id ->
                        backStack.add(ScreenKey.RoomDetail(id))
                    }
                )
            }
            entry<ScreenKey.RoomDetail> { key ->
                RoomDetailScreen(
                    roomId = key.id,
                    onNavigateToExam = { examId ->
                        backStack.add(ScreenKey.ExamDetail(examId))
                    },
                    onNavigateToCourse = { courseId ->
                        backStack.add(ScreenKey.CourseDetail(courseId))
                    },
                    onNavigateToFaculty = { facultyId ->
                        backStack.add(ScreenKey.FacultyDetail(facultyId))
                    },
                    onBack = onBack
                )
            }

            entry<ScreenKey.Courses> {
                CourseListScreen(
                    onCourseClick = { id ->
                        backStack.add(ScreenKey.CourseDetail(id))
                    }
                )
            }
            entry<ScreenKey.CourseDetail> { key ->
                CourseDetailScreen(
                    courseId = key.id,
                    onNavigateToFaculty = { facultyId ->
                        backStack.add(ScreenKey.FacultyDetail(facultyId))
                    },
                    onNavigateToExam = { examId ->
                        backStack.add(ScreenKey.ExamDetail(examId))
                    },
                    onBack = onBack
                )
            }

            entry<ScreenKey.Departments> {
                DepartmentListScreen(
                    onDepartmentClick = { id ->
                        backStack.add(ScreenKey.DepartmentDetail(id))
                    }
                )
            }
            entry<ScreenKey.DepartmentDetail> { key ->
                DepartmentDetailScreen(
                    departmentId = key.id,
                    onNavigateToFaculty = { facultyId ->
                        backStack.add(ScreenKey.FacultyDetail(facultyId))
                    },
                    onBack = onBack
                )
            }

            entry<ScreenKey.Colleges> {
                CollegeListScreen(
                    onCollegeClick = { id ->
                        backStack.add(ScreenKey.CollegeDetail(id))
                    }
                )
            }
            entry<ScreenKey.CollegeDetail> { key ->
                CollegeDetailScreen(
                    collegeId = key.id,
                    onNavigateToDepartment = { deptId ->
                        backStack.add(ScreenKey.DepartmentDetail(deptId))
                    },
                    onBack = onBack
                )
            }
        }
    )
}
