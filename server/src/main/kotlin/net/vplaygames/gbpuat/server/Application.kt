package net.vplaygames.gbpuat.server

import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.calllogging.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import net.vplaygames.gbpuat.server.data.DataStore
import net.vplaygames.gbpuat.server.index.SearchIndex
import net.vplaygames.gbpuat.server.routes.*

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
