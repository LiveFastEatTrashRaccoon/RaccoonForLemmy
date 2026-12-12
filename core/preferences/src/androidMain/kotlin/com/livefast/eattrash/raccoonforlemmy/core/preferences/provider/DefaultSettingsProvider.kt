package com.livefast.eattrash.raccoonforlemmy.core.preferences.provider

import android.content.Context
import com.livefast.eattrash.raccoonforlemmy.core.preferences.encryption.EncryptionHelper
import com.russhwolf.settings.Settings
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultSettingsProvider(
    private val context: Context,
    private val encryptionHelper: EncryptionHelper,
    private val migrationHelper: PreferencesMigrationHelper,
) : SettingsProvider {
    override fun provide(): Settings {
        val preferences = context.getSharedPreferences(DEFAULT_NAME, Context.MODE_PRIVATE)
        migrationHelper.migrateIfNeeded(
            target = preferences,
            encryptionHelper = encryptionHelper,
        )
        return EncryptingSharedPreferencesSettings(
            preferences = preferences,
            encryptionHelper = encryptionHelper,
        )
    }

    companion object {
        internal const val DEFAULT_NAME = "shared_prefs"
    }
}
