package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data

import kotlin.test.Test
import kotlin.test.assertEquals

class SearchResultListExtensionsTest {
    private val postResult = SearchResult.Post(PostModel(id = 1L, title = "post 1"))
    private val commentResult = SearchResult.Comment(CommentModel(id = 1L, text = "comment 1"))
    private val communityResult = SearchResult.Community(CommunityModel(id = 1L, name = "community1"))
    private val userResult = SearchResult.User(UserModel(id = 1L, name = "user1"))

    @Test
    fun `given search result post when updateMatchingPost then only matching post is updated`() {
        val list: List<SearchResult> = listOf(postResult, commentResult, communityResult, userResult)

        val result = list.updateMatchingPost(1L) { it.copy(title = "updated") }

        assertEquals("updated", (result[0] as SearchResult.Post).model.title)
        assertEquals(commentResult, result[1])
        assertEquals(communityResult, result[2])
        assertEquals(userResult, result[3])
    }

    @Test
    fun `given search result post when removeMatchingPost then only matching post is removed`() {
        val list: List<SearchResult> = listOf(postResult, commentResult, communityResult, userResult)

        val result = list.removeMatchingPost(1L)

        assertEquals(listOf(commentResult, communityResult, userResult), result)
    }

    @Test
    fun `given search result comment when updateMatchingComment then only matching comment is updated`() {
        val list: List<SearchResult> = listOf(postResult, commentResult, communityResult, userResult)

        val result = list.updateMatchingComment(1L) { it.copy(text = "updated") }

        assertEquals(postResult, result[0])
        assertEquals("updated", (result[1] as SearchResult.Comment).model.text)
        assertEquals(communityResult, result[2])
        assertEquals(userResult, result[3])
    }

    @Test
    fun `given search result comment when removeMatchingComment then only matching comment is removed`() {
        val list: List<SearchResult> = listOf(postResult, commentResult, communityResult, userResult)

        val result = list.removeMatchingComment(1L)

        assertEquals(listOf(postResult, communityResult, userResult), result)
    }

    @Test
    fun `given search result community when updateMatchingCommunity then only matching community is updated`() {
        val list: List<SearchResult> = listOf(postResult, commentResult, communityResult, userResult)

        val result = list.updateMatchingCommunity(1L) { it.copy(subscribed = true) }

        assertEquals(postResult, result[0])
        assertEquals(commentResult, result[1])
        assertEquals(true, (result[2] as SearchResult.Community).model.subscribed)
        assertEquals(userResult, result[3])
    }

    @Test
    fun `given search result community when removeMatchingCommunity then only matching community is removed`() {
        val list: List<SearchResult> = listOf(postResult, commentResult, communityResult, userResult)

        val result = list.removeMatchingCommunity(1L)

        assertEquals(listOf(postResult, commentResult, userResult), result)
    }
}
