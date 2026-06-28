package net.vplaygames.gbpuat.server.routes

import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import net.vplaygames.gbpuat.server.index.SearchIndex

fun Route.studentRoutes() {
    get("/api/students") {
        val query = call.request.queryParameters["q"] ?: ""
        val batch = call.request.queryParameters["batch"]
        val course = call.request.queryParameters["course"]
        val college = call.request.queryParameters["college"]
        val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 20
        val offset = call.request.queryParameters["offset"]?.toIntOrNull() ?: 0

        // 1. Initial set of student IDs based on query
        var filteredList = if (query.isNotBlank()) {
            val queryTokens =
                query.lowercase().split(Regex("[^a-zA-Z0-9]+")).filter { it.isNotEmpty() }
            var matchingIds: Set<String>? = null
            for (token in queryTokens) {
                // Find keys in inverted index that start with this token
                val matchedTokenIds = SearchIndex.studentNameInvertedIndex.entries
                    .filter { it.key.startsWith(token) }
                    .flatMap { it.value }
                    .toSet()

                matchingIds = if (matchingIds == null) {
                    matchedTokenIds
                } else {
                    matchingIds.intersect(matchedTokenIds)
                }
                if (matchingIds.isEmpty()) break
            }
            // Add direct ID match if query is numeric
            val directIdMatch = SearchIndex.studentsMap[query.trim()]
            val idsSet = matchingIds ?: emptySet()
            val finalIds = if (directIdMatch != null) idsSet + directIdMatch.id else idsSet

            finalIds.mapNotNull { SearchIndex.studentsMap[it] }
        } else {
            // No search query, use all students
            SearchIndex.studentsMap.values.toList()
        }

        // 2. Apply filters
        if (!batch.isNullOrBlank()) {
            filteredList = filteredList.filter { it.batch.equals(batch, ignoreCase = true) }
        }
        if (!course.isNullOrBlank()) {
            filteredList = filteredList.filter { it.course.contains(course, ignoreCase = true) }
        }
        if (!college.isNullOrBlank()) {
            filteredList = filteredList.filter { it.college.equals(college, ignoreCase = true) }
        }

        // Sort by ID or name
        val sortedList = filteredList.sortedBy { it.id }

        val paginated = sortedList.drop(offset).take(limit)
        call.respond(paginated)
    }

    get("/api/students/{id}") {
        val id = call.parameters["id"] ?: ""
        val student = SearchIndex.studentsMap[id]
        if (student != null) {
            call.respond(student)
        } else {
            call.respond(HttpStatusCode.NotFound, mapOf("error" to "Student with ID $id not found"))
        }
    }

    get("/api/students/{id}/exams") {
        val id = call.parameters["id"] ?: ""
        val exams = SearchIndex.studentExamsIndex[id] ?: emptyList()
        call.respond(exams)
    }
}
