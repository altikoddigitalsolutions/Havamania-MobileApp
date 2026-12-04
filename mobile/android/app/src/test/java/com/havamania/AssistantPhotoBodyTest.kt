package com.havamania

import java.io.IOException
import kotlinx.coroutines.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody
import okio.Buffer
import okio.BufferedSource
import okio.Source
import okio.Timeout
import okio.buffer
import org.junit.Assert.*
import org.junit.Test

class AssistantPhotoBodyTest {
    private class Body(val size: Int = 4, val declared: Long = -1, val mime: String = "image/webp",
        val afterRead: () -> Unit = {}) : ResponseBody() {
        var closed = false; var reads = 0; var emitted = 0
        var broken = false
        private val stream = object : Source {
            override fun timeout() = Timeout.NONE
            override fun close() { closed = true }
            override fun read(sink: Buffer, byteCount: Long): Long {
                reads++
                if (broken) throw IOException("broken")
                if (emitted >= size) { afterRead(); return -1 }
                val n = minOf(4096, size - emitted, byteCount.toInt())
                sink.write(ByteArray(n)); emitted += n; afterRead(); return n.toLong()
            }
        }.buffer()
        override fun contentType() = mime.toMediaType()
        override fun contentLength() = declared
        override fun source(): BufferedSource = stream
    }
    @Test fun acceptedUnknownLengthBodyCloses() = runBlocking {
        val body = Body(20_000)
        assertEquals(20_000, readHistoricalPhotoBody(body, "preview") {}.size)
        assertTrue(body.closed)
    }
    @Test fun ownerChangeDuringReadClosesBeforeReadingMore() = runBlocking {
        var owner = "A"
        val body = Body(20_000, afterRead = { owner = "B" })
        try { readHistoricalPhotoBody(body, "preview") {
            validateAssistantPhotoAccess("A", { owner }, { false }, { IllegalStateException() })
        }; fail() } catch (_: CancellationException) { }
        assertTrue(body.closed); assertEquals(1, body.reads)
    }
    @Test fun withdrawalDuringReadClosesBeforeReadingMore() = runBlocking {
        var pending = false
        val body = Body(20_000, afterRead = { pending = true })
        try { readHistoricalPhotoBody(body, "preview") {
            validateAssistantPhotoAccess("A", { "A" }, { pending },
                { AssistantPhotoReadFailure(PhotoReadProblem.BLOCKED, "blocked") })
        }; fail() } catch (e: AssistantPhotoReadFailure) { assertEquals(PhotoReadProblem.BLOCKED, e.problem) }
        assertTrue(body.closed); assertEquals(1, body.reads)
    }
    @Test fun cancellationDuringReadClosesBody() = runBlocking {
        val job = Job()
        val body = Body(20_000, afterRead = { job.cancel() })
        try { readHistoricalPhotoBody(body, "preview") { job.ensureActive() }; fail() }
        catch (_: CancellationException) { }
        assertTrue(body.closed); assertEquals(1, body.reads)
    }
    @Test fun declaredOversizeAndInvalidMediaNeverRead() = runBlocking {
        for (body in listOf(Body(declared = 2L * 1024 * 1024 + 1), Body(mime = "text/html"), Body(mime = "image/jpeg"))) {
            try { readHistoricalPhotoBody(body, "preview") {}; fail() } catch (_: AssistantPhotoReadFailure) { }
            assertTrue(body.closed); assertEquals(0, body.reads)
        }
    }
    @Test fun streamedOversizeIsBoundedAndClosed() = runBlocking {
        val body = Body(2 * 1024 * 1024 + 8192)
        try { readHistoricalPhotoBody(body, "preview") {}; fail() } catch (_: AssistantPhotoReadFailure) { }
        assertTrue(body.closed); assertTrue(body.emitted <= 2 * 1024 * 1024 + 4096)
    }
    @Test fun emptyAndBrokenBodiesClose() = runBlocking {
        for (body in listOf(Body(0), Body().apply { broken = true })) {
            try { readHistoricalPhotoBody(body, "preview") {}; fail() } catch (_: IOException) { }
            assertTrue(body.closed)
        }
    }
    @Test fun withdrawalAtEndOfStreamStillRejectsBytes() = runBlocking {
        var pending = false
        lateinit var body: Body
        body = Body(afterRead = { if (body.reads == 2) pending = true })
        try { readHistoricalPhotoBody(body, "preview") {
            validateAssistantPhotoAccess("A", { "A" }, { pending },
                { AssistantPhotoReadFailure(PhotoReadProblem.BLOCKED, "blocked") })
        }; fail() } catch (_: AssistantPhotoReadFailure) { }
        assertTrue(body.closed)
    }
}
