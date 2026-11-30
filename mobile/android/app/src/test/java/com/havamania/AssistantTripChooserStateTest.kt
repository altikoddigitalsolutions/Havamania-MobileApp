package com.havamania

import org.junit.Assert.*
import org.junit.Test

class AssistantTripChooserStateTest {
    @Test fun sameOwnerKeepsOpenAndClosedChoices() {
        assertTrue(restoreAssistantTripChooser("A", encodeAssistantTripChooser("A", true)))
        assertFalse(restoreAssistantTripChooser("A", encodeAssistantTripChooser("A", false)))
    }
    @Test fun anotherOrUnknownOwnerCannotInheritAnOpenChooser() {
        val saved = encodeAssistantTripChooser("A", true)
        assertFalse(restoreAssistantTripChooser("B", saved))
        assertFalse(restoreAssistantTripChooser("", saved))
        assertFalse(restoreAssistantTripChooser("", encodeAssistantTripChooser("", true)))
    }
    @Test fun legacyUnownedBooleansStartClosedWithoutCrashing() {
        assertFalse(restoreAssistantTripChooser("A", true))
        assertFalse(restoreAssistantTripChooser("A", false))
    }
    @Test fun malformedMissingOrWrongTypedSavedStateStartsClosed() {
        for (value in listOf(null, 1, emptyList<String>(), "bad json", "{}", "[]",
            """{"owner":"A","choosing":"true"}""", """{"choosing":true}""")) {
            assertFalse("Unexpected saved state: $value", restoreAssistantTripChooser("A", value))
        }
    }
    @Test fun ownerNamesAreComparedExactlyAndEncodedWithoutDelimiterAmbiguity() {
        val owner = "owner|A\"\\"
        val saved = encodeAssistantTripChooser(owner, true)
        assertTrue(restoreAssistantTripChooser(owner, saved))
        assertFalse(restoreAssistantTripChooser("owner|A", saved))
    }
}
