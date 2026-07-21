package net.vplaygames.gbpuat.web.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Room
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.graphics.vector.ImageVector
import net.vplaygames.gbpuat.web.router.Route

enum class WebTab(val route: Route, val icon: ImageVector, val label: String) {
    SEARCH(Route.Search, Icons.Default.Search, "Search"),
    STUDENTS(Route.Students, Icons.Default.People, "Students"),
    EXAMS(Route.Exams, Icons.Default.Event, "Exams"),
    FACULTY(Route.Faculty, Icons.Default.Person, "Faculty"),
    ROOMS(Route.Rooms, Icons.Default.Room, "Rooms"),
    COURSES(Route.Courses, Icons.Default.Book, "Courses"),
    DEPARTMENTS(Route.Departments, Icons.Default.Apartment, "Departments"),
    COLLEGES(Route.Colleges, Icons.Default.Domain, "Colleges")
}
