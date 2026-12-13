package com.livefast.eattrash.raccoonforlemmy.core.utils.network

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.ktor.client.HttpClient
import io.ktor.client.request.prepareGet
import io.ktor.http.HttpStatusCode

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultNetworkManager : NetworkManager {
    override suspend fun isNetworkAvailable(): Boolean {
        val factory = provideHttpClientEngine()
        val client = HttpClient(factory)
        return client.prepareGet("https://www.google.com").execute { httpResponse ->
            httpResponse.status == HttpStatusCode.OK
        }
    }
}
