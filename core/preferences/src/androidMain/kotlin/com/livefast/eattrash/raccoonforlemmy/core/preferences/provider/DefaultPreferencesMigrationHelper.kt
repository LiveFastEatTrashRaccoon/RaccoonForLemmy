package com.livefast.eattrash.raccoonforlemmy.core.preferences.provider

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import com.livefast.eattrash.raccoonforlemmy.core.preferences.encryption.EncryptionHelper
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import java.io.File

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultPreferencesMigrationHelper(private val context: Context) : PreferencesMigrationHelper {
    override fun migrateIfNeeded(target: SharedPreferences, encryptionHelper: EncryptionHelper) {
        migrateIfNeeded(
            target = target,
            encryptionHelper = encryptionHelper,
            legacyExists = {
                File(context.dataDir, "shared_prefs/$LEGACY_PREFERENCES_NAME.xml").exists()
            },
            openLegacy = { openLegacyEncryptedPreferences() },
            deleteLegacy = {
                context.deleteSharedPreferences(LEGACY_PREFERENCES_NAME)
            },
        )
    }

    @Suppress("DEPRECATION")
    private fun openLegacyEncryptedPreferences(): SharedPreferences {
        val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)
        return EncryptedSharedPreferences.create(
            LEGACY_PREFERENCES_NAME,
            masterKeyAlias,
            context,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    companion object {
        internal const val LEGACY_PREFERENCES_NAME = "secret_shared_prefs"

        @SuppressLint("UseKtx")
        internal fun migrateIfNeeded(
            target: SharedPreferences,
            encryptionHelper: EncryptionHelper,
            legacyExists: () -> Boolean,
            openLegacy: () -> SharedPreferences,
            deleteLegacy: () -> Unit,
        ) {
            if (!legacyExists()) {
                return
            }
            try {
                val legacy = openLegacy()
                val entries = legacy.all
                if (entries.isEmpty()) {
                    deleteLegacy()
                    return
                }

                val editor = target.edit()
                for ((key, value) in entries) {
                    if (!target.contains(key) && !copyEntry(editor, key, value, encryptionHelper)) {
                        return
                    }
                }

                if (editor.commit()) {
                    deleteLegacy()
                }
            } catch (_: Throwable) {
                // Keep legacy preferences untouched on failure so no data is lost
            }
        }

        private fun copyEntry(
            editor: SharedPreferences.Editor,
            key: String,
            value: Any?,
            encryptionHelper: EncryptionHelper,
        ): Boolean {
            when (value) {
                is String -> {
                    val encryptedBytes = encryptionHelper.encrypt(value)
                    val encoded =
                        encryptedBytes?.takeIf { it.isNotEmpty() }?.let { encryptionHelper.encodeToString(it) }
                    if (encoded.isNullOrEmpty()) {
                        return false
                    }
                    editor.putString(key, encoded)
                }

                is Boolean -> editor.putBoolean(key, value)

                is Int -> editor.putInt(key, value)

                is Long -> editor.putLong(key, value)

                is Float -> editor.putFloat(key, value)

                is Set<*> -> {
                    val stringSet = value.filterIsInstance<String>().toSet()
                    editor.putStringSet(key, stringSet)
                }
            }
            return true
        }
    }
}
