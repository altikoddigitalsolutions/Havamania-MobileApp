package com.havamania

import org.junit.Assert.*
import org.junit.Test

class ProfileLoadErrorScopeTest {
    @Test fun identicalErrorKeepsItsDismissalOnlyForTheSameAccount() {
        val scope = profileLoadErrorScope("Bağlantı hatası")
        val saved = encodeOwnerFlag("A", scope, true)
        assertTrue(restoreOwnerFlag("A", scope, saved))
        assertFalse(restoreOwnerFlag("B", scope, saved))
    }
    @Test fun differentErrorsCannotShareDismissalEvenWhenJavaStringHashesCollide() {
        assertEquals("FB".hashCode(), "Ea".hashCode())
        val first = profileLoadErrorScope("FB")
        val second = profileLoadErrorScope("Ea")
        assertNotEquals(first, second)
        assertFalse(restoreOwnerFlag("A", second, encodeOwnerFlag("A", first, true)))
    }
    @Test fun savedStateDoesNotContainTheFullErrorMessage() {
        val message = "PRIVATE_ERROR_DETAIL Ayrıntılı bağlantı hatası"
        val scope = profileLoadErrorScope(message)
        val saved = encodeOwnerFlag("A", scope, true)
        assertFalse(saved.contains(message))
        assertFalse(saved.contains("PRIVATE_ERROR_DETAIL"))
        assertTrue(scope.substringAfter(':').matches(Regex("[0-9a-f]{64}")))
    }
    @Test fun legacyUnownedDismissalCannotSilenceAnError() {
        assertFalse(restoreOwnerFlag("A", profileLoadErrorScope("Hata"), true))
    }
}
