package com.zyro.core.common.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

private const val SALT_BYTES = 16
private const val ITERATIONS = 10_000
private const val KEY_LENGTH_BITS = 256
private const val HEX_MASK = 0xFF
private const val HEX_RADIX = 16

/**
 * Salted PBKDF2-HMAC-SHA256 helper for Private Vault PIN storage and verification.
 */
object VaultPinCrypto {

    private val secureRandom = SecureRandom()

    fun generateSaltHex(): String {
        val bytes = ByteArray(SALT_BYTES)
        secureRandom.nextBytes(bytes)
        return bytes.toHex()
    }

    fun hashPin(pin: String, saltHex: String): String {
        val spec = PBEKeySpec(
            pin.toCharArray(),
            saltHex.hexToBytes(),
            ITERATIONS,
            KEY_LENGTH_BITS,
        )
        return try {
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            factory.generateSecret(spec).encoded.toHex()
        } finally {
            spec.clearPassword()
        }
    }

    fun verifyPin(pin: String, expectedHashHex: String, saltHex: String): Boolean {
        if (pin.isBlank() || expectedHashHex.isBlank() || saltHex.isBlank()) return false
        val actual = hashPin(pin, saltHex).toByteArray(Charsets.UTF_8)
        val expected = expectedHashHex.toByteArray(Charsets.UTF_8)
        return MessageDigest.isEqual(actual, expected)
    }

    private fun ByteArray.toHex(): String = joinToString(separator = "") { byte ->
        val hex = (byte.toInt() and HEX_MASK).toString(HEX_RADIX)
        if (hex.length == 1) "0$hex" else hex
    }

    private fun String.hexToBytes(): ByteArray = chunked(2).mapNotNull { pair ->
        pair.toIntOrNull(HEX_RADIX)?.toByte()
    }.toByteArray()
}
