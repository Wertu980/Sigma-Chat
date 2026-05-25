package com.example.crypto

import android.util.Base64
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

object EncryptionManager {
    private const val ALGORITHM = "AES/GCM/NoPadding"
    private const val TAG_LENGTH_BIT = 128
    private const val IV_LENGTH_BYTE = 12

    // Derives a 256-bit AES key from a secret string (like derived Diffie-Hellman secret)
    fun deriveKey(secret: String): SecretKeySpec {
        val bytes = secret.toByteArray(Charsets.UTF_8)
        val keyBytes = ByteArray(32) // 256 bits
        for (i in bytes.indices) {
            keyBytes[i % 32] = (keyBytes[i % 32].toInt() xor bytes[i].toInt()).toByte()
        }
        return SecretKeySpec(keyBytes, "AES")
    }

    // Encrypts text using AES-GCM, returns payload with ciphertext and iv
    fun encrypt(plainText: String, secretKey: SecretKeySpec): EncryptedPayload {
        return try {
            val cipher = Cipher.getInstance(ALGORITHM)
            val iv = ByteArray(IV_LENGTH_BYTE)
            SecureRandom().nextBytes(iv)
            val parameterSpec = GCMParameterSpec(TAG_LENGTH_BIT, iv)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, parameterSpec)
            val cipherBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            
            EncryptedPayload(
                cipherText = Base64.encodeToString(cipherBytes, Base64.NO_WRAP),
                iv = Base64.encodeToString(iv, Base64.NO_WRAP)
            )
        } catch (e: Exception) {
            EncryptedPayload("ERROR_ENCRYPTING", "")
        }
    }

    // Decrypts text using AES-GCM and base64 encoded payload
    fun decrypt(cipherText: String, ivStr: String, secretKey: SecretKeySpec): String {
        if (cipherText == "ERROR_ENCRYPTING" || ivStr.isEmpty()) return cipherText
        return try {
            val cipher = Cipher.getInstance(ALGORITHM)
            val iv = Base64.decode(ivStr, Base64.NO_WRAP)
            val cipherBytes = Base64.decode(cipherText, Base64.NO_WRAP)
            val parameterSpec = GCMParameterSpec(TAG_LENGTH_BIT, iv)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, parameterSpec)
            val plainBytes = cipher.doFinal(cipherBytes)
            String(plainBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            "[Decryption Failed - Key Mismatch]"
        }
    }
}

data class EncryptedPayload(
    val cipherText: String,
    val iv: String
)
