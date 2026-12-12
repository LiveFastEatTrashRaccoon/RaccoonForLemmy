package com.livefast.eattrash.raccoonforlemmy.core.preferences.provider

import io.mockk.mockk
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class DefaultPreferencesMigrationHelperTest {
    private val sut = DefaultPreferencesMigrationHelper(context = mockk(relaxed = true))

    @Test
    fun givenLegacyDoesNotExist_whenMigrateIfNeeded_thenSkipsOpeningAndDeletingLegacy() {
        val target = InMemorySharedPreferences()
        val encryptionHelper = FakeAesEncryptionHelper()
        var opened = false
        var deleted = false

        sut.migrateIfNeeded(
            target = target,
            encryptionHelper = encryptionHelper,
            legacyExists = { false },
            openLegacy = {
                opened = true
                InMemorySharedPreferences()
            },
            deleteLegacy = {
                deleted = true
            },
        )

        assertFalse(opened)
        assertFalse(deleted)
        assertTrue(target.all.isEmpty())
    }

    @Test
    fun givenLegacyWithDatabaseKeyAndAllTypes_whenMigrateIfNeeded_thenPreservesAllValuesEncryptedAndDeletesLegacy() {
        val databaseKey = "VGhpcyBpcyBhIDY0LWJ5dGUgU1FMQ2lwaGVyIGtleSBmb3IgdGVzdGluZyE="
        val doubleValue = 1.61803398875
        val legacy =
            InMemorySharedPreferences(
                initialValues =
                mapOf(
                    "database_key" to databaseKey,
                    "custom_instance" to "lemmy.world",
                    "empty_string" to "",
                    "dark_mode" to true,
                    "theme_id" to 3,
                    "last_sync" to 9876543210L,
                    "double_as_long_bits" to doubleValue.toRawBits(),
                    "font_scale" to 1.25f,
                    "string_set" to setOf("a", "b"),
                ),
            )
        val target = InMemorySharedPreferences()
        val encryptionHelper = FakeAesEncryptionHelper()
        var deleted = false

        sut.migrateIfNeeded(
            target = target,
            encryptionHelper = encryptionHelper,
            legacyExists = { true },
            openLegacy = { legacy },
            deleteLegacy = {
                deleted = true
            },
        )

        assertTrue(deleted)
        // Raw string values in target SharedPreferences must be encrypted
        assertNotEquals(databaseKey, target.getString("database_key", null))
        assertNotEquals("lemmy.world", target.getString("custom_instance", null))

        // Reading via EncryptingSharedPreferencesSettings must return the exact original values
        val settings =
            EncryptingSharedPreferencesSettings(
                preferences = target,
                encryptionHelper = encryptionHelper,
            )
        assertEquals(databaseKey, settings.getString("database_key", ""))
        assertEquals("lemmy.world", settings.getString("custom_instance", ""))
        assertEquals("", settings.getString("empty_string", "fallback"))
        assertTrue(settings.getBoolean("dark_mode", false))
        assertEquals(3, settings.getInt("theme_id", 0))
        assertEquals(9876543210L, settings.getLong("last_sync", 0L))
        assertEquals(doubleValue, settings.getDouble("double_as_long_bits", 0.0))
        assertEquals(1.25f, settings.getFloat("font_scale", 0f))
        assertEquals(setOf("a", "b"), target.getStringSet("string_set", null)?.toSet())
    }

    @Test
    fun givenEmptyLegacy_whenMigrateIfNeeded_thenDeletesLegacyAndLeavesTargetEmpty() {
        val target = InMemorySharedPreferences()
        val encryptionHelper = FakeAesEncryptionHelper()
        var deleted = false

        sut.migrateIfNeeded(
            target = target,
            encryptionHelper = encryptionHelper,
            legacyExists = { true },
            openLegacy = { InMemorySharedPreferences() },
            deleteLegacy = {
                deleted = true
            },
        )

        assertTrue(deleted)
        assertTrue(target.all.isEmpty())
    }

    @Test
    fun givenKeyAlreadyInTarget_whenMigrateIfNeeded_thenDoesNotOverwriteExistingTargetValue() {
        val encryptionHelper = FakeAesEncryptionHelper()
        val target = InMemorySharedPreferences()
        val targetSettings =
            EncryptingSharedPreferencesSettings(
                preferences = target,
                encryptionHelper = encryptionHelper,
            )
        targetSettings.putString("database_key", "newer_key")
        targetSettings.putInt("theme_id", 99)

        val legacy =
            InMemorySharedPreferences(
                initialValues =
                mapOf(
                    "database_key" to "older_key",
                    "theme_id" to 1,
                    "only_in_legacy" to "migrated_value",
                ),
            )
        var deleted = false

        sut.migrateIfNeeded(
            target = target,
            encryptionHelper = encryptionHelper,
            legacyExists = { true },
            openLegacy = { legacy },
            deleteLegacy = {
                deleted = true
            },
        )

        assertTrue(deleted)
        assertEquals("newer_key", targetSettings.getString("database_key", ""))
        assertEquals(99, targetSettings.getInt("theme_id", 0))
        assertEquals("migrated_value", targetSettings.getString("only_in_legacy", ""))
    }

    @Test
    fun givenEncryptionFailure_whenMigrateIfNeeded_thenAbortsWithoutCommittingOrDeletingLegacy() {
        val legacy =
            InMemorySharedPreferences(
                initialValues =
                mapOf(
                    "dark_mode" to true,
                    "database_key" to "precious_key",
                ),
            )
        val target = InMemorySharedPreferences()
        val failingEncryptionHelper = FakeAesEncryptionHelper(failEncrypt = true)
        var deleted = false

        sut.migrateIfNeeded(
            target = target,
            encryptionHelper = failingEncryptionHelper,
            legacyExists = { true },
            openLegacy = { legacy },
            deleteLegacy = {
                deleted = true
            },
        )

        assertFalse(deleted)
        assertTrue(target.all.isEmpty())
    }

    @Test
    fun givenCommitFailure_whenMigrateIfNeeded_thenDoesNotDeleteLegacy() {
        val legacy =
            InMemorySharedPreferences(
                initialValues = mapOf("database_key" to "precious_key"),
            )
        val target = InMemorySharedPreferences(commitResult = false)
        val encryptionHelper = FakeAesEncryptionHelper()
        var deleted = false

        sut.migrateIfNeeded(
            target = target,
            encryptionHelper = encryptionHelper,
            legacyExists = { true },
            openLegacy = { legacy },
            deleteLegacy = {
                deleted = true
            },
        )

        assertFalse(deleted)
    }

    @Test
    fun givenLegacyOpenThrows_whenMigrateIfNeeded_thenDoesNotCrashOrDeleteLegacy() {
        val target = InMemorySharedPreferences()
        val encryptionHelper = FakeAesEncryptionHelper()
        var deleted = false

        sut.migrateIfNeeded(
            target = target,
            encryptionHelper = encryptionHelper,
            legacyExists = { true },
            openLegacy = { error("Corrupted keystore") },
            deleteLegacy = {
                deleted = true
            },
        )

        assertFalse(deleted)
        assertTrue(target.all.isEmpty())
    }
}
