package com.livefast.eattrash.raccoonforlemmy.core.api.service.v3

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.LoginForm
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.LoginResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SuccessResponse
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

@AssistedFactory
fun interface AuthServiceV3Factory {
    fun create(@Assisted baseUrl: String, @Assisted client: HttpClient): DefaultAuthServiceV3
}

@AssistedInject
class DefaultAuthServiceV3(@Assisted val baseUrl: String, @Assisted val client: HttpClient) : AuthServiceV3 {
    override suspend fun login(form: LoginForm): LoginResponse = client.post("$baseUrl/v3/user/login") {
        contentType(ContentType.Application.Json)
        setBody(form)
    }.body()

    override suspend fun logout(): SuccessResponse = client.post("$baseUrl/v3/user/logout").body()
}
