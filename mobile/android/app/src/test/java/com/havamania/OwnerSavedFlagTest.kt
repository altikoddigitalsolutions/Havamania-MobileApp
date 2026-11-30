package com.havamania

import org.junit.Assert.*
import org.junit.Test

class OwnerSavedFlagTest {
    @Test fun sameOwnerCannotRestoreAFlagIntoAnotherConversationOrPurpose() {
        val saved = encodeOwnerFlag("A", "saveChat:first", true)
        assertTrue(restoreOwnerFlag("A", "saveChat:first", saved))
        assertFalse(restoreOwnerFlag("A", "saveChat:second", saved))
        assertFalse(restoreOwnerFlag("A", "choosing", saved))
    }
    @Test fun matchingConversationCannotRestoreAnotherOwnersConfirmation() {
        val saved = encodeOwnerFlag("A", "saveChat:first", true)
        assertFalse(restoreOwnerFlag("B", "saveChat:first", saved))
        assertFalse(restoreOwnerFlag("", "saveChat:first", saved))
    }
    @Test fun earlierOwnedChooserFormatRemainsReadable() {
        assertTrue(restoreOwnerFlag("A", "choosing", """{"owner":"A","choosing":true}"""))
        assertFalse(restoreOwnerFlag("B", "choosing", """{"owner":"A","choosing":true}"""))
        assertFalse(restoreOwnerFlag("A", "choosing", true))
    }
    @Test fun malformedOrCrossPurposeStateCannotOpenSaveConfirmation() {
        for (saved in listOf(null, true, "{}", """{"owner":"A","saveChat:first":"true"}""",
            """{"owner":1,"saveChat:first":true}""", """{"owner":"A","saveChat:first":true,"extra":1}""")) {
            assertFalse(restoreOwnerFlag("A", "saveChat:first", saved))
        }
    }
}
