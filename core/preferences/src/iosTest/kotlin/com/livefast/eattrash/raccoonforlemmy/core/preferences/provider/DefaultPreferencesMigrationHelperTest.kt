package com.livefast.eattrash.raccoonforlemmy.core.preferences.provider

import com.livefast.eattrash.raccoonforlemmy.core.preferences.encryption.DefaultEncryptionHelper
import com.russhwolf.settings.NSUserDefaultsSettings
import com.russhwolf.settings.Settings
import platform.Foundation.NSUserDefaults
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class DefaultPreferencesMigrationHelperTest {
    private val encryptionHelper = DefaultEncryptionHelper()
    private val targetUnderlying =
        NSUserDefaultsSettings(
            delegate = NSUserDefaults(suiteName = "test_target_migration_suite"),
        )
    private val target =
        EncryptingSettings(
            settings = targetUnderlying,
            encryptionHelper = encryptionHelper,
        )
    private val sut = DefaultPreferencesMigrationHelper()

    @BeforeTest
    fun setup() {
        targetUnderlying.clear()
    }

    @AfterTest
    fun teardown() {
        targetUnderlying.clear()
    }

    @Test
    fun `given legacy settings when migrate if needed then copies all types encrypts strings and clears legacy`() {
        val legacy =
            InMemorySettings().apply {
                putString("instance", "lemmy.world")
                putBoolean("dark_mode", true)
                putInt("theme_id", 2)
                putLong("last_sync", 9876543210L)
                putFloat("font_scale", 1.25f)
                putDouble("ratio", 1.61803398875)
            }

        sut.migrateIfNeeded(target = target, openLegacy = { legacy })

        assertTrue(legacy.keys.isEmpty())
        assertNotEquals("lemmy.world", targetUnderlying.getString("instance", ""))
        assertEquals("lemmy.world", target.getString("instance", ""))
        assertTrue(target.getBoolean("dark_mode", false))
        assertEquals(2, target.getInt("theme_id", 0))
        assertEquals(9876543210L, target.getLong("last_sync", 0L))
        assertEquals(1.25f, target.getFloat("font_scale", 0f))
        assertEquals(1.61803398875, target.getDouble("ratio", 0.0))
    }

    @Test
    fun `given key already present in target when migrate if needed then preserves target value`() {
        target.putString("instance", "new.instance")
        val legacy =
            InMemorySettings().apply {
                putString("instance", "old.instance")
                putString("other", "value")
            }

        sut.migrateIfNeeded(target = target, openLegacy = { legacy })

        assertTrue(legacy.keys.isEmpty())
        assertEquals("new.instance", target.getString("instance", ""))
        assertEquals("value", target.getString("other", ""))
    }

    @Test
    fun `given empty legacy when migrate if needed then does nothing`() {
        val legacy = InMemorySettings()

        sut.migrateIfNeeded(target = target, openLegacy = { legacy })

        assertFalse(target.hasKey("instance"))
    }

    @Test
    fun `given legacy open throws when migrate if needed then does not crash`() {
        sut.migrateIfNeeded(target = target, openLegacy = { error("Keychain unavailable") })

        assertFalse(target.hasKey("instance"))
    }
}

private class InMemorySettings : Settings {
    private val map = mutableMapOf<String, Any>()

    override val keys: Set<String>
        get() = map.keys.toSet()

    override val size: Int
        get() = map.size

    override fun clear() {
        map.clear()
    }

    override fun remove(key: String) {
        map.remove(key)
    }

    override fun hasKey(key: String): Boolean = map.containsKey(key)

    override fun putInt(key: String, value: Int) {
        map[key] = value
    }

    override fun getInt(key: String, defaultValue: Int): Int = map[key] as? Int ?: defaultValue

    override fun getIntOrNull(key: String): Int? = map[key] as? Int

    override fun putLong(key: String, value: Long) {
        map[key] = value
    }

    override fun getLong(key: String, defaultValue: Long): Long = map[key] as? Long ?: defaultValue

    override fun getLongOrNull(key: String): Long? = map[key] as? Long

    override fun putString(key: String, value: String) {
        map[key] = value
    }

    override fun getString(key: String, defaultValue: String): String = map[key] as? String ?: defaultValue

    override fun getStringOrNull(key: String): String? = map[key] as? String

    override fun putFloat(key: String, value: Float) {
        map[key] = value
    }

    override fun getFloat(key: String, defaultValue: Float): Float = map[key] as? Float ?: defaultValue

    override fun getFloatOrNull(key: String): Float? = map[key] as? Float

    override fun putDouble(key: String, value: Double) {
        map[key] = value
    }

    override fun getDouble(key: String, defaultValue: Double): Double = map[key] as? Double ?: defaultValue

    override fun getDoubleOrNull(key: String): Double? = map[key] as? Double

    override fun putBoolean(key: String, value: Boolean) {
        map[key] = value
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean = map[key] as? Boolean ?: defaultValue

    override fun getBooleanOrNull(key: String): Boolean? = map[key] as? Boolean
}
