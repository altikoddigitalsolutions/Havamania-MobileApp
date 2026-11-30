package com.havamania

import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

class AssistantPhotoHistoryTest {
    private val reply = UUID.randomUUID().toString()
    private val photo = UUID.randomUUID().toString()
    private fun metadata(message: String? = reply) = AssistantHistoryPhoto(photo, message, "image/webp", 100, "2026-11-30T10:00:00Z")
    @Test fun replyIdBindsToPrecedingUser() {
        val user = AltikodChatMessage(isUser = true, photoCount = 1)
        val result = recoverHistoryPhotoIds(listOf(user, AltikodChatMessage(platformMessageId = reply)), listOf(metadata()))
        assertEquals(listOf(photo), result[0].attachmentIds)
    }
    @Test fun nullOrUnmatchedReplyNeverGuesses() {
        val messages = listOf(AltikodChatMessage(isUser = true, photoCount = 1), AltikodChatMessage())
        assertTrue(recoverHistoryPhotoIds(messages, listOf(metadata(null)))[0].attachmentIds.isEmpty())
    }
    @Test fun duplicateReplyIsAmbiguous() {
        val messages = listOf(AltikodChatMessage(isUser = true, photoCount = 1), AltikodChatMessage(platformMessageId = reply), AltikodChatMessage(platformMessageId = reply))
        assertTrue(recoverHistoryPhotoIds(messages, listOf(metadata()))[0].attachmentIds.isEmpty())
    }
    @Test fun savedIdsArePreserved() {
        val existing = UUID.randomUUID().toString()
        val messages = listOf(AltikodChatMessage(isUser = true, attachmentIds = listOf(existing)), AltikodChatMessage(platformMessageId = reply))
        assertEquals(listOf(existing), recoverHistoryPhotoIds(messages, listOf(metadata()))[0].attachmentIds)
    }
}
