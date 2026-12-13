package com.livefast.eattrash.raccoonforlemmy.unit.acknowledgements.datasource

import com.livefast.eattrash.raccoonforlemmy.core.utils.network.provideHttpClientEngine
import com.livefast.eattrash.raccoonforlemmy.core.utils.safeCallSuspend
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.request
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultAcknowledgementsRemoteDataSource(factory: HttpClientEngine = provideHttpClientEngine()) :
    AcknowledgementsRemoteDataSource {
    private val client: HttpClient =
        HttpClient(factory) {
            install(HttpTimeout) {
                requestTimeoutMillis = 600_000
                connectTimeoutMillis = 30_000
                socketTimeoutMillis = 30_000
            }
        }

    override suspend fun getAcknowledgements(): List<Acknowledgement>? = safeCallSuspend {
        client.request(JSON_URL).run {
            val text = bodyAsText()
            Json.decodeFromString<List<Acknowledgement>>(text)
        }
    }

    companion object {
        private const val JSON_URL =
            "https://raw.githubusercontent.com/LiveFastEatTrashRaccoon/RaccoonForLemmy/master/docs/acknowledgements.json"
    }
}
