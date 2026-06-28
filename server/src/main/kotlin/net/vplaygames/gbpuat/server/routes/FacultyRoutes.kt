package net.vplaygames.gbpuat.server.routes

import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import net.vplaygames.gbpuat.server.index.SearchIndex

fun Route.facultyRoutes() {
    get("/api/faculty") {
        val query = call.request.queryParameters["q"] ?: ""
        val departmentId = call.request.queryParameters["departmentId"]
        val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 50
        val offset = call.request.queryParameters["offset"]?.toIntOrNull() ?: 0

        // 1. Initial list from query tokens
        var filteredList = if (query.isNotBlank()) {
            val idsSet = SearchIndex.searchInvertedIndex(query, SearchIndex.facultyNameInvertedIndex)
            idsSet.mapNotNull { SearchIndex.facultyMap[it] }
        } else {
            SearchIndex.facultyMap.values.toList()
        }

        // 2. Apply filters
        if (!departmentId.isNullOrBlank()) {
            filteredList = filteredList.filter {
                it.departmentId?.equals(
                    departmentId,
                    ignoreCase = true
                ) == true
            }
        }

        val sortedList = filteredList.sortedBy { it.name }
        val paginated = sortedList.drop(offset).take(limit)
        call.respond(paginated)
    }

    get("/api/faculty/{id}") {
        val id = call.parameters["id"] ?: ""
        val faculty = SearchIndex.facultyMap[id]
        if (faculty != null) {
            call.respond(faculty)
        } else {
            call.respond(HttpStatusCode.NotFound, mapOf("error" to "Faculty with ID $id not found"))
        }
    }

    get("/api/faculty/{id}/duties") {
        val id = call.parameters["id"] ?: ""
        val duties = SearchIndex.facultyDutiesIndex[id] ?: emptyList()
        call.respond(duties)
    }
}
