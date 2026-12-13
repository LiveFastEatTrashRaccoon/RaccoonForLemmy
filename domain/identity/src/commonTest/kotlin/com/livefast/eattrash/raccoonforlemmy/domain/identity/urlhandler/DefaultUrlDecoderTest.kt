package com.livefast.eattrash.raccoonforlemmy.domain.identity.urlhandler

import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DefaultUrlDecoderTest {
    private val sut = DefaultUrlDecoder()

    @Test
    fun `given valid URL when get post then result is as expected`() {
        val (post, instance) = sut.getPost("https://$HOST/post/1")

        assertEquals(PostModel(id = 1), post)
        assertEquals(HOST, instance)
    }

    @Test
    fun `given invalid URL when get post then result is as expected`() {
        val (post, _) = sut.getPost("https://$HOST")

        assertNull(post)
    }

    @Test
    fun `given valid URL when get user then result is as expected`() {
        val res = sut.getUser("https://$HOST/u/test")

        assertEquals(UserModel(name = "test", host = HOST), res)
    }

    @Test
    fun `given internal reference when get user then result is as expected`() {
        val res = sut.getUser("@test@$HOST")

        assertEquals(UserModel(name = "test", host = HOST), res)
    }

    @Test
    fun `given invalid URL when get user then result is as expected`() {
        val res = sut.getUser("https://$HOST")

        assertNull(res)
    }

    @Test
    fun `given valid URL when get community then result is as expected`() {
        val res = sut.getCommunity("https://$HOST/c/test")

        assertEquals(CommunityModel(name = "test", host = HOST), res)
    }

    @Test
    fun `given internal reference when get community then result is as expected`() {
        val res = sut.getCommunity("!test@$HOST")

        assertEquals(CommunityModel(name = "test", host = HOST), res)
    }

    @Test
    fun `given invalid URL when get community then result is as expected`() {
        val res = sut.getCommunity("https://$HOST")

        assertNull(res)
    }

    companion object {
        private const val HOST = "example.com"
    }
}
