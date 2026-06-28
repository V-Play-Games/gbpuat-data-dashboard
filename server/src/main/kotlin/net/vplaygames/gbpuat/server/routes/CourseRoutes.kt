package net.vplaygames.gbpuat.server.routes

import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import net.vplaygames.gbpuat.server.index.SearchIndex

fun Route.courseRoutes() {
    get("/api/courses") {
        val collegeId = call.request.queryParameters["collegeId"]
        val query = call.request.queryParameters["q"] ?: ""

        var filteredList = SearchIndex.coursesMap.values.toList()

        if (!collegeId.isNullOrBlank()) {
            filteredList = filteredList.filter { it.collegeId.equals(collegeId, ignoreCase = true) }
        }
        if (query.isNotBlank()) {
            filteredList = filteredList.filter {
                it.id.contains(query, ignoreCase = true) || it.name.contains(
                    query,
                    ignoreCase = true
                )
            }
        }

        val sortedList = filteredList.sortedBy { it.id }
        call.respond(sortedList)
    }

    get("/api/courses/{id}") {
        val id = call.parameters["id"] ?: ""
        val course = SearchIndex.coursesMap[id]
        if (course != null) {
            call.respond(course)
        } else {
            call.respond(HttpStatusCode.NotFound, mapOf("error" to "Course with ID $id not found"))
        }
    }
}
