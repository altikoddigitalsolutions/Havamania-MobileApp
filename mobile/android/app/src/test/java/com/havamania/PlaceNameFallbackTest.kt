package com.havamania

import java.io.IOException
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

class PlaceNameFallbackTest {
    @Test fun blankDistrictUsesCityWithoutNetworkLookup() = runBlocking {
        var remote = 0
        val name = resolvePlaceNameFallback(
            local = { firstReadablePlaceName("  ", " İzmir ", "İzmir ili", "Merkez") },
            fallback = { remote++; "remote" })
        assertEquals("İzmir", name)
        assertEquals(0, remote)
    }
    @Test fun addressPrioritySkipsEmptyFieldsAndPreservesTurkishNames() {
        assertEquals("Çankaya", firstReadablePlaceName(" Çankaya ", "Ankara", null, "Merkez"))
        assertEquals("Şanlıurfa", firstReadablePlaceName(null, "\t", " Şanlıurfa ", "Merkez"))
        assertEquals("Köy", firstReadablePlaceName(null, "", "\n", " Köy "))
        assertNull(firstReadablePlaceName(null, "", " \t\n"))
    }
    @Test fun whitespaceOnlyAddressFieldsStillUseNetworkFallback() = runBlocking {
        var remote = 0
        assertEquals("Balıkesir", resolvePlaceNameFallback(
            local = { firstReadablePlaceName(" ", null, "\n", "") },
            fallback = { remote++; "Balıkesir" }))
        assertEquals(1, remote)
    }
    @Test fun availableLocalNameAvoidsNetworkFallback() = runBlocking {
        var remote = 0
        assertEquals("Balıkesir", resolvePlaceNameFallback(local = { "Balıkesir" }, fallback = { remote++; "remote" }))
        assertEquals(0, remote)
    }
    @Test fun emptyOrFailedLocalLookupUsesFallback() = runBlocking {
        val sources: List<suspend () -> String?> = listOf({ null }, { "  " }, { throw IOException("local failure") })
        var remote = 0
        for (source in sources) assertEquals("Ankara", resolvePlaceNameFallback(local = source, fallback = { remote++; "Ankara" }))
        assertEquals(3, remote)
    }
    @Test fun stalledLocalCallbackCannotKeepFallbackWaitingForever() = runBlocking {
        val result = withTimeout(2000) {
            resolvePlaceNameFallback(20, local = { awaitCancellation() }, fallback = { "İzmir" })
        }
        assertEquals("İzmir", result)
    }
    @Test fun userCancellationDoesNotStartAnotherNetworkLookup() = runBlocking {
        val entered = CompletableDeferred<Unit>()
        var remote = 0
        val job = launch {
            resolvePlaceNameFallback(60000, local = { entered.complete(Unit); awaitCancellation() }, fallback = { remote++; "remote" })
        }
        entered.await(); job.cancelAndJoin()
        assertTrue(job.isCancelled); assertEquals(0, remote)
    }
    @Test fun fallbackCancellationIsPropagated() = runBlocking {
        val error = runCatching { resolvePlaceNameFallback(local = { null }, fallback = { throw CancellationException("stop") }) }.exceptionOrNull()
        assertTrue(error is CancellationException)
    }
}
