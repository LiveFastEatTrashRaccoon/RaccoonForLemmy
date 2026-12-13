package com.livefast.eattrash.raccoonforlemmy.core.preferences.provider

import com.russhwolf.settings.Settings

interface PreferencesMigrationHelper {
    fun migrateIfNeeded(target: Settings)
}
