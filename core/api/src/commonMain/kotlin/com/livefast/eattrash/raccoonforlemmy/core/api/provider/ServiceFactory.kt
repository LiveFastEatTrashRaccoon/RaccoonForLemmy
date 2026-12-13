package com.livefast.eattrash.raccoonforlemmy.core.api.provider

import io.ktor.client.HttpClient
import kotlin.reflect.KClass

interface ServiceFactory {
    fun <T : Any> create(clazz: KClass<T>, baseUrl: String, client: HttpClient): T
}

inline fun <reified T : Any> ServiceFactory.create(baseUrl: String, client: HttpClient): T =
    create(T::class, baseUrl, client)
