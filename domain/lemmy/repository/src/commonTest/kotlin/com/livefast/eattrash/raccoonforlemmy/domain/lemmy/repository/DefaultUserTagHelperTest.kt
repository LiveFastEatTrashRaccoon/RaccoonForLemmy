package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository

import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.AccountModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.UserTagModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.UserTagRepository
import com.livefast.eattrash.raccoonforlemmy.core.utils.cache.LruCache
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.readableHandle
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifyNoMoreCalls
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class DefaultUserTagHelperTest {
    private val accountRepository = mock<AccountRepository>()
    private val userTagRepository = mock<UserTagRepository>()
    private val cache = LruCache.factory<String, List<UserTagModel>>(capacity = 10)
    private val sut =
        DefaultUserTagHelper(
            accountRepository = accountRepository,
            userTagRepository = userTagRepository,
            cache = cache,
        )

    @Test
    fun `give no active account and cache miss when get then result is as expected`() = runTest {
        everySuspend { accountRepository.getActive() } returns null
        val user = UserModel(id = 1L, name = "user", host = "host")

        val res =
            with(sut) {
                user.withTags()
            }

        assertEquals(user, res)
        verifySuspend {
            accountRepository.getActive()
        }
        verifyNoMoreCalls(userTagRepository)
    }

    @Test
    fun `given cache miss when get then result is as expected`() = runTest {
        val tagName = "test"
        val accountId = 2L
        everySuspend {
            userTagRepository.getTags(any(), any())
        } returns listOf(UserTagModel(id = 1, name = tagName))
        everySuspend {
            accountRepository.getActive()
        } returns
            AccountModel(
                id = accountId,
                username = "",
                instance = "",
                jwt = "",
                active = true,
            )
        val user = UserModel(id = 1L, name = "user", host = "host")

        val res =
            with(sut) {
                user.withTags()
            }

        assertNotNull(res)
        assertEquals(1, res.tags.size)
        assertEquals(UserTagModel(name = tagName, color = null), res.tags.first())
        assertEquals(listOf(UserTagModel(id = 1, name = tagName)), cache.get(user.readableHandle))

        verifySuspend {
            accountRepository.getActive()
            userTagRepository.getTags(username = user.readableHandle, accountId = accountId)
        }
    }

    @Test
    fun `given cache hit when get then result is as expected`() = runTest {
        val tagName = "test"
        val user = UserModel(id = 1L, name = "user", host = "host")
        cache.put(user.readableHandle, listOf(UserTagModel(id = 1, name = tagName)))

        val res =
            with(sut) {
                user.withTags()
            }

        assertNotNull(res)
        assertEquals(1, res.tags.size)
        assertEquals(UserTagModel(name = tagName, color = null), res.tags.first())

        verifyNoMoreCalls(accountRepository, userTagRepository)
    }

    @Test
    fun `when clear then interactions are as expected`() = runTest {
        cache.put("user@host", listOf(UserTagModel(id = 1, name = "test")))

        sut.clear()

        assertNull(cache.get("user@host"))
    }
}
