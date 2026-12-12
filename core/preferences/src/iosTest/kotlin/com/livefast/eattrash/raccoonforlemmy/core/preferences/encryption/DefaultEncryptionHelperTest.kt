package com.livefast.eattrash.raccoonforlemmy.core.preferences.encryption

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull

class DefaultEncryptionHelperTest {
    private val sut = DefaultEncryptionHelper()

    @Test
    fun givenString_whenEncryptedAndDecrypted_thenReturnsOriginalValue() {
        val originalText = "Sample text"

        val encryptedData = sut.encrypt(originalText)
        assertNotNull(encryptedData)
        assertNotEquals(originalText, encryptedData.decodeToString())

        val decryptedText = sut.decrypt(encryptedData)
        assertNotNull(decryptedText)
        assertEquals(originalText, decryptedText)
    }

    @Test
    fun givenEmptyString_whenEncryptedAndDecrypted_thenReturnsEmptyString() {
        val encryptedData = sut.encrypt("")
        assertNotNull(encryptedData)

        val decryptedText = sut.decrypt(encryptedData)
        assertEquals("", decryptedText)
    }

    @Test
    fun givenStringEncryptedWithAnotherInstance_whenDecrypted_thenReturnsOriginalValue() {
        val otherInstance = DefaultEncryptionHelper()
        val originalText = "Sample text"
        val encryptedData = otherInstance.encrypt(originalText)
        assertNotNull(encryptedData)

        val decryptedText = sut.decrypt(encryptedData)

        assertNotNull(decryptedText)
        assertEquals(originalText, decryptedText)
    }

    @Test
    fun givenByteArray_whenEncodedAndDecoded_thenReturnsOriginalValues() {
        val originalBytes = "Sample text".encodeToByteArray()

        val encodedString = sut.encodeToString(originalBytes)
        val decodedBytes = sut.decodeFromString(encodedString)

        assertEquals(originalBytes.toList(), decodedBytes.toList())
    }
}
