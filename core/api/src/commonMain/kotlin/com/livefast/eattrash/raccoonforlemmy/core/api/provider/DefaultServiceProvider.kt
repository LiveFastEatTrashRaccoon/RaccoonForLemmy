package com.livefast.eattrash.raccoonforlemmy.core.api.provider

import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.AuthServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.CommentServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.CommunityServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.ModlogServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.PostServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.PrivateMessageServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.SearchServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.SiteServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.UserServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.V3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v4.AccountServiceV4
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v4.SiteServiceV4
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v4.V4
import com.livefast.eattrash.raccoonforlemmy.core.utils.debug.AppInfoRepository
import com.livefast.eattrash.raccoonforlemmy.core.utils.safeCallSuspend
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class DefaultServiceProvider(
    private val factory: HttpClientEngine,
    private val serviceFactory: ServiceFactory,
    private val appInfoRepository: AppInfoRepository,
    private val json: Json,
    private val logger: Logger,
) : ServiceProvider {

    override val defaultInstance: String get() = DEFAULT_INSTANCE

    override var currentInstance: String = defaultInstance

    override lateinit var v3: V3

    override lateinit var v4: V4

    private val baseUrl: String get() = "https://$currentInstance/api"

    private val loggingEnabled: Boolean get() = appInfoRepository.geInfo().isDebug

    init {
        reinitialize()
    }

    override fun changeInstance(value: String) {
        if (currentInstance != value) {
            currentInstance = value
            reinitialize()
        }
    }

    private fun reinitialize() {
        val client =
            HttpClient(factory) {
                defaultRequest {
                    url {
                        host = currentInstance
                    }
                }
                install(HttpTimeout) {
                    requestTimeoutMillis = 600_000
                    connectTimeoutMillis = 30_000
                    socketTimeoutMillis = 30_000
                }
                if (loggingEnabled) {
                    install(Logging) {
                        logger = this@DefaultServiceProvider.logger
                        level = LogLevel.ALL
                    }
                }
                install(ContentNegotiation) {
                    json(json)
                }
            }
        v3 =
            object : V3 {
                override val auth = serviceFactory.create<AuthServiceV3>(baseUrl, client)
                override val post = serviceFactory.create<PostServiceV3>(baseUrl, client)
                override val community = serviceFactory.create<CommunityServiceV3>(baseUrl, client)
                override val user = serviceFactory.create<UserServiceV3>(baseUrl, client)
                override val site = serviceFactory.create<SiteServiceV3>(baseUrl, client)
                override val comment = serviceFactory.create<CommentServiceV3>(baseUrl, client)
                override val search = serviceFactory.create<SearchServiceV3>(baseUrl, client)
                override val privateMessages = serviceFactory.create<PrivateMessageServiceV3>(baseUrl, client)
                override val modLog = serviceFactory.create<ModlogServiceV3>(baseUrl, client)
            }
        v4 =
            object : V4 {
                override val account = serviceFactory.create<AccountServiceV4>(baseUrl, client)
                override val site = serviceFactory.create<SiteServiceV4>(baseUrl, client)
            }
    }

    override suspend fun getApiVersion(): String {
        val site =
            safeCallSuspend {
                v4.site.get()
            } ?: safeCallSuspend {
                v3.site.get()
            }
        return site?.version.orEmpty()
    }

    companion object {
        private const val DEFAULT_INSTANCE = "lemmy.world"
    }
}
