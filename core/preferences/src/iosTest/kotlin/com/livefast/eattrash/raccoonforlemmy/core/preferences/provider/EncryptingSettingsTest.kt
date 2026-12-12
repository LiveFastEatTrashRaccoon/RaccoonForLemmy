package com.livefast.eattrash.raccoonforlemmy.core.preferences.provider

import com.livefast.eattrash.raccoonforlemmy.core.preferences.encryption.DefaultEncryptionHelper
import com.russhwolf.settings.NSUserDefaultsSettings
import platform.Foundation.NSUserDefaults
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EncryptingSettingsTest {
    private val encryptionHelper = DefaultEncryptionHelper()
    private val underlyingSettings =
        NSUserDefaultsSettings(
            delegate = NSUserDefaults(suiteName = "test_encrypting_settings_suite"),
        )
    private val sut =
        EncryptingSettings(
            settings = underlyingSettings,
            encryptionHelper = encryptionHelper,
        )

    @BeforeTest
    fun setup() {
        underlyingSettings.clear()
    }

    @AfterTest
    fun teardown() {
        underlyingSettings.clear()
    }

    @Test
    fun givenStringSetting_whenSaved_thenStoredEncryptedInUnderlyingSettings() {
        val key = "secret_key"
        val value = "my_secret_password"

        sut.putString(key, value)

        val rawInUnderlying = underlyingSettings.getString(key, "")
        assertNotEquals(value, rawInUnderlying)
        assertTrue(rawInUnderlying.isNotEmpty())
    }

    @Test
    fun givenStringSetting_whenRetrieved_thenProperlyDecrypted() {
        val key = "secret_key"
        val value = "my_secret_password"

        sut.putString(key, value)

        val retrieved = sut.getString(key, "")
        assertEquals(value, retrieved)
    }

    @Test
    fun givenEmptyString_whenSavedAndRetrieved_thenReturnsEmptyStringNotDefault() {
        val key = "empty_key"
        sut.putString(key, "")

        assertEquals("", sut.getString(key, "default"))
        assertEquals("", sut.getStringOrNull(key))
    }

    @Test
    fun givenMissingKey_whenGetStringOrNull_thenReturnsNull() {
        assertNull(sut.getStringOrNull("missing"))
        assertEquals("fallback", sut.getString("missing", "fallback"))
    }

    @Test
    fun givenBooleanSetting_whenSavedAndRetrieved_thenMatches() {
        val key = "bool_key"

        sut.putBoolean(key, value = true)
        assertTrue(sut.getBoolean(key, defaultValue = false))

        sut.putBoolean(key, value = false)
        assertFalse(sut.getBoolean(key, defaultValue = true))
    }

    @Test
    fun givenStringListener_whenValueChanges_thenReceivesDecryptedValue() {
        val key = "observed_key"
        var notifiedValue: String? = null

        val listener =
            sut.addStringListener(key, "") { newValue ->
                notifiedValue = newValue
            }

        sut.putString(key, "new_value")

        assertEquals("new_value", notifiedValue)
        listener.deactivate()
    }

    @Test
    fun givenBooleanListener_whenValueChanges_thenReceivesNewValue() {
        val key = "observed_bool"
        var notifiedValue: Boolean? = null

        val listener =
            sut.addBooleanListener(key, defaultValue = false) { newValue ->
                notifiedValue = newValue
            }

        sut.putBoolean(key, value = true)

        assertEquals(true, notifiedValue)
        listener.deactivate()
    }
}
