package net.vplaygames.gbpuat.server.routes

import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import net.vplaygames.gbpuat.server.index.SearchIndex

fun Route.roomRoutes() {
    get("/api/rooms") {
        val building = call.request.queryParameters["building"]

        var filteredList = SearchIndex.roomsMap.values.toList()

        if (!building.isNullOrBlank()) {
            filteredList = filteredList.filter { it.building.contains(building, ignoreCase = true) }
        }

        val sortedList = filteredList.sortedWith(compareBy({ it.building }, { it.name }))
        call.respond(sortedList)
    }

    get("/api/rooms/{id}") {
        val id = call.parameters["id"] ?: ""
        val room = SearchIndex.roomsMap[id]
        if (room != null) {
            call.respond(room)
        } else {
            call.respond(HttpStatusCode.NotFound, mapOf("error" to "Room with ID $id not found"))
        }
    }

    get("/api/rooms/{id}/schedule") {
        val id = call.parameters["id"] ?: ""
        val schedule = SearchIndex.roomScheduleIndex[id] ?: emptyList()
        call.respond(schedule)
    }
}
