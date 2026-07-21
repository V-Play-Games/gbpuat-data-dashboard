package net.vplaygames.gbpuat.web.router

sealed interface Route {
    data object Search : Route
    data object Students : Route
    data class StudentDetail(val id: String) : Route
    data object Exams : Route
    data class ExamDetail(val id: String) : Route
    data object Faculty : Route
    data class FacultyDetail(val id: String) : Route
    data object Rooms : Route
    data class RoomDetail(val id: String) : Route
    data object Courses : Route
    data class CourseDetail(val id: String) : Route
    data object Departments : Route
    data class DepartmentDetail(val id: String) : Route
    data object Colleges : Route
    data class CollegeDetail(val id: String) : Route
}
