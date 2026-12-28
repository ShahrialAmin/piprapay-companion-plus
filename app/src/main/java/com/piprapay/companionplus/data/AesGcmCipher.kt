package com.piprapay.companionplus.data

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * AES-256-GCM. Blob layout: [12-byte IV][ciphertext+tag].
 * The cipher provider is taken from the key itself so the same class works
 * with AndroidKeyStore keys (production) and software keys (unit tests).
 */
class AesGcmCipher(private val keyProvider: () -> SecretKey) {

    fun encrypt(plain: ByteArray): ByteArray {
        val key = keyProvider()
        // No explicit provider: JCA routes to the key's own provider (Google keystore sample pattern).
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val ct = cipher.doFinal(plain)
        return cipher.iv + ct
    }

    fun decrypt(blob: ByteArray): ByteArray {
        require(blob.size > GCM_IV_LENGTH) { "Ciphertext too short" }
        val key = keyProvider()
        val iv = blob.copyOfRange(0, GCM_IV_LENGTH)
        val ct = blob.copyOfRange(GCM_IV_LENGTH, blob.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        return cipher.doFinal(ct)
    }

    companion object {
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_IV_LENGTH = 12
        const val GCM_TAG_BITS = 128
    }
}

/** Hardware-backed AES key in AndroidKeystore (official replacement for the deprecated security-crypto). */
object KeystoreKeyProvider {

    private const val ALIAS = "companionplus_master"

    val cipher: AesGcmCipher = AesGcmCipher(::getOrCreateKey)

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getEntry(ALIAS, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generator.generateKey()
    }
}
