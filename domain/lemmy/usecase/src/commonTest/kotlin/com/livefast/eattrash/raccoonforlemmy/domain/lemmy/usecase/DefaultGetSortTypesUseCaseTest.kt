package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.usecase

import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SortType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils.SiteVersionDataSource
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DefaultGetSortTypesUseCaseTest {
    private val siteVersionDataSource: SiteVersionDataSource = mock()

    private val sut =
        DefaultGetSortTypesUseCase(
            siteVersionDataSource = siteVersionDataSource,
        )

    @Test
    fun `given version equal to threshold when get types for posts then results is as expected`() = runTest {
        everySuspend {
            siteVersionDataSource.isAtLeast(
                major = any(),
                minor = any(),
                patch = any(),
                otherInstance = any(),
            )
        } returns true

        val res = sut.getTypesForPosts()

        assertTrue(res.contains(SortType.Controversial))
        assertTrue(res.contains(SortType.Scaled))
        assertTrue(res.contains(SortType.Active))
        assertTrue(res.contains(SortType.Hot))
        assertTrue(res.contains(SortType.New))
        assertTrue(res.contains(SortType.Old))
        assertTrue(res.contains(SortType.MostComments))
        assertTrue(res.contains(SortType.NewComments))
        assertTrue(res.contains(SortType.Top.Generic))
    }

    @Test
    fun `given version greater than threshold when get types for posts then results is as expected`() = runTest {
        everySuspend {
            siteVersionDataSource.isAtLeast(
                major = any(),
                minor = any(),
                patch = any(),
                otherInstance = any(),
            )
        } returns true

        val res = sut.getTypesForPosts()

        assertTrue(res.contains(SortType.Controversial))
        assertTrue(res.contains(SortType.Scaled))
        assertTrue(res.contains(SortType.Active))
        assertTrue(res.contains(SortType.Hot))
        assertTrue(res.contains(SortType.New))
        assertTrue(res.contains(SortType.Old))
        assertTrue(res.contains(SortType.MostComments))
        assertTrue(res.contains(SortType.NewComments))
        assertTrue(res.contains(SortType.Top.Generic))
    }

    @Test
    fun `given version less than threshold when get types for posts then results is as expected`() = runTest {
        everySuspend {
            siteVersionDataSource.isAtLeast(
                major = any(),
                minor = any(),
                patch = any(),
                otherInstance = any(),
            )
        } returns false

        val res = sut.getTypesForPosts()

        assertFalse(res.contains(SortType.Controversial))
        assertFalse(res.contains(SortType.Scaled))
        assertTrue(res.contains(SortType.Active))
        assertTrue(res.contains(SortType.Hot))
        assertTrue(res.contains(SortType.New))
        assertTrue(res.contains(SortType.Old))
        assertTrue(res.contains(SortType.MostComments))
        assertTrue(res.contains(SortType.NewComments))
        assertTrue(res.contains(SortType.Top.Generic))
    }

    @Test
    fun `given version greater than threshold when get types for comments then results is as expected`() = runTest {
        everySuspend {
            siteVersionDataSource.isAtLeast(
                major = any(),
                minor = any(),
                patch = any(),
                otherInstance = any(),
            )
        } returns true

        val res = sut.getTypesForComments()

        assertTrue(res.contains(SortType.Controversial))
        assertTrue(res.contains(SortType.Hot))
        assertTrue(res.contains(SortType.New))
        assertTrue(res.contains(SortType.Old))
        assertTrue(res.contains(SortType.Top.Generic))
    }

    @Test
    fun `given version less than threshold when get types for comments then results is as expected`() = runTest {
        everySuspend {
            siteVersionDataSource.isAtLeast(
                major = any(),
                minor = any(),
                patch = any(),
                otherInstance = any(),
            )
        } returns false

        val res = sut.getTypesForComments()

        assertFalse(res.contains(SortType.Controversial))
        assertTrue(res.contains(SortType.Hot))
        assertTrue(res.contains(SortType.New))
        assertTrue(res.contains(SortType.Old))
        assertTrue(res.contains(SortType.Top.Generic))
    }

    @Test
    fun `when get types for communities then results is as expected`() = runTest {
        val res = sut.getTypesForCommunities()

        assertTrue(res.contains(SortType.Active))
        assertTrue(res.contains(SortType.New))
        assertTrue(res.contains(SortType.MostComments))
    }

    @Test
    fun `when get types for saved items then results is as expected`() = runTest {
        val res = sut.getTypesForSavedItems()

        assertTrue(res.contains(SortType.Hot))
        assertTrue(res.contains(SortType.New))
        assertTrue(res.contains(SortType.Old))
    }
}
