package com.livefast.eattrash.raccoonforlemmy.core.preferences.provider

import android.content.SharedPreferences
import com.livefast.eattrash.raccoonforlemmy.core.preferences.encryption.EncryptionHelper
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlin.io.encoding.Base64

internal class FakeAesEncryptionHelper(private val failEncrypt: Boolean = false) : EncryptionHelper {
    private val secretKey: SecretKey =
        KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()

    override fun encrypt(input: String): ByteArray? {
        if (failEncrypt) return null
        val cipher = Cipher.getInstance(CIPHER_ALGORITHM)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey)
        val data = cipher.doFinal(input.toByteArray(Charsets.UTF_8))
        return cipher.iv + data
    }

    override fun decrypt(input: ByteArray): String? = runCatching {
        if (input.size <= IV_SIZE) return@runCatching null
        val iv = input.sliceArray(0 until IV_SIZE)
        val data = input.sliceArray(IV_SIZE until input.size)
        val cipher = Cipher.getInstance(CIPHER_ALGORITHM)
        cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
        cipher.doFinal(data).toString(Charsets.UTF_8)
    }.getOrNull()

    override fun encodeToString(input: ByteArray): String = Base64.encode(input)

    override fun decodeFromString(input: String): ByteArray = runCatching {
        Base64.decode(input)
    }.getOrDefault(byteArrayOf())

    companion object {
        private const val CIPHER_ALGORITHM = "AES/GCM/NoPadding"
        private const val GCM_TAG_LENGTH_BITS = 128
        private const val IV_SIZE = 12
    }
}

internal class InMemorySharedPreferences(
    initialValues: Map<String, Any?> = emptyMap(),
    var commitResult: Boolean = true,
) : SharedPreferences {
    private val data = initialValues.toMutableMap()
    private val listeners = mutableSetOf<SharedPreferences.OnSharedPreferenceChangeListener>()

    override fun getAll(): MutableMap<String, *> = data.toMutableMap()

    override fun getString(key: String, defValue: String?): String? =
        if (data.containsKey(key)) data[key] as String? else defValue

    @Suppress("UNCHECKED_CAST")
    override fun getStringSet(key: String, defValues: MutableSet<String>?): MutableSet<String>? =
        if (data.containsKey(key)) (data[key] as Set<String>?)?.toMutableSet() else defValues

    override fun getInt(key: String, defValue: Int): Int = if (data.containsKey(key)) data[key] as Int else defValue

    override fun getLong(key: String, defValue: Long): Long = if (data.containsKey(key)) data[key] as Long else defValue

    override fun getFloat(key: String, defValue: Float): Float =
        if (data.containsKey(key)) data[key] as Float else defValue

    override fun getBoolean(key: String, defValue: Boolean): Boolean =
        if (data.containsKey(key)) data[key] as Boolean else defValue

    override fun contains(key: String): Boolean = data.containsKey(key)

    override fun edit(): SharedPreferences.Editor = InMemoryEditor()

    override fun registerOnSharedPreferenceChangeListener(
        listener: SharedPreferences.OnSharedPreferenceChangeListener,
    ) {
        listeners.add(listener)
    }

    override fun unregisterOnSharedPreferenceChangeListener(
        listener: SharedPreferences.OnSharedPreferenceChangeListener,
    ) {
        listeners.remove(listener)
    }

    private inner class InMemoryEditor : SharedPreferences.Editor {
        private var clearRequested = false
        private val pendingWrites = linkedMapOf<String, Any?>()
        private val pendingRemovals = linkedSetOf<String>()

        override fun putString(key: String, value: String?): SharedPreferences.Editor = apply {
            if (value == null) {
                pendingRemovals.add(key)
                pendingWrites.remove(key)
            } else {
                pendingWrites[key] = value
                pendingRemovals.remove(key)
            }
        }

        override fun putStringSet(key: String, values: MutableSet<String>?): SharedPreferences.Editor = apply {
            if (values == null) {
                pendingRemovals.add(key)
                pendingWrites.remove(key)
            } else {
                pendingWrites[key] = values.toSet()
                pendingRemovals.remove(key)
            }
        }

        override fun putInt(key: String, value: Int): SharedPreferences.Editor = apply {
            pendingWrites[key] = value
            pendingRemovals.remove(key)
        }

        override fun putLong(key: String, value: Long): SharedPreferences.Editor = apply {
            pendingWrites[key] = value
            pendingRemovals.remove(key)
        }

        override fun putFloat(key: String, value: Float): SharedPreferences.Editor = apply {
            pendingWrites[key] = value
            pendingRemovals.remove(key)
        }

        override fun putBoolean(key: String, value: Boolean): SharedPreferences.Editor = apply {
            pendingWrites[key] = value
            pendingRemovals.remove(key)
        }

        override fun remove(key: String): SharedPreferences.Editor = apply {
            pendingRemovals.add(key)
            pendingWrites.remove(key)
        }

        override fun clear(): SharedPreferences.Editor = apply {
            clearRequested = true
        }

        override fun commit(): Boolean {
            if (!commitResult) return false
            applyChanges()
            return true
        }

        override fun apply() {
            applyChanges()
        }

        private fun applyChanges() {
            val changedKeys = linkedSetOf<String>()
            if (clearRequested) {
                changedKeys.addAll(data.keys)
                data.clear()
            }
            for (key in pendingRemovals) {
                if (data.remove(key) != null) {
                    changedKeys.add(key)
                }
            }
            for ((key, value) in pendingWrites) {
                data[key] = value
                changedKeys.add(key)
            }
            val snapshot = listeners.toList()
            for (key in changedKeys) {
                for (listener in snapshot) {
                    listener.onSharedPreferenceChanged(this@InMemorySharedPreferences, key)
                }
            }
        }
    }
}
