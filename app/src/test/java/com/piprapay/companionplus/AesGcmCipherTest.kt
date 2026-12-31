package com.piprapay.companionplus

import com.piprapay.companionplus.data.AesGcmCipher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.fail
import org.junit.Test
import javax.crypto.AEADBadTagException
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

/** Roundtrip + tamper detection on a software AES key (same GCM logic as the keystore path). */
class AesGcmCipherTest {

    private val key: SecretKey = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
    private val cipher = AesGcmCipher { key }

    @Test
    fun `roundtrip preserves token`() {
        val token = "aB3xK9pQ2mZ8"
        val blob = cipher.encrypt(token.encodeToByteArray())
        assertEquals(token, cipher.decrypt(blob).decodeToString())
    }

    @Test
    fun `same plaintext encrypts differently (fresh IV)`() {
        val a = cipher.encrypt("same".encodeToByteArray())
        val b = cipher.encrypt("same".encodeToByteArray())
        assertFalse(a.contentEquals(b))
    }

    @Test
    fun `tampered ciphertext is rejected`() {
        val blob = cipher.encrypt("secret".encodeToByteArray())
        blob[blob.size - 1] = (blob[blob.size - 1].toInt() xor 1).toByte()
        try {
            cipher.decrypt(blob)
            fail("Expected AEADBadTagException")
        } catch (_: AEADBadTagException) {
            // expected — GCM integrity check
        }
    }
}
