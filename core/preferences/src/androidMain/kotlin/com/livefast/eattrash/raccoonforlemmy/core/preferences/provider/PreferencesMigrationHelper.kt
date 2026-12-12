package com.livefast.eattrash.raccoonforlemmy.core.preferences.provider

import android.content.SharedPreferences
import com.livefast.eattrash.raccoonforlemmy.core.preferences.encryption.EncryptionHelper

interface PreferencesMigrationHelper {
    fun migrateIfNeeded(target: SharedPreferences, encryptionHelper: EncryptionHelper)
}
