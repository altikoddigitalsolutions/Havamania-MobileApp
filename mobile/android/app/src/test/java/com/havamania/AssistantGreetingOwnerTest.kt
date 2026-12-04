package com.havamania

import org.junit.Assert.*
import org.junit.Test

class AssistantGreetingOwnerTest {
    @Test fun greetingUsesOnlyMatchingCurrentProfile() {
        val profile = UserProfile(uid = "A", name = "  Demo   Gezgin ")
        assertEquals("Demo", assistantGreetingName(profile, "A"))
        assertEquals("", assistantGreetingName(profile, "B"))
    }
    @Test fun guestAndMissingProfilesNeverShowAnotherAccountsName() {
        assertEquals("", assistantGreetingName(UserProfile(uid = "legacy", name = "Old"), "legacy"))
        assertEquals("", assistantGreetingName(UserProfile(uid = "", name = "Old"), ""))
        assertEquals("", assistantGreetingName(null, "A"))
    }
    @Test fun delayedPreviousProfileIsHiddenUntilNewProfileArrives() {
        assertEquals("", assistantGreetingName(UserProfile(uid = "A", name = "Old"), "B"))
        assertEquals("New", assistantGreetingName(UserProfile(uid = "B", name = "New Person"), "B"))
    }
}
