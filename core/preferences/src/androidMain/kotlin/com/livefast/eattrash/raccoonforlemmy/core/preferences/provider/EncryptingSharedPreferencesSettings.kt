package com.livefast.eattrash.raccoonforlemmy.core.preferences.provider

import android.annotation.SuppressLint
import android.content.SharedPreferences
import com.livefast.eattrash.raccoonforlemmy.core.preferences.encryption.EncryptionHelper
import com.russhwolf.settings.ObservableSettings
import com.russhwolf.settings.SettingsListener

@SuppressLint("UseKtx")
class EncryptingSharedPreferencesSettings(
    private val preferences: SharedPreferences,
    private val encryptionHelper: EncryptionHelper,
) : ObservableSettings {
    override fun addBooleanListener(
        key: String,
        defaultValue: Boolean,
        callback: (Boolean) -> Unit,
    ): SettingsListener = addListener(key) { callback(getBoolean(key, defaultValue)) }

    override fun addBooleanOrNullListener(key: String, callback: (Boolean?) -> Unit): SettingsListener =
        addListener(key) { callback(getBooleanOrNull(key)) }

    override fun addDoubleListener(key: String, defaultValue: Double, callback: (Double) -> Unit): SettingsListener =
        addListener(key) { callback(getDouble(key, defaultValue)) }

    override fun addDoubleOrNullListener(key: String, callback: (Double?) -> Unit): SettingsListener =
        addListener(key) { callback(getDoubleOrNull(key)) }

    override fun addFloatListener(key: String, defaultValue: Float, callback: (Float) -> Unit): SettingsListener =
        addListener(key) { callback(getFloat(key, defaultValue)) }

    override fun addFloatOrNullListener(key: String, callback: (Float?) -> Unit): SettingsListener =
        addListener(key) { callback(getFloatOrNull(key)) }

    override fun addIntListener(key: String, defaultValue: Int, callback: (Int) -> Unit): SettingsListener =
        addListener(key) { callback(getInt(key, defaultValue)) }

    override fun addIntOrNullListener(key: String, callback: (Int?) -> Unit): SettingsListener =
        addListener(key) { callback(getIntOrNull(key)) }

    override fun addLongListener(key: String, defaultValue: Long, callback: (Long) -> Unit): SettingsListener =
        addListener(key) { callback(getLong(key, defaultValue)) }

    override fun addLongOrNullListener(key: String, callback: (Long?) -> Unit): SettingsListener =
        addListener(key) { callback(getLongOrNull(key)) }

    override fun addStringListener(key: String, defaultValue: String, callback: (String) -> Unit): SettingsListener =
        addListener(key) { callback(getString(key, defaultValue)) }

    override fun addStringOrNullListener(key: String, callback: (String?) -> Unit): SettingsListener =
        addListener(key) { callback(getStringOrNull(key)) }

    override fun clear() {
        preferences.edit().clear().apply()
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        if (!hasKey(key)) {
            return defaultValue
        }
        return runCatching { preferences.getBoolean(key, defaultValue) }.getOrDefault(defaultValue)
    }

    override fun getBooleanOrNull(key: String): Boolean? {
        if (!hasKey(key)) {
            return null
        }
        return runCatching { preferences.getBoolean(key, false) }.getOrNull()
    }

    override fun getDouble(key: String, defaultValue: Double): Double {
        if (!hasKey(key)) {
            return defaultValue
        }
        return runCatching {
            Double.fromBits(preferences.getLong(key, defaultValue.toRawBits()))
        }.getOrDefault(defaultValue)
    }

    override fun getDoubleOrNull(key: String): Double? {
        if (!hasKey(key)) {
            return null
        }
        return runCatching {
            Double.fromBits(preferences.getLong(key, 0.0.toRawBits()))
        }.getOrNull()
    }

    override fun getFloat(key: String, defaultValue: Float): Float {
        if (!hasKey(key)) {
            return defaultValue
        }
        return runCatching { preferences.getFloat(key, defaultValue) }.getOrDefault(defaultValue)
    }

    override fun getFloatOrNull(key: String): Float? {
        if (!hasKey(key)) {
            return null
        }
        return runCatching { preferences.getFloat(key, 0.0f) }.getOrNull()
    }

    override fun getInt(key: String, defaultValue: Int): Int {
        if (!hasKey(key)) {
            return defaultValue
        }
        return runCatching { preferences.getInt(key, defaultValue) }.getOrDefault(defaultValue)
    }

    override fun getIntOrNull(key: String): Int? {
        if (!hasKey(key)) {
            return null
        }
        return runCatching { preferences.getInt(key, 0) }.getOrNull()
    }

    override fun getLong(key: String, defaultValue: Long): Long {
        if (!hasKey(key)) {
            return defaultValue
        }
        return runCatching { preferences.getLong(key, defaultValue) }.getOrDefault(defaultValue)
    }

    override fun getLongOrNull(key: String): Long? {
        if (!hasKey(key)) {
            return null
        }
        return runCatching { preferences.getLong(key, 0) }.getOrNull()
    }

    override fun getString(key: String, defaultValue: String): String {
        if (!hasKey(key)) {
            return defaultValue
        }
        val raw = runCatching { preferences.getString(key, null) }.getOrNull() ?: return defaultValue
        return decrypt(raw) ?: defaultValue
    }

    override fun getStringOrNull(key: String): String? {
        if (!hasKey(key)) {
            return null
        }
        val raw = runCatching { preferences.getString(key, null) }.getOrNull() ?: return null
        return decrypt(raw)
    }

    override fun hasKey(key: String): Boolean = preferences.contains(key)

    override fun putBoolean(key: String, value: Boolean) {
        preferences.edit().putBoolean(key, value).apply()
    }

    override fun putDouble(key: String, value: Double) {
        preferences.edit().putLong(key, value.toRawBits()).apply()
    }

    override fun putFloat(key: String, value: Float) {
        preferences.edit().putFloat(key, value).apply()
    }

    override fun putInt(key: String, value: Int) {
        preferences.edit().putInt(key, value).apply()
    }

    override fun putLong(key: String, value: Long) {
        preferences.edit().putLong(key, value).apply()
    }

    override fun putString(key: String, value: String) {
        preferences.edit().putString(key, encrypt(value)).apply()
    }

    override fun remove(key: String) {
        preferences.edit().remove(key).apply()
    }

    override val keys: Set<String>
        get() = preferences.all.keys

    override val size: Int
        get() = preferences.all.size

    private fun decrypt(value: String): String? = runCatching {
        if (value.isEmpty()) return ""
        val bytes = encryptionHelper.decodeFromString(value)
        if (bytes.isEmpty()) return null
        encryptionHelper.decrypt(bytes)
    }.getOrNull()

    private fun encrypt(value: String): String = runCatching {
        val bytes = encryptionHelper.encrypt(value) ?: byteArrayOf()
        encryptionHelper.encodeToString(bytes)
    }.getOrDefault("")

    /*
     * Inspired from com.russhwolf.settings.SharedPreferencesSettings#addListener
     */
    private fun addListener(key: String, callback: () -> Unit): SettingsListener {
        var prev = preferences.all[key]
        val prefsListener =
            SharedPreferences.OnSharedPreferenceChangeListener { _, updatedKey ->
                if (updatedKey != key) {
                    return@OnSharedPreferenceChangeListener
                }
                val current = preferences.all[key]
                if (prev != current) {
                    callback()
                    prev = current
                }
            }
        preferences.registerOnSharedPreferenceChangeListener(prefsListener)
        return CustomListener(preferences, prefsListener)
    }

    private class CustomListener(
        private val preferences: SharedPreferences,
        private val listener: SharedPreferences.OnSharedPreferenceChangeListener,
    ) : SettingsListener {
        override fun deactivate() {
            preferences.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }
}
