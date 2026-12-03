package com.havamania

import java.io.IOException
import kotlinx.coroutines.ensureActive
import kotlin.coroutines.coroutineContext

/** Authentication only: withdrawing model consent must never prevent deleting one's data. */
internal suspend fun deleteAssistantConversation(
    api: BackendChatbotService, conversation: String,
    authorization: suspend (refresh: Boolean) -> String,
    checkOwner: suspend () -> Unit
) {
    val id = canonicalPhotoId(conversation) ?: throw IOException("Invalid conversation identifier")
    checkOwner()
    var token = authorization(false)
    checkOwner()
    var response = api.deleteConversation(token, AssistantPhotoListRequest(id))
    if (response.code() == 401) {
        response.errorBody()?.close()
        checkOwner()
        token = authorization(true)
        checkOwner()
        response = api.deleteConversation(token, AssistantPhotoListRequest(id))
    }
    response.errorBody()?.close()
    checkOwner()
    if (response.code() == 429 || response.code() == 503 && response.headers()["Retry-After"] != null)
        throw HistoryDeletionRetryAfter(historyDeletionRetrySeconds(response.headers()["Retry-After"]))
    if (response.code() != 200) throw IOException("Conversation deletion not acknowledged")
    val receipt = response.body() ?: throw IOException("Deletion receipt missing")
    if (receipt.deleted_conversations !in 0..1 || receipt.deleted_photos < 0 ||
        receipt.deleted_conversations == 0 && receipt.deleted_photos != 0)
        throw IOException("Invalid deletion receipt")
}

/** Both remote acknowledgements are needed before the durable local intent is completed. */
internal suspend fun deleteHistoryAcrossServices(
    platformDelete: suspend () -> Unit,
    firebaseDelete: suspend () -> Unit,
    localDelete: suspend () -> Unit
) = deleteHistoryWithAcknowledgement(remoteDelete = {
    platformDelete()
    coroutineContext.ensureActive()
    firebaseDelete()
}, localDelete = localDelete)
