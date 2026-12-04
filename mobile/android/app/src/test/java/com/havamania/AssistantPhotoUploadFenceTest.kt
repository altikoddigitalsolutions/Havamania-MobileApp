package com.havamania

import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

class AssistantPhotoUploadFenceTest {
    private val photos = listOf(AssistantPhoto(bytes = byteArrayOf(1)), AssistantPhoto(bytes = byteArrayOf(2)))
    @Test fun cancelledNonCooperativeUploadCannotCommitReceiptOrStartNextPhoto() = runBlocking {
        val entered = CompletableDeferred<Unit>(); val receipt = CompletableDeferred<String>()
        var uploads = 0; var commits = 0
        val task = launch {
            uploadAssistantPhotoBatch(2, emptyList(), photos, upload = {
                uploads++; entered.complete(Unit); withContext(NonCancellable) { receipt.await() }
            }, onUploaded = { _, _ -> commits++ }, checkAccess = {})
        }
        entered.await(); task.cancel(); receipt.complete("late receipt"); task.join()
        assertTrue(task.isCancelled); assertEquals(1, uploads); assertEquals(0, commits)
    }
    @Test fun changedConversationRejectsLateReceiptBeforeMetadataCommit() = runBlocking {
        var token = "old"; var commits = 0; var uploads = 0
        try {
            uploadAssistantPhotoBatch(2, emptyList(), photos, upload = { uploads++; token = "new"; "receipt" },
                onUploaded = { _, _ -> commits++ }, checkAccess = { if (token != "old") throw CancellationException("changed") })
            fail()
        } catch (_: CancellationException) { }
        assertEquals(1, uploads); assertEquals(0, commits)
    }
    @Test fun withdrawalAfterFirstCommitPreventsSecondUpload() = runBlocking {
        var blocked = false; var uploads = 0; var committed = emptyList<String>()
        try {
            uploadAssistantPhotoBatch(2, emptyList(), photos, upload = { uploads++; "first" },
                onUploaded = { _, ids -> committed = ids; blocked = true },
                checkAccess = { if (blocked) throw CancellationException("withdrawn") })
            fail()
        } catch (_: CancellationException) { }
        assertEquals(1, uploads); assertEquals(listOf("first"), committed)
    }
    @Test fun completedReceiptIdsCannotBeReturnedAfterWithdrawal() = runBlocking {
        var uploads = 0
        try {
            uploadAssistantPhotoBatch(1, listOf("existing"), emptyList(), upload = { uploads++; "unused" },
                onUploaded = { _, _ -> fail() }, checkAccess = { throw CancellationException("withdrawn") })
            fail()
        } catch (_: CancellationException) { }
        assertEquals(0, uploads)
    }
}
