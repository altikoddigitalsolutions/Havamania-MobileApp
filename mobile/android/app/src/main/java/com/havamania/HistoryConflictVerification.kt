package com.havamania

internal fun reviewedHistorySelection(local: AiHistoryEntity, remote: AiHistoryEntity, useDevice: Boolean): AiHistoryEntity {
    if (!local.pendingUpload || local.userId != remote.userId || local.id != remote.id) throw HistoryReviewChanged()
    if (!useDevice) return remote.copy(syncedUpdatedAt = remote.updatedAt, pendingUpload = false)
    val previous = maxOf(local.updatedAt, remote.updatedAt)
    if (previous == Long.MAX_VALUE) throw HistoryReviewChanged()
    return local.copy(updatedAt = previous + 1, syncedUpdatedAt = remote.updatedAt, pendingUpload = true)
}

private fun confirmedSelection(current: AiHistoryEntity?, expected: AiHistoryEntity): Boolean =
    current != null && !current.pendingUpload && current.syncedUpdatedAt == expected.updatedAt &&
        historyContentEquals(current, expected)

/** Recover acknowledgement only. Never writes remote content, replays a choice or recreates a row. */
internal suspend fun verifyHistoryResolution(
    review: HistoryConflictReview, choice: HistoryConflictChoice,
    readLocal: suspend () -> AiHistoryEntity?, readRemote: suspend () -> AiHistoryEntity?,
    acknowledge: suspend (AiHistoryEntity) -> Unit, checkOwner: suspend () -> Unit
): Boolean {
    val remote = review.remote ?: return false
    val expected = reviewedHistorySelection(review.local, remote, choice == HistoryConflictChoice.DEVICE)
    checkOwner()
    val current = readLocal()
    checkOwner()
    if (confirmedSelection(current, expected)) return true
    if (choice == HistoryConflictChoice.CLOUD || current != expected) return false
    val server = readRemote()
    checkOwner()
    if (!historyContentEquals(server, expected)) return false
    // Another edit/deletion may have happened while the server response was in flight.
    if (readLocal() != current) return false
    checkOwner()
    acknowledge(expected)
    checkOwner()
    val confirmed = readLocal()
    checkOwner()
    return confirmedSelection(confirmed, expected)
}
