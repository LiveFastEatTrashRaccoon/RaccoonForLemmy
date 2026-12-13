package com.livefast.eattrash.raccoonforlemmy.core.persistence.repository

import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultLongToLongMapSerializerTest {
    private val sut = DefaultLongToLongMapSerializer()

    @Test
    fun `given empty when serialize map then result is as expected`() {
        val map = emptyMap<Long, Long>()

        val res = sut.serializeMap(map)

        assertEquals(emptyList(), res)
    }

    @Test
    fun `when serialize map then result is as expected`() {
        val map = mapOf(1L to 2L)

        val res = sut.serializeMap(map)

        assertEquals(listOf("1:2"), res)
    }

    @Test
    fun `given empty when deserialize map then result is as expected`() {
        val list = emptyList<String>()

        val res = sut.deserializeMap(list)

        assertEquals(emptyMap(), res)
    }

    @Test
    fun `when deserialize map then result is as expected`() {
        val list = listOf("1:2")

        val res = sut.deserializeMap(list)

        assertEquals(mapOf(1L to 2L), res)
    }
}
