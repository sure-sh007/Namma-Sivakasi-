package com.example.data

import java.security.MessageDigest

object PasswordHasher {
  private const val SALT = "namma_sivakasi_ccs_2026"

  fun hash(plainPassword: String): String {
    val digest = MessageDigest.getInstance("SHA-256")
    val bytes = digest.digest("$SALT:$plainPassword".toByteArray(Charsets.UTF_8))
    return bytes.joinToString("") { "%02x".format(it) }
  }

  fun verify(plainPassword: String, storedHash: String): Boolean =
    hash(plainPassword) == storedHash
}
