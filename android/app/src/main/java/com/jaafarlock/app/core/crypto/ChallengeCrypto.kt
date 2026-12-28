package com.jaafarlock.app.core.crypto

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Arrays

/**
 * Generates cryptographically random, unrecoverable SHA-256 salted hashes for Challenge Lock.
 * Raw secret bytes are wiped immediately so even Jaafarlock (or the user) can never recover the PIN.
 */
object ChallengeCrypto {
    private val rng = SecureRandom()

    data class SaltedHash(val saltHex: String, val hashHex: String)

    fun generateUnrecoverableChallenge(): SaltedHash {
        val salt = ByteArray(16)
        val secret = ByteArray(32)
        rng.nextBytes(salt)
        rng.nextBytes(secret)
        val digest = MessageDigest.getInstance("SHA-256").run {
            update(salt)
            update(':'.code.toByte())
            digest(secret)
        }
        // Wipe sensitive bytes from memory right away
        Arrays.fill(secret, 0.toByte())
        return SaltedHash(salt.toHex(), digest.toHex())
    }

    fun hashPin(pin: String, saltHex: String = newSaltHex()): SaltedHash {
        val salt = saltHex.hexToBytes()
        val input = pin.toByteArray(Charsets.UTF_8)
        val digest = MessageDigest.getInstance("SHA-256").run {
            update(salt)
            update(':'.code.toByte())
            digest(input)
        }
        Arrays.fill(input, 0.toByte())
        return SaltedHash(saltHex, digest.toHex())
    }

    fun verify(pin: String, saltHex: String, expectedHashHex: String): Boolean {
        if (saltHex.isEmpty() || expectedHashHex.isEmpty()) return false
        val actual = hashPin(pin, saltHex).hashHex
        return MessageDigest.isEqual(
            actual.toByteArray(Charsets.US_ASCII),
            expectedHashHex.toByteArray(Charsets.US_ASCII)
        )
    }

    private fun newSaltHex(): String {
        val b = ByteArray(16)
        rng.nextBytes(b)
        return b.toHex()
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private fun String.hexToBytes(): ByteArray {
        val len = length
        val out = ByteArray(len / 2)
        var i = 0
        while (i < len) {
            out[i / 2] = ((Character.digit(this[i], 16) shl 4) + Character.digit(this[i + 1], 16)).toByte()
            i += 2
        }
        return out
    }
}
