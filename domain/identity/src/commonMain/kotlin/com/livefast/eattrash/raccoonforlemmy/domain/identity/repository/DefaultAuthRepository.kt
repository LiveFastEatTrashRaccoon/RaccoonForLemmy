package com.livefast.eattrash.raccoonforlemmy.domain.identity.repository

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.LoginForm
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.LoginResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.provider.ServiceProvider
import com.livefast.eattrash.raccoonforlemmy.core.utils.safeCallSuspend
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.SiteVersionDataSource
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.shouldUseV4
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.Named
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CancellationException

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultAuthRepository(
    @Named("default") private val services: ServiceProvider,
    private val siteVersionDataSource: SiteVersionDataSource,
) : AuthRepository {
    override suspend fun login(username: String, password: String, totp2faToken: String?): Result<LoginResponse> =
        runCatching {
            val data =
                LoginForm(
                    username = username,
                    password = password,
                    totp2faToken = totp2faToken,
                )
            if (siteVersionDataSource.shouldUseV4()) {
                services.v4.account.login(data)
            } else {
                services.v3.auth.login(data)
            }
        }.onFailure {
            if (it is CancellationException) throw it
        }

    override suspend fun logout(): Boolean = safeCallSuspend {
        val response =
            if (siteVersionDataSource.shouldUseV4()) {
                services.v4.account.logout()
            } else {
                services.v3.auth.logout()
            }
        response.success
    } ?: false
}
