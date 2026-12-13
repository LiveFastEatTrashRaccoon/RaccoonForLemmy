package com.livefast.eattrash.raccoonforlemmy.core.preferences.provider

import com.livefast.eattrash.raccoonforlemmy.core.preferences.encryption.EncryptionHelper
import com.russhwolf.settings.NSUserDefaultsSettings
import com.russhwolf.settings.Settings
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import platform.Foundation.NSUserDefaults

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultSettingsProvider(
    private val encryptionHelper: EncryptionHelper,
    private val migrationHelper: PreferencesMigrationHelper,
) : SettingsProvider {
    override fun provide(): Settings {
        val settings =
            EncryptingSettings(
                settings = NSUserDefaultsSettings(delegate = NSUserDefaults(suiteName = DEFAULT_NAME)),
                encryptionHelper = encryptionHelper,
            )
        migrationHelper.migrateIfNeeded(target = settings)
        return settings
    }

    companion object {
        internal const val DEFAULT_NAME = "shared_prefs"
    }
}
