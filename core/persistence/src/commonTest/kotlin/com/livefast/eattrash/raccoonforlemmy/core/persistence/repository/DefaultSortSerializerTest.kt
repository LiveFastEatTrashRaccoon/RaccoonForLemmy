package com.livefast.eattrash.raccoonforlemmy.core.persistence.repository

import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultSortSerializerTest {
    private val sut = DefaultSortSerializer()

    @Test
    fun `given empty when serialize map then result is as expected`() {
        val map = emptyMap<String, Int>()

        val res = sut.serializeMap(map)

        assertEquals(emptyList(), res)
    }

    @Test
    fun `when serialize map then result is as expected`() {
        val map = mapOf("key" to 1)

        val res = sut.serializeMap(map)

        assertEquals(listOf("key:1"), res)
    }

    @Test
    fun `given empty when deserialize map then result is as expected`() {
        val list = emptyList<String>()

        val res = sut.deserializeMap(list)

        assertEquals(emptyMap(), res)
    }

    @Test
    fun `when deserialize map then result is as expected`() {
        val list = listOf("key:1")

        val res = sut.deserializeMap(list)

        assertEquals(mapOf("key" to 1), res)
    }
}
