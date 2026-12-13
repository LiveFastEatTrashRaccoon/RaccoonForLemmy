package com.livefast.eattrash.raccoonforlemmy.domain.identity.repository

import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.AccountModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.utils.network.NetworkManager
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.SiteRepository
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifyNoMoreCalls
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DefaultIdentityRepositoryTest {
    private val accountRepository = mock<AccountRepository>()
    private val siteRepository = mock<SiteRepository>()
    private val networkManager =
        mock<NetworkManager> {
            everySuspend { isNetworkAvailable() } returns true
        }

    private val sut =
        DefaultIdentityRepository(
            accountRepository = accountRepository,
            siteRepository = siteRepository,
            networkManager = networkManager,
        )

    @Test
    fun `given network available and user logged when startup then result is as expected`() = runTest {
        val fakeToken = "fake-token"
        val fakeAccount = AccountModel(username = "", instance = "", jwt = fakeToken)
        val fakeUser = UserModel(id = 1)
        everySuspend { accountRepository.getActive() } returns fakeAccount
        everySuspend { siteRepository.getCurrentUser(any()) } returns fakeUser

        sut.startup()

        val token = sut.authToken.value
        assertEquals(fakeToken, token)
        val isLogged = sut.isLogged.value
        assertTrue(isLogged == true)
        assertEquals(fakeUser, sut.cachedUser)

        verifySuspend {
            accountRepository.getActive()
            networkManager.isNetworkAvailable()
            siteRepository.getCurrentUser("fake-token")
        }
    }

    @Test
    fun `given network unavailable when startup then result is as expected`() = runTest {
        everySuspend { networkManager.isNetworkAvailable() } returns false
        val fakeToken = "fake-token"
        val fakeAccount = AccountModel(username = "", instance = "", jwt = fakeToken)
        val fakeUser = UserModel(id = 1)
        everySuspend { accountRepository.getActive() } returns fakeAccount
        everySuspend { siteRepository.getCurrentUser(any()) } returns fakeUser

        sut.startup()

        val token = sut.authToken.value
        assertEquals(fakeToken, token)
        val isLogged = sut.isLogged.value
        assertNull(isLogged)

        verifySuspend {
            accountRepository.getActive()
            networkManager.isNetworkAvailable()
        }
        verifyNoMoreCalls(siteRepository)
    }

    @Test
    fun `given not user logged when startup then result is as expected`() = runTest {
        everySuspend { accountRepository.getActive() } returns null

        sut.startup()

        val token = sut.authToken.value
        assertEquals("", token)
        val isLogged = sut.isLogged.value
        assertTrue(isLogged == false)
        assertNull(sut.cachedUser)

        verifySuspend {
            accountRepository.getActive()
        }
        verifyNoMoreCalls(networkManager, siteRepository)
    }
}
