package com.example.crypto

import java.nio.ByteBuffer
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.experimental.and

object TotpGenerator {
    // Standard Base32 decoding to bytes
    fun decodeBase32(base32: String): ByteArray {
        val uppercaseStr = base32.uppercase().replace(" ", "").replace("-", "")
        val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"
        val out = mutableListOf<Byte>()
        var buffer = 0
        var bitsLeft = 0
        for (char in uppercaseStr) {
            val valIndex = alphabet.indexOf(char)
            if (valIndex < 0) continue
            buffer = (buffer shl 5) or valIndex
            bitsLeft += 5
            if (bitsLeft >= 8) {
                out.add(((buffer shr (bitsLeft - 8)) and 0xFF).toByte())
                bitsLeft -= 8
            }
        }
        return out.toByteArray()
    }

    // Generate 6-digit TOTP code for a secret and time (millis)
    fun generateTOTP(secret: String, timeMillis: Long, stepSeconds: Int = 30): String {
        val keyBytes = try {
            decodeBase32(secret)
        } catch (e: Exception) {
            ByteArray(0)
        }
        if (keyBytes.isEmpty()) return "000000"

        val timeSteps = timeMillis / 1000L / stepSeconds
        val data = ByteBuffer.allocate(8).putLong(timeSteps).array()

        val mac = Mac.getInstance("HmacSHA1")
        val signKey = SecretKeySpec(keyBytes, "HmacSHA1")
        mac.init(signKey)
        val hash = mac.doFinal(data)

        val offset = (hash[hash.size - 1] and 0x0F).toInt()
        val binary = (
            ((hash[offset].toInt() and 0x7F) shl 24) or
            ((hash[offset + 1].toInt() and 0xFF) shl 16) or
            ((hash[offset + 2].toInt() and 0xFF) shl 8) or
            (hash[offset + 3].toInt() and 0xFF)
        )

        val otp = binary % 1000000
        var result = otp.toString()
        while (result.length < 6) {
            result = "0" + result
        }
        return result
    }

    // Helper to generate a random Base32 secret (16 chars)
    fun generateSecret(): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"
        return (1..16).map { chars.random() }.joinToString("")
    }
}
