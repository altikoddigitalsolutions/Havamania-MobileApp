package com.havamania

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeoutOrNull

/** Keep provider priority while skipping empty address fields. */
internal fun firstReadablePlaceName(vararg candidates: String?): String? =
    candidates.firstNotNullOfOrNull { it?.trim()?.takeIf(String::isNotEmpty) }

/** A stalled local geocoder must not prevent the existing network fallback. */
internal suspend fun resolvePlaceNameFallback(localTimeoutMillis: Long = 5000,
    local: suspend () -> String?, fallback: suspend () -> String?): String? {
    val name = try {
        withTimeoutOrNull(localTimeoutMillis) { local() }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        currentCoroutineContext().ensureActive()
        null
    }
    currentCoroutineContext().ensureActive()
    return firstReadablePlaceName(name) ?: fallback()
}
