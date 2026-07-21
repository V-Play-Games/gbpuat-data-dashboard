package net.vplaygames.gbpuat.client

import io.ktor.client.HttpClient

actual val httpClient: HttpClient by lazy {
    HttpClient()
}

actual val baseUrl: String = ""
