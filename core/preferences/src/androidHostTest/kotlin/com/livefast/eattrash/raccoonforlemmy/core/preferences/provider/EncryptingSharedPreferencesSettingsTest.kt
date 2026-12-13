package com.livefast.eattrash.raccoonforlemmy.core.preferences.provider

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EncryptingSharedPreferencesSettingsTest {
    private val preferences = InMemorySharedPreferences()
    private val encryptionHelper = FakeAesEncryptionHelper()
    private val sut =
        EncryptingSharedPreferencesSettings(
            preferences = preferences,
            encryptionHelper = encryptionHelper,
        )

    @Test
    fun `given String when put String then stored value is encrypted in underlying preferences`() {
        val key = "database_key"
        val value = "super_secret_database_passphrase"

        sut.putString(key, value)

        val raw = preferences.getString(key, null)
        assertNotEquals(value, raw)
        assertTrue(!raw.isNullOrEmpty())
    }

    @Test
    fun `given key exists when get String then result is decrypted`() {
        val key = "key"
        val expectedValue = "test value with unicode: àèìòù"
        sut.putString(key, expectedValue)

        val res = sut.getString(key, "default")

        assertEquals(expectedValue, res)
    }

    @Test
    fun `given empty String saved when get String then result is empty String not default`() {
        val key = "empty_key"
        sut.putString(key, "")

        val res = sut.getString(key, "default")

        assertEquals("", res)
    }

    @Test
    fun `given key does not exist when get String then result is default`() {
        val res = sut.getString("missing", "default")

        assertEquals("default", res)
    }

    @Test
    fun `given key exists when get String or null then result is decrypted`() {
        val key = "key"
        val expectedValue = "test"
        sut.putString(key, expectedValue)

        val res = sut.getStringOrNull(key)

        assertEquals(expectedValue, res)
    }

    @Test
    fun `given key does not exist when get String or null then result is null`() {
        val res = sut.getStringOrNull("missing")

        assertNull(res)
    }

    @Test
    fun `given corrupted ciphertext when get String then returns default and null`() {
        preferences.edit().putString("corrupted", "not-valid-base64!!!").commit()

        assertEquals("fallback", sut.getString("corrupted", "fallback"))
        assertNull(sut.getStringOrNull("corrupted"))
    }

    @Test
    fun `when put and get primitives then values round trip`() {
        sut.putBoolean("bool", true)
        sut.putInt("int", 42)
        sut.putLong("long", 1234567890123L)
        sut.putFloat("float", 3.5f)
        sut.putDouble("double", 2.718281828)

        assertTrue(sut.getBoolean("bool", false))
        assertEquals(42, sut.getInt("int", 0))
        assertEquals(1234567890123L, sut.getLong("long", 0L))
        assertEquals(3.5f, sut.getFloat("float", 0f))
        assertEquals(2.718281828, sut.getDouble("double", 0.0))
        assertEquals(5, sut.size)
        assertTrue(sut.hasKey("bool"))

        sut.remove("bool")
        assertFalse(sut.hasKey("bool"))

        sut.clear()
        assertEquals(0, sut.size)
    }

    @Test
    fun `given String listener when value changes then receives decrypted value until deactivated`() {
        val observed = mutableListOf<String>()
        val listener = sut.addStringListener("secret", "default") { observed.add(it) }

        sut.putString("secret", "first")
        sut.putString("secret", "second")
        listener.deactivate()
        sut.putString("secret", "third")

        assertEquals(listOf("first", "second"), observed)
    }

    @Test
    fun `given stored type mismatch when get typed then returns default or null instead of throwing`() {
        sut.putLong("long_key", 1000L)
        sut.putBoolean("bool_key", true)
        sut.putInt("int_key", 7)

        assertEquals(42, sut.getInt("long_key", 42))
        assertNull(sut.getIntOrNull("long_key"))
        assertEquals(1, sut.getInt("bool_key", 1))
        assertNull(sut.getIntOrNull("bool_key"))
        assertEquals(5L, sut.getLong("bool_key", 5L))
        assertNull(sut.getLongOrNull("bool_key"))
        assertEquals(false, sut.getBoolean("int_key", false))
        assertNull(sut.getBooleanOrNull("int_key"))
        assertEquals(1.5f, sut.getFloat("long_key", 1.5f))
        assertNull(sut.getFloatOrNull("long_key"))
        assertEquals(2.5, sut.getDouble("int_key", 2.5))
        assertNull(sut.getDoubleOrNull("int_key"))
        assertEquals("fallback", sut.getString("int_key", "fallback"))
        assertNull(sut.getStringOrNull("int_key"))
    }
}
