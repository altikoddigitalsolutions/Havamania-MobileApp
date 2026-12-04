package com.havamania

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/** Only unfinished photos are uploaded. Commit each receipt before starting the next upload. */
internal suspend fun uploadAssistantPhotoBatch(
    expectedCount: Int,
    uploadedIds: List<String>,
    remaining: List<AssistantPhoto>,
    upload: suspend (AssistantPhoto) -> String,
    onUploaded: (AssistantPhoto, List<String>) -> Unit,
    checkAccess: suspend () -> Unit = {}
): List<String> {
    suspend fun validateAccess() {
        currentCoroutineContext().ensureActive()
        checkAccess()
        currentCoroutineContext().ensureActive()
    }
    validateAccess()
    if (expectedCount !in 0..ASSISTANT_MAX_PHOTOS || uploadedIds.size + remaining.size != expectedCount)
        throw TerminalAssistantException("Fotoğraf seçimi artık mevcut değil. Fotoğrafları yeni bir mesaja tekrar ekleyin.")
    var ids = uploadedIds.toList()
    for (photo in remaining) {
        validateAccess()
        val receipt = upload(photo)
        validateAccess()
        ids = ids + receipt
        onUploaded(photo, ids)
    }
    validateAccess()
    return ids
}
