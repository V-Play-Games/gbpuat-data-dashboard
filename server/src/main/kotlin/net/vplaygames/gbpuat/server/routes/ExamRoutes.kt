package net.vplaygames.gbpuat.server.routes

import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import net.vplaygames.gbpuat.server.index.SearchIndex

fun Route.examRoutes() {
    get("/api/exams") {
        val date = call.request.queryParameters["date"]
        val courseId = call.request.queryParameters["courseId"]
        val semester = call.request.queryParameters["semester"]
        val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 20
        val offset = call.request.queryParameters["offset"]?.toIntOrNull() ?: 0

        // 1. Fetch initial set of exams using indexes if possible
        var filteredList = if (!courseId.isNullOrBlank()) {
            SearchIndex.courseExamsIndex[courseId.trim().uppercase()] ?: emptyList()
        } else if (!date.isNullOrBlank()) {
            SearchIndex.dateExamsIndex[date.trim()] ?: emptyList()
        } else {
            SearchIndex.examsMap.values.toList()
        }

        // 2. Apply filters
        if (!courseId.isNullOrBlank() && semester != null) {
            // Already fetched by courseId, just apply semester filter
            filteredList = filteredList.filter { it.semester.equals(semester, ignoreCase = true) }
        } else {
            if (!courseId.isNullOrBlank()) {
                filteredList =
                    filteredList.filter { it.courseId.equals(courseId, ignoreCase = true) }
            }
            if (!date.isNullOrBlank()) {
                filteredList = filteredList.filter { it.date.equals(date, ignoreCase = true) }
            }
            if (!semester.isNullOrBlank()) {
                filteredList =
                    filteredList.filter { it.semester.equals(semester, ignoreCase = true) }
            }
        }

        // Sort chronologically by date then slot time
        val sortedList = filteredList.sortedWith(compareBy({ it.date }, { it.slot.start }))

        val paginated = sortedList.drop(offset).take(limit)
        call.respond(paginated)
    }

    get("/api/exams/{id}") {
        val id = call.parameters["id"] ?: ""
        val exam = SearchIndex.examsMap[id]
        if (exam != null) {
            call.respond(exam)
        } else {
            call.respond(HttpStatusCode.NotFound, mapOf("error" to "Exam with ID $id not found"))
        }
    }
}
