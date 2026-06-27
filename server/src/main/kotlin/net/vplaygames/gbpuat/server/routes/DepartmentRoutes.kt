package net.vplaygames.gbpuat.server.routes

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import net.vplaygames.gbpuat.server.index.SearchIndex

fun Route.departmentRoutes() {
    get("/api/departments") {
        val sortedList = SearchIndex.departmentsMap.values.sortedBy { it.name }
        call.respond(sortedList)
    }

    get("/api/departments/{id}") {
        val id = call.parameters["id"] ?: ""
        val department = SearchIndex.departmentsMap[id]
        if (department != null) {
            call.respond(department)
        } else {
            call.respond(HttpStatusCode.NotFound, mapOf("error" to "Department with ID $id not found"))
        }
    }
}
