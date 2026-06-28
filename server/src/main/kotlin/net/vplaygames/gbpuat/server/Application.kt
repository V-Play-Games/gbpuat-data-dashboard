package net.vplaygames.gbpuat.server

import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.CacheControl
import io.ktor.http.content.CachingOptions
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.cachingheaders.CachingHeaders
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import net.vplaygames.gbpuat.server.data.DataStore
import net.vplaygames.gbpuat.server.index.SearchIndex
import net.vplaygames.gbpuat.server.routes.collegeRoutes
import net.vplaygames.gbpuat.server.routes.courseRoutes
import net.vplaygames.gbpuat.server.routes.departmentRoutes
import net.vplaygames.gbpuat.server.routes.examRoutes
import net.vplaygames.gbpuat.server.routes.facultyRoutes
import net.vplaygames.gbpuat.server.routes.roomRoutes
import net.vplaygames.gbpuat.server.routes.searchRoutes
import net.vplaygames.gbpuat.server.routes.studentRoutes

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    // 1. Load Data
    try {
        DataStore.load()
    } catch (e: Exception) {
        println("CRITICAL: Failed to load data store: ${e.message}")
        e.printStackTrace()
    }

    // 2. Build Search Indexes
    try {
        SearchIndex.init()
    } catch (e: Exception) {
        println("CRITICAL: Failed to build search indexes: ${e.message}")
        e.printStackTrace()
    }

    // 3. Install Features
    install(ContentNegotiation) {
        json()
    }

    install(CachingHeaders) {
        options { _, outgoingContent ->
            val contentType = outgoingContent.contentType?.withoutParameters()
            if (contentType?.contentType == "application" && contentType.contentSubtype == "json") {
                CachingOptions(CacheControl.MaxAge(maxAgeSeconds = 3600))
            } else {
                null
            }
        }
    }

    install(CORS) {
        anyHost()
        allowHeader(HttpHeaders.ContentType)
    }

    install(CallLogging)

    install(StatusPages) {
        exception<Throwable> { call, cause ->
            call.respond(
                HttpStatusCode.InternalServerError,
                mapOf("error" to (cause.message ?: "Internal Server Error"))
            )
        }
    }

    // 4. Configure Routing
    routing {
        // Simple health check route
        get("/") {
            call.respondText("GBPUAT Ktor Server is Running!", contentType = ContentType.Text.Plain)
        }

        searchRoutes()
        studentRoutes()
        examRoutes()
        facultyRoutes()
        roomRoutes()
        courseRoutes()
        departmentRoutes()
        collegeRoutes()
    }
}
