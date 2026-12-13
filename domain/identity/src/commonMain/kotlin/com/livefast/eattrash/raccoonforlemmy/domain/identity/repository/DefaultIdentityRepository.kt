package com.livefast.eattrash.raccoonforlemmy.domain.identity.repository

import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.utils.network.NetworkManager
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.SiteRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.MutableStateFlow

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultIdentityRepository(
    private val accountRepository: AccountRepository,
    private val siteRepository: SiteRepository,
    private val networkManager: NetworkManager,
) : IdentityRepository {
    override val authToken = MutableStateFlow<String?>(null)
    override val isLogged = MutableStateFlow<Boolean?>(null)
    override var cachedUser: UserModel? = null
        private set

    override suspend fun startup() {
        val account = accountRepository.getActive()
        if (account != null) {
            authToken.value = account.jwt
        } else {
            authToken.value = ""
        }
        refreshLoggedState()
    }

    override fun storeToken(jwt: String) {
        authToken.value = jwt
    }

    override fun clearToken() {
        authToken.value = ""
        cachedUser = null
        isLogged.value = false
    }

    override suspend fun refreshLoggedState() {
        val auth = authToken.value.orEmpty()
        isLogged.value = null
        if (auth.isNotEmpty()) {
            val newIsLogged =
                if (networkManager.isNetworkAvailable()) {
                    refreshCachedUser(auth)
                    cachedUser != null
                } else {
                    null
                }
            isLogged.value = newIsLogged
        } else {
            cachedUser = null
            isLogged.value = false
        }
    }

    private suspend fun refreshCachedUser(auth: String) {
        val remoteUser = siteRepository.getCurrentUser(auth)
        cachedUser = remoteUser
    }
}
