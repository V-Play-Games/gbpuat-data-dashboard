package net.vplaygames.gbpuat.server.routes

import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import net.vplaygames.gbpuat.search.SearchResultType
import net.vplaygames.gbpuat.server.index.SearchIndex

fun Route.searchRoutes() {
    get("/api/search") {
        val query = call.request.queryParameters["q"] ?: ""
        val typesParam = call.request.queryParameters["types"]
        val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 20
        val offset = call.request.queryParameters["offset"]?.toIntOrNull() ?: 0

        if (query.isBlank()) {
            call.respond(emptyList<net.vplaygames.gbpuat.search.SearchResult>())
            return@get
        }

        val types = typesParam?.split(",")
            ?.mapNotNull {
                try {
                    SearchResultType.valueOf(it.trim().uppercase())
                } catch (e: Exception) {
                    null
                }
            }
            ?.toSet()

        val results = SearchIndex.trie.search(query, types)
        val paginated = results.drop(offset).take(limit)
        call.respond(paginated)
    }
}
