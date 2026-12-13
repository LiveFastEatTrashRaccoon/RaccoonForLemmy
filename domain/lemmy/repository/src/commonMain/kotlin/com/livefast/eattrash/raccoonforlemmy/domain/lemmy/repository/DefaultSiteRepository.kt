package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.BlockInstanceForm
import com.livefast.eattrash.raccoonforlemmy.core.api.provider.ServiceProvider
import com.livefast.eattrash.raccoonforlemmy.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.AccountBansModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.AccountSettingsModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.LanguageModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.MetadataModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.SiteVersionDataSource
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.shouldUseV4
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.toAuthHeader
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.toDto
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.toModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.Named
import dev.zacsweers.metro.SingleIn

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultSiteRepository(
    @Named("default") private val services: ServiceProvider,
    @Named("custom") private val customServices: ServiceProvider,
    private val siteVersionDataSource: SiteVersionDataSource,
) : SiteRepository {
    override suspend fun getCurrentUser(auth: String): UserModel? = safeCallSuspend {
        val remoteUser =
            if (siteVersionDataSource.shouldUseV4()) {
                services.v4.account.get(authHeader = auth.toAuthHeader())
            } else {
                services.v3.site.get(
                    auth = auth,
                    authHeader = auth.toAuthHeader(),
                ).myUser
            }
        remoteUser?.let {
            val user = it.localUserView?.person
            val counts = it.localUserView?.counts
            user?.toModel()?.copy(score = counts?.toModel())
        }
    }

    override suspend fun getSiteVersion(auth: String?, otherInstance: String?): String? = safeCallSuspend {
        if (otherInstance.isNullOrEmpty()) {
            val response = services.v3.site.get(authHeader = auth.toAuthHeader())
            response.version.takeIf { !it.isNullOrEmpty() }
        } else {
            customServices.changeInstance(otherInstance)
            val response = customServices.v3.site.get(authHeader = "")
            response.version.takeIf { !it.isNullOrEmpty() }
        }
    }

    override suspend fun block(id: Long, blocked: Boolean, auth: String?) {
        val data =
            BlockInstanceForm(
                instanceId = id,
                block = blocked,
            )
        services.v3.site.block(
            authHeader = auth.toAuthHeader(),
            form = data,
        )
    }

    override suspend fun getMetadata(url: String): MetadataModel? = safeCallSuspend {
        val response = services.v3.post.getSiteMetadata(url = url)
        response.metadata.toModel()
    }

    override suspend fun getLanguages(auth: String?): List<LanguageModel> = safeCallSuspend {
        val response =
            services.v3.site.get(
                auth = auth,
                authHeader = auth.toAuthHeader(),
            )
        response.allLanguages.map { it.toModel() }
    }.orEmpty()

    override suspend fun getAccountSettings(auth: String): AccountSettingsModel? = safeCallSuspend {
        val response =
            services.v3.site.get(
                auth = auth,
                authHeader = auth.toAuthHeader(),
            )
        response.myUser?.localUserView?.toModel()
    }

    override suspend fun updateAccountSettings(auth: String, value: AccountSettingsModel) {
        val formData = value.toDto().copy(auth = auth)
        services.v3.user.saveUserSettings(
            authHeader = auth.toAuthHeader(),
            form = formData,
        )
    }

    override suspend fun getBans(auth: String): AccountBansModel? = safeCallSuspend {
        val response =
            services.v3.site.get(
                auth = auth,
                authHeader = auth.toAuthHeader(),
            )
        response.myUser?.run {
            AccountBansModel(
                users = personBlocks.map { it.target.toModel() },
                communities = communityBlocks.map { it.community.toModel() },
                instances = instanceBlocks.map { it.instance.toModel() },
            )
        }
    }

    override suspend fun getAdmins(otherInstance: String?): List<UserModel> = safeCallSuspend {
        if (otherInstance.isNullOrEmpty()) {
            val response = services.v3.site.get()
            response.admins.map { it.toModel() }
        } else {
            customServices.changeInstance(otherInstance)
            val response = customServices.v3.site.get()
            response.admins.map { it.toModel() }
        }
    }.orEmpty()
}
