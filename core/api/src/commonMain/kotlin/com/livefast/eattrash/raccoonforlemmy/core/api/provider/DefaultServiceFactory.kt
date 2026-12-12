package com.livefast.eattrash.raccoonforlemmy.core.api.provider

import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.AuthServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.AuthServiceV3Factory
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.CommentServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.CommentServiceV3Factory
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.CommunityServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.CommunityServiceV3Factory
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.ModlogServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.ModlogServiceV3Factory
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.PostServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.PostServiceV3Factory
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.PrivateMessageServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.PrivateMessageServiceV3Factory
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.SearchServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.SearchServiceV3Factory
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.SiteServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.SiteServiceV3Factory
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.UserServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.UserServiceV3Factory
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v4.AccountServiceV4
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v4.AccountServiceV4Factory
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v4.SiteServiceV4
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v4.SiteServiceV4Factory
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.ktor.client.HttpClient
import kotlin.reflect.KClass
import kotlin.reflect.cast

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultServiceFactory(
    authServiceV3Factory: AuthServiceV3Factory,
    commentServiceV3Factory: CommentServiceV3Factory,
    communityServiceV3Factory: CommunityServiceV3Factory,
    modlogServiceV3Factory: ModlogServiceV3Factory,
    postServiceV3Factory: PostServiceV3Factory,
    privateMessageServiceV3Factory: PrivateMessageServiceV3Factory,
    searchServiceV3Factory: SearchServiceV3Factory,
    siteServiceV3Factory: SiteServiceV3Factory,
    userServiceV3Factory: UserServiceV3Factory,
    accountServiceV4Factory: AccountServiceV4Factory,
    siteServiceV4Factory: SiteServiceV4Factory,
) : ServiceFactory {
    private val factoryMap: Map<KClass<*>, (String, HttpClient) -> Any> =
        mapOf(
            AuthServiceV3::class to authServiceV3Factory::create,
            CommentServiceV3::class to commentServiceV3Factory::create,
            CommunityServiceV3::class to communityServiceV3Factory::create,
            ModlogServiceV3::class to modlogServiceV3Factory::create,
            PostServiceV3::class to postServiceV3Factory::create,
            PrivateMessageServiceV3::class to privateMessageServiceV3Factory::create,
            SearchServiceV3::class to searchServiceV3Factory::create,
            SiteServiceV3::class to siteServiceV3Factory::create,
            UserServiceV3::class to userServiceV3Factory::create,
            AccountServiceV4::class to accountServiceV4Factory::create,
            SiteServiceV4::class to siteServiceV4Factory::create,
        )

    override fun <T : Any> create(clazz: KClass<T>, baseUrl: String, client: HttpClient): T {
        val creator = requireNotNull(factoryMap[clazz]) { "Unknown service class: ${clazz.simpleName}" }
        return clazz.cast(creator(baseUrl, client))
    }
}
