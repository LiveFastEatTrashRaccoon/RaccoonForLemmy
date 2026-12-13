package com.livefast.eattrash.raccoonforlemmy.core.api.service.v3

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.BlockInstanceForm
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.BlockInstanceResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.GetSiteResponse
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

@AssistedFactory
fun interface SiteServiceV3Factory {
    fun create(@Assisted baseUrl: String, @Assisted client: HttpClient): DefaultSiteServiceV3
}

@AssistedInject
class DefaultSiteServiceV3(@Assisted val baseUrl: String, @Assisted val client: HttpClient) : SiteServiceV3 {
    override suspend fun get(authHeader: String?, auth: String?): GetSiteResponse = client.get("$baseUrl/v3/site") {
        header("Authorization", authHeader)
        parameter("auth", auth)
    }.body()

    override suspend fun block(authHeader: String?, form: BlockInstanceForm): BlockInstanceResponse =
        client.post("$baseUrl/v3/site/block") {
            header("Authorization", authHeader)
            contentType(ContentType.Application.Json)
            setBody(form)
        }.body()
}
