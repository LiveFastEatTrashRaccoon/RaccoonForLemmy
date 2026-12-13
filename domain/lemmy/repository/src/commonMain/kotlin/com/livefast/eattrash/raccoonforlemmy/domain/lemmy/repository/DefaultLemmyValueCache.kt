package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.GetSiteResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.provider.ServiceProvider
import com.livefast.eattrash.raccoonforlemmy.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.toAuthHeader
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.Named
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultLemmyValueCache(@Named("default") private val services: ServiceProvider) : LemmyValueCache {
    override var isCurrentUserAdmin = MutableStateFlow(false)
    override var isCurrentUserModerator = MutableStateFlow(false)
    override var isDownVoteEnabled = MutableStateFlow(false)
    override var isCommunityCreationAdminOnly = MutableStateFlow(false)

    override suspend fun refresh(auth: String?) {
        val response =
            safeCallSuspend {
                services.v3.site.get(
                    auth = auth,
                    authHeader = auth.toAuthHeader(),
                )
            } ?: GetSiteResponse()
        isDownVoteEnabled.update {
            response.siteView?.localSite?.enableDownvotes == true
        }
        isCommunityCreationAdminOnly.update {
            response.siteView?.localSite?.communityCreationAdminOnly == true
        }
        val currentUserId =
            response.myUser
                ?.localUserView
                ?.person
                ?.id
        isCurrentUserAdmin.update {
            response.admins.any { admin -> admin.person.id == currentUserId }
        }
        isCurrentUserModerator.update {
            response.myUser?.moderates?.isNotEmpty() == true
        }
    }
}
