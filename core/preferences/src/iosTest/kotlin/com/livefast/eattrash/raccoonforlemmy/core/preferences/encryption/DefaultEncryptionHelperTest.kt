package com.livefast.eattrash.raccoonforlemmy.core.preferences.encryption

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull

class DefaultEncryptionHelperTest {
    private val sut = DefaultEncryptionHelper()

    @Test
    fun `given String when encrypted and decrypted then returns original value`() {
        val originalText = "Sample text"

        val encryptedData = sut.encrypt(originalText)
        assertNotNull(encryptedData)
        assertNotEquals(originalText, encryptedData.decodeToString())

        val decryptedText = sut.decrypt(encryptedData)
        assertNotNull(decryptedText)
        assertEquals(originalText, decryptedText)
    }

    @Test
    fun `given empty String when encrypted and decrypted then returns empty String`() {
        val encryptedData = sut.encrypt("")
        assertNotNull(encryptedData)

        val decryptedText = sut.decrypt(encryptedData)
        assertEquals("", decryptedText)
    }

    @Test
    fun `given String encrypted with another instance when decrypted then returns original value`() {
        val otherInstance = DefaultEncryptionHelper()
        val originalText = "Sample text"
        val encryptedData = otherInstance.encrypt(originalText)
        assertNotNull(encryptedData)

        val decryptedText = sut.decrypt(encryptedData)

        assertNotNull(decryptedText)
        assertEquals(originalText, decryptedText)
    }

    @Test
    fun `given byte array when encoded and decoded then returns original values`() {
        val originalBytes = "Sample text".encodeToByteArray()

        val encodedString = sut.encodeToString(originalBytes)
        val decodedBytes = sut.decodeFromString(encodedString)

        assertEquals(originalBytes.toList(), decodedBytes.toList())
    }
}
