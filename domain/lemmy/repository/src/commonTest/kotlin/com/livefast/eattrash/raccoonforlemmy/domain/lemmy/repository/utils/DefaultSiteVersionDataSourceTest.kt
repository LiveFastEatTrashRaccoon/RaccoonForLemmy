package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils

import com.livefast.eattrash.raccoonforlemmy.core.api.provider.ServiceProvider
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verifyNoMoreCalls
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DefaultSiteVersionDataSourceTest {
    private val services =
        mock<ServiceProvider> {
            every { currentInstance } returns "feddit.it"
        }
    private val customServices = mock<ServiceProvider>()

    private val sut =
        DefaultSiteVersionDataSource(
            services = services,
            customServices = customServices,
        )

    @Test
    fun `given same version when invoke then result is as expected`() = runTest {
        everySuspend { services.getApiVersion() } returns "0.19.2"

        val res = sut.isAtLeast(major = 0, minor = 19, patch = 2)

        assertTrue(res)
        verifyNoMoreCalls(customServices)
    }

    @Test
    fun `given patch less than threshold when invoke then result is as expected`() = runTest {
        everySuspend { services.getApiVersion() } returns "0.19.2"

        val res = sut.isAtLeast(major = 0, minor = 19, patch = 3)

        assertFalse(res)
        verifyNoMoreCalls(customServices)
    }

    @Test
    fun `given patch greater than threshold when invoke then result is as expected`() = runTest {
        everySuspend { services.getApiVersion() } returns "0.19.2"

        val res = sut.isAtLeast(major = 0, minor = 19, patch = 1)

        assertTrue(res)
        verifyNoMoreCalls(customServices)
    }

    @Test
    fun `given minor less than threshold when invoke then result is as expected`() = runTest {
        everySuspend { services.getApiVersion() } returns "0.18.2"

        val res = sut.isAtLeast(major = 0, minor = 19, patch = 2)

        assertFalse(res)
        verifyNoMoreCalls(customServices)
    }

    @Test
    fun `given minor greater than threshold when invoke then result is as expected`() = runTest {
        everySuspend { services.getApiVersion() } returns "0.20.2"

        val res = sut.isAtLeast(major = 0, minor = 19, patch = 2)

        assertTrue(res)
        verifyNoMoreCalls(customServices)
    }

    @Test
    fun `given major less than threshold when invoke then result is as expected`() = runTest {
        everySuspend { services.getApiVersion() } returns "0.19.2"

        val res = sut.isAtLeast(major = 1, minor = 0, patch = 0)

        assertFalse(res)
        verifyNoMoreCalls(customServices)
    }

    @Test
    fun `given major greater than threshold when invoke then result is as expected`() = runTest {
        everySuspend { services.getApiVersion() } returns "1.0.0"

        val res = sut.isAtLeast(major = 0, minor = 19, patch = 2)

        assertTrue(res)
        verifyNoMoreCalls(customServices)
    }
}
