package com.livefast.eattrash.raccoonforlemmy.domain.identity.repository

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.LoginForm
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.LoginResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SuccessResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.provider.ServiceProvider
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.AuthServiceV3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v3.V3
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v4.AccountServiceV4
import com.livefast.eattrash.raccoonforlemmy.core.api.service.v4.V4
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.SiteVersionDataSource
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifyNoMoreCalls
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DefaultAuthRepositoryTest {
    private val authServiceV3 = mock<AuthServiceV3>()
    private val accountServiceV4 = mock<AccountServiceV4>()
    private val v3Services =
        mock<V3> {
            every { auth } returns authServiceV3
        }
    private val v4Services =
        mock<V4> {
            every { account } returns accountServiceV4
        }
    private val serviceProvider =
        mock<ServiceProvider>(MockMode.autoUnit) {
            every { v3 } returns v3Services
            every { v4 } returns v4Services
        }
    private val siteVersionDataSource =
        mock<SiteVersionDataSource> {
            everySuspend {
                isAtLeast(
                    major = any(),
                    minor = any(),
                    patch = any(),
                    otherInstance = any(),
                )
            } returns false
        }

    private val sut =
        DefaultAuthRepository(
            services = serviceProvider,
            siteVersionDataSource = siteVersionDataSource,
        )

    // region V3
    @Test
    fun `given V3 and success when login then result is as expected`() = runTest {
        val loginData = LoginResponse(token = "")
        everySuspend { authServiceV3.login(any()) } returns loginData

        val res = sut.login("username", "password")

        assertTrue(res.isSuccess)
        val resultData = res.getOrThrow()
        assertEquals(loginData, resultData)
        verifySuspend {
            siteVersionDataSource.isAtLeast(major = 1, minor = 0, patch = 0)
            authServiceV3.login(LoginForm("username", "password"))
        }
        verifyNoMoreCalls(accountServiceV4)
    }

    @Test
    fun `given V3 and failure when login then result is as expected`() = runTest {
        val loginData = LoginResponse(error = "fake-error-message")
        everySuspend { authServiceV3.login(any()) } returns loginData

        val res = sut.login("username", "password")

        val resultData = res.getOrThrow()
        assertEquals(loginData, resultData)
        verifySuspend {
            siteVersionDataSource.isAtLeast(major = 1, minor = 0, patch = 0)
            authServiceV3.login(LoginForm("username", "password"))
        }
        verifyNoMoreCalls(accountServiceV4)
    }

    @Test
    fun `given V3 and success when logout then result is as expected`() = runTest {
        val response = SuccessResponse(success = true)
        everySuspend { authServiceV3.logout() } returns response

        val res = sut.logout()

        assertTrue(res.isSuccess)
        verifySuspend {
            siteVersionDataSource.isAtLeast(major = 1, minor = 0, patch = 0)
            authServiceV3.logout()
        }
        verifyNoMoreCalls(accountServiceV4)
    }

    @Test
    fun `given V3 and failure when logout then result is as expected`() = runTest {
        val response = SuccessResponse(success = false)
        everySuspend { authServiceV3.logout() } returns response

        val res = sut.logout()

        assertTrue(res.isFailure)
        verifySuspend {
            siteVersionDataSource.isAtLeast(major = 1, minor = 0, patch = 0)
            authServiceV3.logout()
        }
        verifyNoMoreCalls(accountServiceV4)
    }
    // endregion

    // region V4
    @Test
    fun `given V4 and success when login then result is as expected`() = runTest {
        everySuspend {
            siteVersionDataSource.isAtLeast(
                major = any(),
                minor = any(),
                patch = any(),
                otherInstance = any(),
            )
        } returns true
        val loginData = LoginResponse(token = "")
        everySuspend { accountServiceV4.login(any()) } returns loginData

        val res = sut.login("username", "password")

        assertTrue(res.isSuccess)
        val resultData = res.getOrThrow()
        assertEquals(loginData, resultData)
        verifySuspend {
            siteVersionDataSource.isAtLeast(major = 1, minor = 0, patch = 0)
            accountServiceV4.login(LoginForm("username", "password"))
        }
        verifyNoMoreCalls(authServiceV3)
    }

    @Test
    fun `given V4 and failure when login then result is as expected`() = runTest {
        everySuspend {
            siteVersionDataSource.isAtLeast(
                major = any(),
                minor = any(),
                patch = any(),
                otherInstance = any(),
            )
        } returns true
        val loginData = LoginResponse(error = "fake-error-message")
        everySuspend { accountServiceV4.login(any()) } returns loginData

        val res = sut.login("username", "password")

        val resultData = res.getOrThrow()
        assertEquals(loginData, resultData)
        verifySuspend {
            siteVersionDataSource.isAtLeast(major = 1, minor = 0, patch = 0)
            accountServiceV4.login(LoginForm("username", "password"))
        }
        verifyNoMoreCalls(authServiceV3)
    }

    @Test
    fun `given V4 and success when logout then result is as expected`() = runTest {
        everySuspend {
            siteVersionDataSource.isAtLeast(
                major = any(),
                minor = any(),
                patch = any(),
                otherInstance = any(),
            )
        } returns true
        val response = SuccessResponse(success = true)
        everySuspend { accountServiceV4.logout() } returns response

        val res = sut.logout()

        assertTrue(res.isSuccess)
        verifySuspend {
            siteVersionDataSource.isAtLeast(major = 1, minor = 0, patch = 0)
            accountServiceV4.logout()
        }
        verifyNoMoreCalls(authServiceV3)
    }

    @Test
    fun `given V4 and failure when logout then result is as expected`() = runTest {
        everySuspend {
            siteVersionDataSource.isAtLeast(
                major = any(),
                minor = any(),
                patch = any(),
                otherInstance = any(),
            )
        } returns true
        val response = SuccessResponse(success = false)
        everySuspend { accountServiceV4.logout() } returns response

        val res = sut.logout()

        assertTrue(res.isFailure)
        verifySuspend {
            siteVersionDataSource.isAtLeast(major = 1, minor = 0, patch = 0)
            accountServiceV4.logout()
        }
        verifyNoMoreCalls(authServiceV3)
    }
    // endregion
}
