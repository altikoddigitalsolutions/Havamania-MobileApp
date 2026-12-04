package com.havamania

import java.util.UUID
import java.io.IOException

internal fun canonicalPhotoId(value: String?): String? = value?.takeIf { it.length == 36 }?.let {
    runCatching { UUID.fromString(it).toString() }.getOrNull()?.takeIf { canonical -> canonical.equals(it, true) }
}

internal enum class HistoryPhotoRecovery { IDLE, LOADING, DONE, FAILED, UNAVAILABLE }
internal enum class PhotoReadProblem { NOT_FOUND, BLOCKED, UNAVAILABLE, RETRY }
internal class AssistantPhotoReadFailure(val problem: PhotoReadProblem, message: String,
    val retryAfter: Long = 0) : IOException(message)

/** Platform photo.message_id is the assistant reply id, never the local user-message UUID. */
internal fun recoverHistoryPhotoIds(messages: List<AltikodChatMessage>, photos: List<AssistantHistoryPhoto>): List<AltikodChatMessage> {
    val replyCounts = messages.filter { !it.isUser }.mapNotNull { canonicalPhotoId(it.platformMessageId) }.groupingBy { it }.eachCount()
    val byReply = photos.groupBy { canonicalPhotoId(it.message_id) }
    val result = messages.toMutableList()
    var userIndex: Int? = null
    messages.forEachIndexed { index, message ->
        if (message.isUser) userIndex = index
        else if (!message.isFallback) {
            val reply = canonicalPhotoId(message.platformMessageId)
            val target = userIndex
            val ids = byReply[reply].orEmpty().mapNotNull { canonicalPhotoId(it.attachment_id) }.distinct()
            if (reply != null && replyCounts[reply] == 1 && target != null && ids.size in 1..4 &&
                result[target].attachmentIds.isEmpty()) {
                result[target] = result[target].copy(attachmentIds = ids,
                    photoCount = maxOf(result[target].photoCount, ids.size))
            }
            userIndex = null
        }
    }
    return result
}

internal data class AssistantPhotoAccess(val key: String,
    val read: suspend (String, String) -> ByteArray,
    val recovery: HistoryPhotoRecovery,
    val recover: () -> Unit,
    val openPermissions: () -> Unit,
    val owner: String? = null,
    val locallyBlocked: Boolean = false)
