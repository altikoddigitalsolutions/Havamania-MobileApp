package com.havamania

import java.io.IOException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await

internal class HistoryUploadConflict : IOException(
    "Bu sohbet başka bir cihazda değişmiş veya silinmiş olabilir. Yerel kaydın korunuyor; üzerine yazılmadı."
)
internal enum class HistoryUploadDecision { WRITE, ACKNOWLEDGED }

internal fun historyUploadDecision(local: AiHistoryEntity, remote: AiHistoryEntity?): HistoryUploadDecision {
    if (remote == null) {
        if (local.syncedUpdatedAt != null) throw HistoryUploadConflict()
        return HistoryUploadDecision.WRITE
    }
    if (remote.id != local.id || remote.userId != local.userId) throw HistoryUploadConflict()
    if (historyContentEquals(remote, local)) return HistoryUploadDecision.ACKNOWLEDGED
    if (local.syncedUpdatedAt == remote.updatedAt && local.updatedAt > remote.updatedAt)
        return HistoryUploadDecision.WRITE
    throw HistoryUploadConflict()
}

internal fun historyContentEquals(first: AiHistoryEntity?, second: AiHistoryEntity?): Boolean =
    first?.copy(syncedUpdatedAt = null, pendingUpload = false) == second?.copy(syncedUpdatedAt = null, pendingUpload = false)

private fun decodeHistorySnapshot(snapshot: DocumentSnapshot, owner: String, id: String): AiHistoryEntity? {
    if (!snapshot.exists()) return null
    if (snapshot.get("updatedAt") !is Long) throw HistoryUploadConflict()
    val encodedOwner = snapshot.get("userId")
    val encodedId = snapshot.get("id")
    if (encodedOwner != null && encodedOwner != owner || encodedId != null && encodedId != id)
        throw HistoryUploadConflict()
    return try { snapshot.toObject(AiHistoryEntity::class.java)?.copy(id = id, userId = owner)
        ?: throw HistoryUploadConflict() }
    catch (_: RuntimeException) { throw HistoryUploadConflict() }
}
internal suspend fun readHistoryRemote(db: FirebaseFirestore, owner: String, id: String,
    checkOwner: () -> Unit): AiHistoryEntity? {
    checkOwner()
    val snapshot = db.collection("users").document(owner).collection("ai_history").document(id).get(Source.SERVER).await()
    checkOwner()
    return decodeHistorySnapshot(snapshot, owner, id)
}

/** Caller holds HistoryOperationLock and binds checkOwner to the original job/session. */
internal suspend fun uploadHistoryTransaction(db: FirebaseFirestore, item: AiHistoryEntity, checkOwner: () -> Unit, reviewedRemote: AiHistoryEntity? = null) {
    val document = db.collection("users").document(item.userId).collection("ai_history").document(item.id)
    checkOwner()
    try {
        db.runTransaction { transaction ->
            checkOwner()
            val snapshot = transaction.get(document)
            checkOwner()
            val remote = decodeHistorySnapshot(snapshot, item.userId, item.id)
            if (reviewedRemote != null && !historyContentEquals(remote, reviewedRemote)) throw HistoryUploadConflict()
            if (historyUploadDecision(item, remote) == HistoryUploadDecision.WRITE) {
                checkOwner()
                transaction.set(document, item)
            }
        }.await()
    } catch (error: Exception) {
        var cause: Throwable? = error
        repeat(8) {
            if (cause is HistoryUploadConflict) throw cause as HistoryUploadConflict
            cause = cause?.cause
        }
        throw error
    }
    checkOwner()
}

/** One conflicting conversation must not starve unrelated pending records. */
internal suspend fun <T> runHistoryUploadBatch(items: Iterable<T>, upload: suspend (T) -> Unit): HistoryUploadConflict? {
    var conflict: HistoryUploadConflict? = null
    for (item in items) {
        try { upload(item) }
        catch (error: HistoryUploadConflict) { if (conflict == null) conflict = error }
    }
    return conflict
}
