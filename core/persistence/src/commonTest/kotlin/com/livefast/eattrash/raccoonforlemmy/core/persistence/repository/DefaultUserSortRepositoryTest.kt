package com.livefast.eattrash.raccoonforlemmy.core.persistence.repository

import com.livefast.eattrash.raccoonforlemmy.core.preferences.store.TemporaryKeyStore
import dev.mokkery.MockMode
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DefaultUserSortRepositoryTest {
    private val keyStore = mock<TemporaryKeyStore>(MockMode.autoUnit)
    private val serializer =
        mock<SortSerializer> {
            every { deserializeMap(any()) } calls { args ->
                args.arg<List<String>>(0)
                    .associate { s ->
                        val tokens = s.split(":").map { it.trim() }
                        tokens[0] to tokens[1].toInt()
                    }.toMutableMap()
            }
            every { serializeMap(any()) } calls { args ->
                args.arg<Map<String, Int>>(0)
                    .map { entry ->
                        "${entry.key}:${entry.value}"
                    }.toList()
            }
        }

    private val sut =
        DefaultUserSortRepository(
            keyStore = keyStore,
            serializer = serializer,
        )

    // region Posts
    @Test
    fun `given empty initial state when save for posts then value is stored`() = runTest {
        everySuspend { keyStore.get(KEY_POSTS, emptyList()) } returns emptyList()
        sut.saveForPosts(HANDLE, 1)

        verifySuspend {
            keyStore.save(KEY_POSTS, listOf("$HANDLE:1"))
        }
    }

    @Test
    fun `given user already existing when save for posts then value is stored`() = runTest {
        everySuspend {
            keyStore.get(
                KEY_POSTS,
                emptyList(),
            )
        } returns listOf("$HANDLE:0")

        sut.saveForPosts(HANDLE, 1)

        verifySuspend {
            keyStore.save(KEY_POSTS, listOf("$HANDLE:1"))
        }
    }

    @Test
    fun `given other user already existing when save for posts then both values are stored`() = runTest {
        everySuspend { keyStore.get(KEY_POSTS, emptyList()) } returns listOf("test@lemmy.world:1")

        sut.saveForPosts(HANDLE, 1)

        verifySuspend {
            keyStore.save(
                KEY_POSTS,
                listOf("test@lemmy.world:1", "$HANDLE:1"),
            )
        }
    }

    @Test
    fun `given empty initial state when get for posts then result is as expected`() = runTest {
        everySuspend { keyStore.get(KEY_POSTS, emptyList()) } returns emptyList()

        val res = sut.getForPosts(HANDLE)

        assertNull(res)
    }

    @Test
    fun `given user exists when get for posts then result is as expected`() = runTest {
        everySuspend {
            keyStore.get(
                KEY_POSTS,
                emptyList(),
            )
        } returns listOf("$HANDLE:2")

        val res = sut.getForPosts(HANDLE)

        assertEquals(2, res)
    }

    @Test
    fun `given user does not exist when get for posts then result is as expected`() = runTest {
        everySuspend { keyStore.get(KEY_POSTS, emptyList()) } returns listOf("test@lemmy.world:2")

        val res = sut.getForPosts(HANDLE)

        assertNull(res)
    }
    // endregion

    // region Comments
    @Test
    fun `given empty initial state when save for comments then value is stored`() = runTest {
        everySuspend { keyStore.get(KEY_COMMENTS, emptyList()) } returns emptyList()
        sut.saveForComments(HANDLE, 1)

        verifySuspend {
            keyStore.save(KEY_COMMENTS, listOf("$HANDLE:1"))
        }
    }

    @Test
    fun `given user already existing when save for comments then value is stored`() = runTest {
        everySuspend {
            keyStore.get(
                KEY_COMMENTS,
                emptyList(),
            )
        } returns listOf("$HANDLE:0")

        sut.saveForComments(HANDLE, 1)

        verifySuspend {
            keyStore.save(KEY_COMMENTS, listOf("$HANDLE:1"))
        }
    }

    @Test
    fun `given other user already existing when save for comments then both values are stored`() = runTest {
        everySuspend { keyStore.get(KEY_COMMENTS, emptyList()) } returns listOf("test@lemmy.world:1")

        sut.saveForComments(HANDLE, 1)

        verifySuspend {
            keyStore.save(
                KEY_COMMENTS,
                listOf("test@lemmy.world:1", "$HANDLE:1"),
            )
        }
    }

    @Test
    fun `given empty initial state when get for comments then result is as expected`() = runTest {
        everySuspend { keyStore.get(KEY_COMMENTS, emptyList()) } returns emptyList()

        val res = sut.getForComments(HANDLE)

        assertNull(res)
    }

    @Test
    fun `given user exists when get for comments then result is as expected`() = runTest {
        everySuspend {
            keyStore.get(
                KEY_COMMENTS,
                emptyList(),
            )
        } returns listOf("$HANDLE:2")

        val res = sut.getForComments(HANDLE)

        assertEquals(2, res)
    }

    @Test
    fun `given user does not exist when get for comments then result is as expected`() = runTest {
        everySuspend { keyStore.get(KEY_COMMENTS, emptyList()) } returns listOf("test@lemmy.world:2")

        val res = sut.getForComments(HANDLE)

        assertNull(res)
    }
    // endregion

    companion object {
        private const val KEY_POSTS = "userPostSort"
        private const val KEY_COMMENTS = "userCommentSort"
        private const val HANDLE = "testuser@lemmy.world"
    }
}
