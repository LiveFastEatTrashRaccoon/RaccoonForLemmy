package com.livefast.eattrash.raccoonforlemmy.domain.identity.urlhandler

import com.livefast.eattrash.raccoonforlemmy.core.navigation.MainRouter
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommunityRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.withTimeoutOrNull

private const val RESOLVE_TIMEOUT_MS = 2500L

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultCommunityProcessor(
    private val identityRepository: IdentityRepository,
    private val communityRepository: CommunityRepository,
    private val mainRouter: MainRouter,
    private val urlDecoder: UrlDecoder,
) : CommunityProcessor {
    override suspend fun process(url: String): Boolean = withTimeoutOrNull(RESOLVE_TIMEOUT_MS) {
        val auth = identityRepository.authToken.value
        val resolved =
            communityRepository.getResolved(
                query = url,
                auth = auth,
            )

        if (resolved != null) {
            mainRouter.openCommunityDetail(community = resolved)
            true
        } else {
            val community = urlDecoder.getCommunity(url)
            if (community != null) {
                mainRouter.openCommunityDetail(
                    community = community,
                    otherInstance = community.host,
                )
                true
            } else {
                false
            }
        }
    } ?: false
}
