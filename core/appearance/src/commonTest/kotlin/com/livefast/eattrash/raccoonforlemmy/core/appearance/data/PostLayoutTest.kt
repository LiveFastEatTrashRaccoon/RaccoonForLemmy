package com.livefast.eattrash.raccoonforlemmy.core.appearance.data

import kotlin.test.Test
import kotlin.test.assertEquals

class PostLayoutTest {
    @Test
    fun `given PostLayout when toInt then returns expected integer`() {
        assertEquals(0, PostLayout.Card.toInt())
        assertEquals(1, PostLayout.Compact.toInt())
        assertEquals(2, PostLayout.Full.toInt())
    }

    @Test
    fun `given integer when toPostLayout then returns expected layout`() {
        assertEquals(PostLayout.Card, 0.toPostLayout())
        assertEquals(PostLayout.Compact, 1.toPostLayout())
        assertEquals(PostLayout.Full, 2.toPostLayout())
        assertEquals(PostLayout.Card, (-1).toPostLayout())
        assertEquals(PostLayout.Card, 99.toPostLayout())
    }

    @Test
    fun `given all layouts when round trip via toInt then preserves value`() {
        val values = listOf(PostLayout.Card, PostLayout.Compact, PostLayout.Full)

        values.forEach { layout ->
            assertEquals(layout, layout.toInt().toPostLayout())
        }
    }
}
