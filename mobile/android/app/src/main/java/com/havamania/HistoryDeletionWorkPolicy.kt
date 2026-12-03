package com.havamania

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

internal enum class HistoryDeletionWorkDecision { DONE, RETRY }

internal fun historyDeletionWorkMatches(ownerHash: String?, currentOwner: String?): Boolean =
    !currentOwner.isNullOrBlank() && currentOwner != "legacy" && ownerHash == accountOwnerHash(currentOwner)

internal suspend fun runHistoryDeletionAttempt(
    canRun: suspend () -> Boolean,
    timeoutMillis: Long = 90_000,
    drain: suspend () -> Unit
): HistoryDeletionWorkDecision {
    if (!canRun()) return HistoryDeletionWorkDecision.DONE
    return try {
        withTimeout(timeoutMillis) { drain() }
        HistoryDeletionWorkDecision.DONE
    } catch (_: HistoryDeletionSessionChanged) { HistoryDeletionWorkDecision.DONE }
    catch (_: TimeoutCancellationException) {
        currentCoroutineContext().ensureActive()
        if (canRun()) HistoryDeletionWorkDecision.RETRY else HistoryDeletionWorkDecision.DONE
    } catch (cancelled: CancellationException) { throw cancelled }
    catch (_: Exception) {
        currentCoroutineContext().ensureActive()
        if (canRun()) HistoryDeletionWorkDecision.RETRY else HistoryDeletionWorkDecision.DONE
    }
}
