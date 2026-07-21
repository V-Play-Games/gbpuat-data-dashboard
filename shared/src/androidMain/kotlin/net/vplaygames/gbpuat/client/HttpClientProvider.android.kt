package net.vplaygames.gbpuat.client

import android.content.Context
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import okhttp3.Cache
import java.io.File

object ApiClientInitializer {
    private var appContext: Context? = null

    fun initialize(context: Context) {
        appContext = context.applicationContext
    }

    val cacheDir: File?
        get() = appContext?.cacheDir
}

actual val httpClient: HttpClient by lazy {
    HttpClient(OkHttp) {
        engine {
            config {
                ApiClientInitializer.cacheDir?.let { dir ->
                    val cacheSize = 50L * 1024L * 1024L // 50 MiB
                    cache(Cache(File(dir, "http_cache"), cacheSize))
                }
            }
        }
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
            })
        }
    }
}

actual val baseUrl: String = "https://api.vplaygames.net"
