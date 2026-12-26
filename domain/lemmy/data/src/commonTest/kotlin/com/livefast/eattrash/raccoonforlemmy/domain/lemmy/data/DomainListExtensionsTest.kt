package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data

import kotlin.test.Test
import kotlin.test.assertEquals

class DomainListExtensionsTest {
    private val post1 = PostModel(id = 1L, title = "post 1")
    private val post2 = PostModel(id = 2L, title = "post 2")
    private val comment1 = CommentModel(id = 1L, text = "comment 1")
    private val comment2 = CommentModel(id = 2L, text = "comment 2")
    private val community1 = CommunityModel(id = 1L, name = "community1")
    private val community2 = CommunityModel(id = 2L, name = "community2")
    private val mention1 =
        PersonMentionModel(
            id = 1L,
            post = post1,
            creator = UserModel(id = 1L),
            comment = comment1,
            community = community1,
            read = false,
        )
    private val mention2 =
        PersonMentionModel(
            id = 2L,
            post = post2,
            creator = UserModel(id = 2L),
            comment = comment2,
            community = community2,
            read = false,
        )

    @Test
    fun `given matching post id when updateMatching then post is updated`() {
        val list = listOf(post1, post2)

        val result = list.updateMatching(1L) { it.copy(title = "updated") }

        assertEquals("updated", result.first { it.id == 1L }.title)
        assertEquals("post 2", result.first { it.id == 2L }.title)
    }

    @Test
    fun `given no matching post id when updateMatching then list is unchanged`() {
        val list = listOf(post1, post2)

        val result = list.updateMatching(99L) { it.copy(title = "updated") }

        assertEquals(list, result)
    }

    @Test
    fun `given matching post id when removeMatching then post is removed`() {
        val list = listOf(post1, post2)

        val result = list.removeMatching(1L)

        assertEquals(listOf(post2), result)
    }

    @Test
    fun `given no matching post id when removeMatching then list is unchanged`() {
        val list = listOf(post1, post2)

        val result = list.removeMatching(99L)

        assertEquals(list, result)
    }

    @Test
    fun `given matching comment id when updateMatching then comment is updated`() {
        val list = listOf(comment1, comment2)

        val result = list.updateMatching(1L) { it.copy(text = "updated") }

        assertEquals("updated", result.first { it.id == 1L }.text)
        assertEquals("comment 2", result.first { it.id == 2L }.text)
    }

    @Test
    fun `given no matching comment id when updateMatching then list is unchanged`() {
        val list = listOf(comment1, comment2)

        val result = list.updateMatching(99L) { it.copy(text = "updated") }

        assertEquals(list, result)
    }

    @Test
    fun `given matching comment id when removeMatching then comment is removed`() {
        val list = listOf(comment1, comment2)

        val result = list.removeMatching(1L)

        assertEquals(listOf(comment2), result)
    }

    @Test
    fun `given matching community id when updateMatching then community is updated`() {
        val list = listOf(community1, community2)

        val result = list.updateMatching(1L) { it.copy(favorite = true) }

        assertEquals(true, result.first { it.id == 1L }.favorite)
        assertEquals(false, result.first { it.id == 2L }.favorite)
    }

    @Test
    fun `given matching community id when removeMatching then community is removed`() {
        val list = listOf(community1, community2)

        val result = list.removeMatching(1L)

        assertEquals(listOf(community2), result)
    }

    @Test
    fun `given matching mention id when updateMatching then mention is updated`() {
        val list = listOf(mention1, mention2)

        val result = list.updateMatching(1L) { it.copy(read = true) }

        assertEquals(true, result.first { it.id == 1L }.read)
        assertEquals(false, result.first { it.id == 2L }.read)
    }

    @Test
    fun `given matching mention id when removeMatching then mention is removed`() {
        val list = listOf(mention1, mention2)

        val result = list.removeMatching(1L)

        assertEquals(listOf(mention2), result)
    }
}
