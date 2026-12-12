package com.livefast.eattrash.raccoonforlemmy.core.preferences.encryption

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlin.io.encoding.Base64

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultEncryptionHelper : EncryptionHelper {
    private val store by lazy {
        KeyStore.getInstance(STORE_NAME).apply { load(null) }
    }

    override fun encrypt(input: String): ByteArray? = runCatching {
        val secretKey = getOrCreateMasterKey() ?: return@runCatching null
        val cipher = Cipher.getInstance(CIPHER_ALGORITHM)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey)

        val data = cipher.doFinal(input.toByteArray(Charsets.UTF_8))
        val iv = cipher.iv

        iv + data
    }.getOrNull()

    override fun decrypt(input: ByteArray): String? = runCatching {
        val secretKey = getOrCreateMasterKey() ?: return@runCatching null
        if (input.size <= IV_SIZE) return@runCatching null

        val iv = input.sliceArray(0 until IV_SIZE)
        val data = input.sliceArray(IV_SIZE until input.size)
        val cipher = Cipher.getInstance(CIPHER_ALGORITHM)
        val spec = GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv)
        cipher.init(Cipher.DECRYPT_MODE, secretKey, spec)

        cipher.doFinal(data).toString(Charsets.UTF_8)
    }.getOrNull()

    override fun encodeToString(input: ByteArray): String = runCatching {
        Base64.encode(input)
    }.getOrDefault("")

    override fun decodeFromString(input: String): ByteArray = runCatching {
        Base64.decode(source = input)
    }.getOrDefault(byteArrayOf())

    private fun getOrCreateMasterKey(): SecretKey? {
        val existing = store.containsAlias(ALIAS_NAME)
        return if (!existing) {
            createMasterKey()
        } else {
            retrieveMasterKey()
        }
    }

    private fun createMasterKey(): SecretKey {
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, STORE_NAME)
        val purposes = KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        val params =
            KeyGenParameterSpec
                .Builder(ALIAS_NAME, purposes)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build()
        generator.init(params)
        return generator.generateKey()
    }

    private fun retrieveMasterKey(): SecretKey? =
        (store.getEntry(ALIAS_NAME, null) as? KeyStore.SecretKeyEntry)?.secretKey

    companion object {
        private const val STORE_NAME = "AndroidKeyStore"
        private const val ALIAS_NAME = "r4l"
        private const val CIPHER_ALGORITHM = "AES/GCM/NoPadding"

        private const val GCM_TAG_LENGTH_BITS = 128
        private const val IV_SIZE = 12
    }
}
