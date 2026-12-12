package com.livefast.eattrash.raccoonforlemmy.core.api.service.v4

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.GetSiteResponse
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header

@AssistedFactory
fun interface SiteServiceV4Factory {
    fun create(@Assisted baseUrl: String, @Assisted client: HttpClient): DefaultSiteServiceV4
}

@AssistedInject
class DefaultSiteServiceV4(@Assisted val baseUrl: String, @Assisted val client: HttpClient) : SiteServiceV4 {
    override suspend fun get(authHeader: String?): GetSiteResponse = client.get("$baseUrl/v4/site") {
        header("Authorization", authHeader)
    }.body()
}
