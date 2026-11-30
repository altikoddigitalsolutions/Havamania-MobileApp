package com.havamania

/** Stable UI scope; the full error text is not copied into saved-state metadata. */
internal fun profileLoadErrorScope(message: String): String {
    val digest = java.security.MessageDigest.getInstance("SHA-256").digest(message.toByteArray(Charsets.UTF_8))
    return "profileLoadErrorDismissed:" + digest.joinToString("") { (it.toInt() and 255).toString(16).padStart(2, '0') }
}
