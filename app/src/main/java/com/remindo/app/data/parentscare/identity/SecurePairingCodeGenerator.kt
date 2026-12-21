package com.remindo.app.features.parentscare.data.identity

import com.remindo.app.domain.parentscare.identity.PairingCodeGenerator
import java.security.SecureRandom

/**
 * Generates a seven-character uppercase alphanumeric code.
 * Global uniqueness cannot be guaranteed without a shared registry; pairing approval
 * and authenticated transport must provide the actual security boundary.
 */
class SecurePairingCodeGenerator(
    private val random: SecureRandom = SecureRandom()
) : PairingCodeGenerator {
    override fun generate(): String = buildString(CODE_LENGTH) {
        repeat(CODE_LENGTH) {
            append(ALPHABET[random.nextInt(ALPHABET.length)])
        }
    }

    private companion object {
        const val CODE_LENGTH = 7
        const val ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
    }
}
