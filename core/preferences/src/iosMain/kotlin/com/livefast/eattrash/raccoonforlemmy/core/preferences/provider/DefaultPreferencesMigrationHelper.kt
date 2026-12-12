package com.livefast.eattrash.raccoonforlemmy.core.preferences.provider

import com.russhwolf.settings.ExperimentalSettingsImplementation
import com.russhwolf.settings.KeychainSettings
import com.russhwolf.settings.Settings
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultPreferencesMigrationHelper : PreferencesMigrationHelper {
    @OptIn(ExperimentalSettingsImplementation::class)
    override fun migrateIfNeeded(target: Settings) {
        migrateIfNeeded(
            target = target,
            openLegacy = { KeychainSettings(service = LEGACY_PREFERENCES_NAME) },
        )
    }

    internal fun migrateIfNeeded(target: Settings, openLegacy: () -> Settings) {
        try {
            val legacy = openLegacy()
            val legacyKeys = legacy.keys
            if (legacyKeys.isEmpty()) {
                return
            }

            for (key in legacyKeys) {
                if (target.hasKey(key)) {
                    continue
                }
                val stringValue = legacy.getStringOrNull(key)
                if (stringValue != null) {
                    target.putString(key, stringValue)
                    continue
                }
                val booleanValue = legacy.getBooleanOrNull(key)
                if (booleanValue != null) {
                    target.putBoolean(key, booleanValue)
                    continue
                }
                val intValue = legacy.getIntOrNull(key)
                if (intValue != null) {
                    target.putInt(key, intValue)
                    continue
                }
                val longValue = legacy.getLongOrNull(key)
                if (longValue != null) {
                    target.putLong(key, longValue)
                    continue
                }
                val floatValue = legacy.getFloatOrNull(key)
                if (floatValue != null) {
                    target.putFloat(key, floatValue)
                    continue
                }
                val doubleValue = legacy.getDoubleOrNull(key)
                if (doubleValue != null) {
                    target.putDouble(key, doubleValue)
                }
            }

            legacy.clear()
        } catch (_: Throwable) {
            // Keep legacy keychain entries untouched on failure so no data is lost
        }
    }

    companion object {
        internal const val LEGACY_PREFERENCES_NAME = "secret_shared_prefs"
    }
}
