package com.gridiron.app.data

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

object PinHasher {
    private const val SALT_BYTES = 16
    private const val ALGORITHM = "SHA-256"
    private val random = SecureRandom()

    fun isValidPinFormat(pin: String): Boolean =
        pin.length in 4..8 && pin.all { it.isDigit() }

    fun hash(pin: String): String {
        require(isValidPinFormat(pin)) { "PIN must be 4 to 8 digits" }
        val salt = ByteArray(SALT_BYTES).also { random.nextBytes(it) }
        val digest = digest(salt, pin)
        val encoder = Base64.getEncoder()
        return "${encoder.encodeToString(salt)}:${encoder.encodeToString(digest)}"
    }

    fun verify(pin: String, stored: String?): Boolean {
        if (stored.isNullOrBlank() || !isValidPinFormat(pin)) return false
        val parts = stored.split(':')
        if (parts.size != 2) return false
        return try {
            val decoder = Base64.getDecoder()
            val salt = decoder.decode(parts[0])
            val expected = decoder.decode(parts[1])
            if (salt.size != SALT_BYTES || expected.isEmpty()) return false
            val actual = digest(salt, pin)
            MessageDigest.isEqual(expected, actual)
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    private fun digest(salt: ByteArray, pin: String): ByteArray {
        val md = MessageDigest.getInstance(ALGORITHM)
        md.update(salt)
        md.update(pin.toByteArray(Charsets.UTF_8))
        return md.digest()
    }
}
