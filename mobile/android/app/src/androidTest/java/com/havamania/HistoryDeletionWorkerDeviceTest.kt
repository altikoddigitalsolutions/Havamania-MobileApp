package com.havamania

import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.*
import java.util.UUID
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Test

class HistoryDeletionWorkerDeviceTest {
    @Test fun workerRequestStoresOnlyOwnerHashAndNetworkBackoffConstraints() {
        val owner = "test-owner-${UUID.randomUUID()}"
        val request = HistoryDeletionWorker.request(owner)
        assertEquals(accountOwnerHash(owner), request.workSpec.input.getString(HistoryDeletionWorker.OWNER_HASH))
        assertFalse(request.workSpec.input.toString().contains(owner))
        assertFalse(HistoryDeletionWorker.workName(owner).contains(owner))
        assertEquals(NetworkType.CONNECTED, request.workSpec.constraints.requiredNetworkType)
        assertEquals(BackoffPolicy.EXPONENTIAL, request.workSpec.backoffPolicy)
        assertEquals(30_000L, request.workSpec.backoffDelayDuration)
    }
    @Test fun realWorkManagerFinishesMismatchedOwnerJobWithoutProcessingAnotherUsersQueue() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val manager = WorkManager.getInstance(context)
        // No network constraint is needed to verify a mismatched-owner veto; it performs no I/O.
        val request = OneTimeWorkRequestBuilder<HistoryDeletionWorker>()
            .setInputData(workDataOf(HistoryDeletionWorker.OWNER_HASH to accountOwnerHash("qa-unrelated-${UUID.randomUUID()}")))
            .build()
        val name = "qa-history-worker-${UUID.randomUUID()}"
        try {
            manager.enqueueUniqueWork(name, ExistingWorkPolicy.KEEP, request).await()
            val final: WorkInfo = withTimeout(30_000) {
                manager.getWorkInfoByIdFlow(request.id).filterNotNull().first { it.state.isFinished }
            }
            assertEquals(WorkInfo.State.SUCCEEDED, final.state)
        } finally { manager.cancelUniqueWork(name).await() }
    }
}
