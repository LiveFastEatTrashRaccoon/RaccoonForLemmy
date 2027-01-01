package com.livefast.eattrash.raccoonforlemmy.domain.identity.urlhandler

import com.livefast.eattrash.raccoonforlemmy.core.navigation.MainRouter
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.PostRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.withTimeoutOrNull

private const val RESOLVE_TIMEOUT_MS = 2500L

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultPostProcessor(
    private val identityRepository: IdentityRepository,
    private val postRepository: PostRepository,
    private val mainRouter: MainRouter,
    private val urlDecoder: UrlDecoder,
) : PostProcessor {
    override suspend fun process(url: String): Boolean = withTimeoutOrNull(RESOLVE_TIMEOUT_MS) {
        val auth = identityRepository.authToken.value
        val resolved =
            postRepository.getResolved(
                query = url,
                auth = auth,
            )

        if (resolved != null) {
            mainRouter.openPostDetail(resolved)
            true
        } else {
            val (post, instance) = urlDecoder.getPost(url)
            if (post != null) {
                mainRouter.openPostDetail(
                    post = post,
                    otherInstance = instance.orEmpty(),
                )
                true
            } else {
                false
            }
        }
    } ?: false
}
