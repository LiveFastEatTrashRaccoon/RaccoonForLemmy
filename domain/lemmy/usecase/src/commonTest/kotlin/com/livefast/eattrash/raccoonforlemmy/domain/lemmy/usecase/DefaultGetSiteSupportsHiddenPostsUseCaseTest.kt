package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.usecase

import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.SiteVersionDataSource
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DefaultGetSiteSupportsHiddenPostsUseCaseTest {
    private val siteVersionDataSource: SiteVersionDataSource = mock()

    private val sut =
        DefaultGetSiteSupportsHiddenPostsUseCase(
            siteVersionDataSource = siteVersionDataSource,
        )

    @Test
    fun `given version above threshold when invoke then results is as expected`() = runTest {
        everySuspend {
            siteVersionDataSource.isAtLeast(
                major = any(),
                minor = any(),
                patch = any(),
                otherInstance = any(),
            )
        } returns true

        val res = sut.invoke()

        assertTrue(res)
    }

    @Test
    fun `given version below threshold when invoke then results is as expected`() = runTest {
        everySuspend {
            siteVersionDataSource.isAtLeast(
                major = any(),
                minor = any(),
                patch = any(),
                otherInstance = any(),
            )
        } returns false

        val res = sut.invoke()

        assertFalse(res)
    }
}
