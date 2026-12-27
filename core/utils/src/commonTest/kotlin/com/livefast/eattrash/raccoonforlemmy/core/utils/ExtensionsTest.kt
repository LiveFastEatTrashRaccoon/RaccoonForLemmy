package com.livefast.eattrash.raccoonforlemmy.core.utils

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ExtensionsTest {
    @Test
    fun `given small number when getPrettyNumber then returns plain value`() {
        assertEquals("500", 500.getPrettyNumber(millionLabel = "M", thousandLabel = "K"))
        assertEquals("1000", 1_000.getPrettyNumber(millionLabel = "M", thousandLabel = "K"))
    }

    @Test
    fun `given thousands when getPrettyNumber then formats with thousand label`() {
        assertEquals("1.5K", 1_500.getPrettyNumber(millionLabel = "M", thousandLabel = "K"))
        assertEquals("2K", 2_000.getPrettyNumber(millionLabel = "M", thousandLabel = "K"))
    }

    @Test
    fun `given millions when getPrettyNumber then formats with million label`() {
        assertEquals("1.5M", 1_500_000.getPrettyNumber(millionLabel = "M", thousandLabel = "K"))
        assertEquals("2M", 2_000_000.getPrettyNumber(millionLabel = "M", thousandLabel = "K"))
    }

    @Test
    fun `given url when looksLikeAnImage then detects image extensions`() {
        assertTrue("https://example.org/pic.jpg".looksLikeAnImage)
        assertTrue("https://example.org/pic.jpeg".looksLikeAnImage)
        assertTrue("https://example.org/pic.png".looksLikeAnImage)
        assertTrue("https://example.org/pic.webp".looksLikeAnImage)
        assertTrue("https://example.org/pic.gif".looksLikeAnImage)
        assertFalse("https://example.org/video.mp4".looksLikeAnImage)
    }

    @Test
    fun `given url when looksLikeAVideo then detects video extensions`() {
        assertTrue("https://example.org/clip.mp4".looksLikeAVideo)
        assertTrue("https://example.org/clip.mov".looksLikeAVideo)
        assertTrue("https://example.org/clip.webm".looksLikeAVideo)
        assertTrue("https://example.org/clip.avi".looksLikeAVideo)
        assertFalse("https://example.org/pic.png".looksLikeAVideo)
    }

    @Test
    fun `given imgur url when normalizeImgurUrl then appends jpeg only when needed`() {
        assertEquals("https://i.imgur.com/abc123.jpeg", "https://i.imgur.com/abc123".normalizeImgurUrl())
        assertEquals("https://i.imgur.com/abc123.png", "https://i.imgur.com/abc123.png".normalizeImgurUrl())
        assertEquals("https://example.org/abc123", "https://example.org/abc123".normalizeImgurUrl())
    }

    @Test
    fun `given string when ellipsize then truncates with ellipsis when exceeding length`() {
        assertEquals("abcd…", "abcdef".ellipsize(length = 5))
        assertEquals("abc", "abc".ellipsize(length = 5))
        assertEquals("", (null as String?).ellipsize(length = 5))
        assertEquals("", "".ellipsize(length = 5))
        assertEquals("", "abcdef".ellipsize(length = 0))
    }

    @Test
    fun `given inbox type conversions when invoked then maps unread only correctly`() {
        assertTrue(0.toInboxUnreadOnly())
        assertFalse(1.toInboxUnreadOnly())
        assertEquals(0, true.toInboxDefaultType())
        assertEquals(1, false.toInboxDefaultType())
    }
}
