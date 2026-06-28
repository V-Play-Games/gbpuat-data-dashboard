package net.vplaygames.gbpuat.android.data

import android.content.Context
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import okhttp3.Cache
import java.io.File

object ApiClient {
    const val BASE_URL = "https://api.vplaygames.net"

    private var appContext: Context? = null

    fun initialize(context: Context) {
        appContext = context.applicationContext
    }

    val client: HttpClient by lazy {
        HttpClient(OkHttp) {
            engine {
                config {
                    appContext?.let { context ->
                        val cacheSize = 50L * 1024L * 1024L // 50 MiB
                        val cacheDir = File(context.cacheDir, "http_cache")
                        cache(Cache(cacheDir, cacheSize))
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
}
