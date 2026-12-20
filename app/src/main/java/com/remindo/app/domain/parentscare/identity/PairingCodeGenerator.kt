package com.remindo.app.domain.parentscare.identity

/** Generates a human-readable pairing identifier; it is not an authentication secret. */
fun interface PairingCodeGenerator {
    fun generate(): String
}
