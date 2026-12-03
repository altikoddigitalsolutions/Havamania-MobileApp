package com.havamania

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import kotlin.coroutines.coroutineContext

internal class HistoryDeletionSessionChanged : CancellationException("History deletion session changed")

/** Caller holds HistoryOperationLock. Both UI and WorkManager use this same durable protocol. */
internal class HistoryDeletionProcessor(
    private val dao: WeatherDao,
    private val currentOwner: () -> String?,
    private val blocked: () -> Boolean = { false },
    private val retryGate: HistoryDeletionRetryGate? = null,
    private val listRemote: suspend (String) -> List<String>,
    private val deletePlatform: suspend (String, String) -> Unit,
    private val deleteFirebase: suspend (String, String) -> Unit
) {
    private suspend fun ensureOwner(owner: String) {
        coroutineContext.ensureActive()
        if (currentOwner() != owner || blocked() || dao.isDeletedAccountHash(accountOwnerHash(owner)))
            throw HistoryDeletionSessionChanged()
    }
    suspend fun drain(owner: String) {
        ensureOwner(owner)
        for (request in dao.getHistoryDeletions(owner)) {
            ensureOwner(owner)
            dao.finishQueuedHistoryDeletion(owner, request.recordId) { finish(owner, request.recordId) }
            if (request.recordId.isEmpty()) break
        }
    }
    suspend fun finish(owner: String, recordId: String) {
        ensureOwner(owner)
        if (owner != "legacy") retryGate?.ensureAllowed(owner)
        if (recordId.isEmpty() && owner != "legacy") {
            val ids = listRemote(owner)
            ensureOwner(owner)
            dao.enqueueHistoryDeletionBatch(owner, ids + dao.getAllAiHistoryIds(owner))
            for (request in dao.getHistoryDeletions(owner).filter { it.recordId.isNotEmpty() }) {
                ensureOwner(owner)
                finish(owner, request.recordId)
            }
            ensureOwner(owner)
            dao.completeHistoryDeletion(owner, recordId)
            return
        }
        deleteHistoryAcrossServices(platformDelete = {
            ensureOwner(owner)
            if (owner != "legacy" && canonicalPhotoId(recordId) != null) {
                if (retryGate == null) deletePlatform(owner, recordId)
                else retryGate.run(owner) { deletePlatform(owner, recordId) }
            }
        }, firebaseDelete = {
            ensureOwner(owner)
            if (owner != "legacy") deleteFirebase(owner, recordId)
        }, localDelete = {
            ensureOwner(owner)
            dao.completeHistoryDeletion(owner, recordId)
        })
    }
}
