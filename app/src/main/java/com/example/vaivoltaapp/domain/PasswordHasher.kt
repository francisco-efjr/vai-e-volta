package com.example.vaivoltaapp.domain

import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** PBKDF2-HMAC-SHA256 com sal aleatório. A senha nunca é guardada em texto. */
object PasswordHasher {
    private const val ITERATIONS = 120_000
    private const val KEY_BITS = 256

    fun newSalt(): String = ByteArray(16).also { SecureRandom().nextBytes(it) }.b64()

    fun hash(password: String, salt: String): String {
        val spec = PBEKeySpec(password.toCharArray(), Base64.getDecoder().decode(salt), ITERATIONS, KEY_BITS)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded.b64()
    }

    fun verify(password: String, salt: String, expectedHash: String): Boolean =
        java.security.MessageDigest.isEqual(hash(password, salt).toByteArray(), expectedHash.toByteArray())

    private fun ByteArray.b64() = Base64.getEncoder().encodeToString(this)
}

object Validators {
    private val EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    fun email(value: String) = EMAIL.matches(value.trim())
    /** Mínimo 8 caracteres, com letra e número. */
    fun password(value: String) = value.length >= 8 && value.any { it.isLetter() } && value.any { it.isDigit() }
    /** Telefone BR: 10 ou 11 dígitos (com DDD). */
    fun phone(value: String) = value.filter { it.isDigit() }.length in 10..11
}
