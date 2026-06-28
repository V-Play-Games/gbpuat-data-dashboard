package net.vplaygames.gbpuat.server.routes

import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import net.vplaygames.gbpuat.api.CollegeDetail
import net.vplaygames.gbpuat.server.index.SearchIndex

fun Route.collegeRoutes() {
    get("/api/colleges") {
        val sortedList = SearchIndex.collegesMap.values.sortedBy { it.name }
        call.respond(sortedList)
    }

    get("/api/colleges/{id}") {
        val id = call.parameters["id"] ?: ""
        val college = SearchIndex.collegesMap[id]
        if (college != null) {
            val departmentsInCollege = getDepartmentsForCollege(college.id)

            // Stats computation
            val totalDepts = departmentsInCollege.size
            val totalFaculty = departmentsInCollege.flatMap { deptId ->
                SearchIndex.departmentsMap[deptId]?.faculties ?: emptyList()
            }.distinct().size

            val collegeCourses = SearchIndex.coursesMap.values.filter { it.collegeId == college.id }
            val totalCourses = collegeCourses.size

            val abbrev = when (college.id) {
                "college_of_technology" -> "COT"
                "college_of_agriculture" -> "COA"
                "college_of_basic_sciences_humanities" -> "CBSH"
                "college_of_community_science" -> "COCS"
                "college_of_fishries" -> "COF"
                "college_of_veterinary_animal_science" -> "COV"
                "college_of_agribusiness_management" -> "CABM"
                else -> ""
            }

            val totalStudents = if (abbrev.isNotEmpty()) {
                SearchIndex.studentsMap.values.count {
                    it.college.equals(
                        abbrev,
                        ignoreCase = true
                    )
                }
            } else {
                collegeCourses.sumOf { it.studentCount }
            }

            call.respond(
                CollegeDetail(
                    id = college.id,
                    name = college.name,
                    departments = departmentsInCollege,
                    totalDepartments = totalDepts,
                    totalFaculty = totalFaculty,
                    totalCourses = totalCourses,
                    totalStudents = totalStudents
                )
            )
        } else {
            call.respond(HttpStatusCode.NotFound, mapOf("error" to "College with ID $id not found"))
        }
    }
}

private fun getDepartmentsForCollege(collegeId: String): List<String> {
    val deptIds = mutableSetOf<String>()

    val keywords = when (collegeId) {
        "college_of_technology" -> listOf(
            "engineering",
            "technology",
            "computer",
            "civil",
            "electrical",
            "mechanical",
            "production",
            "industrial",
            "information"
        )

        "college_of_agriculture" -> listOf(
            "agricultural",
            "agronomy",
            "soil",
            "entomology",
            "plant_pathology",
            "horticulture",
            "agrometeorology"
        )

        "college_of_basic_sciences_humanities" -> listOf(
            "chemistry",
            "physics",
            "mathematics",
            "microbiology",
            "biochemistry",
            "biological",
            "environmental_science",
            "social_science",
            "library"
        )

        "college_of_community_science" -> listOf(
            "clothing",
            "family",
            "food_and_nutrition",
            "human_development",
            "home_science",
            "resource"
        )

        "college_of_fishries" -> listOf("fish", "aquaculture", "aquatic")
        "college_of_veterinary_animal_science" -> listOf(
            "veterinary",
            "animal",
            "livestock",
            "surgery",
            "anatomy",
            "gynaecology",
            "pathology",
            "pharmacology",
            "physiology",
            "medicine",
            "public_health"
        )

        "college_of_agribusiness_management" -> listOf(
            "agribusiness",
            "management",
            "abm",
            "operations"
        )

        else -> emptyList()
    }

    SearchIndex.departmentsMap.values.forEach { dept ->
        var matches = false
        // Check if any faculty in this department teaches a course in this college
        dept.faculties.forEach { facId ->
            val fac = SearchIndex.facultyMap[facId]
            if (fac != null) {
                val taughtCourses = SearchIndex.coursesMap.values.filter { it.facultyId == fac.id }
                if (taughtCourses.any { it.collegeId == collegeId }) {
                    matches = true
                }
            }
        }

        // Fallback keyword match
        if (!matches) {
            val deptNameLower = dept.name.lowercase()
            val deptIdLower = dept.id.lowercase()
            if (keywords.any { deptNameLower.contains(it) || deptIdLower.contains(it) }) {
                matches = true
            }
        }

        if (matches) {
            deptIds.add(dept.id)
        }
    }
    return deptIds.toList()
}
