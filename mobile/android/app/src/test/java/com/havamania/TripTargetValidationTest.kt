package com.havamania

import org.junit.Assert.*
import org.junit.Test

class TripTargetValidationTest {
    @Test fun malformedTripTargetsAreRejected() {
        listOf("", " ", "\t", "bad\nid", "bad\u0000id", "x".repeat(201)).forEach { assertFalse(validTripId(it)) }
    }
    @Test fun rawUnicodeAndReservedCharactersRemainValidIds() {
        listOf("trip", "İzmir/+?#%2F", "trip +&id", "x".repeat(200)).forEach { assertTrue(validTripId(it)) }
    }
}
