package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.usecase

import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.SiteVersionDataSource
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertTrue

class DefaultGetSiteSupportsMediaListUseCaseTest {
    private val siteVersionDataSource: SiteVersionDataSource =
        mock {
            everySuspend {
                isAtLeast(
                    major = any(),
                    minor = any(),
                    patch = any(),
                    otherInstance = any(),
                )
            } returns true
        }
    private val sut =
        DefaultGetSiteSupportsMediaListUseCase(
            siteVersionDataSource = siteVersionDataSource,
        )

    @Test
    fun `when invoked then result and interactions are as expected`() = runTest {
        val res = sut()

        assertTrue(res)
        verifySuspend {
            siteVersionDataSource.isAtLeast(major = 0, minor = 19, patch = 4)
        }
    }
}
