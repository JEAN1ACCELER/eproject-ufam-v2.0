package com.example.domain.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Password derivation using salted PBKDF2WithHmacSHA256 (RN008 / RNF003).
 * Replaces simple SHA-256 with strong key stretching and constant-time comparison.
 */
object PasswordHasher {
  private const val ALGORITHM = "PBKDF2WithHmacSHA256"
  private const val ITERATIONS = 120_000
  private const val KEY_LENGTH_BITS = 256
  private const val SALT_BYTES = 16

  data class DerivedCredential(val saltHex: String, val hashHex: String)

  fun derivePassword(password: String): DerivedCredential {
    val salt = ByteArray(SALT_BYTES)
    SecureRandom().nextBytes(salt)
    val hash = pbkdf2(password.toCharArray(), salt)
    return DerivedCredential(saltHex = salt.toHexString(), hashHex = hash.toHexString())
  }

  fun verifyPassword(password: String, saltHex: String, expectedHashHex: String): Boolean {
    return try {
      val salt = saltHex.hexToBytes()
      val expected = expectedHashHex.hexToBytes()
      val actual = pbkdf2(password.toCharArray(), salt)
      MessageDigest.isEqual(actual, expected)
    } catch (_: Exception) {
      false
    }
  }

  private fun pbkdf2(passwordChars: CharArray, salt: ByteArray): ByteArray {
    val spec = PBEKeySpec(passwordChars, salt, ITERATIONS, KEY_LENGTH_BITS)
    return try {
      val factory = SecretKeyFactory.getInstance(ALGORITHM)
      factory.generateSecret(spec).encoded
    } finally {
      spec.clearPassword()
    }
  }

  private fun ByteArray.toHexString(): String = joinToString("") { "%02x".format(it) }

  private fun String.hexToBytes(): ByteArray {
    require(length % 2 == 0) { "Invalid hex string length" }
    return chunked(2).map { it.toInt(16).toByte() }.toByteArray()
  }
}
