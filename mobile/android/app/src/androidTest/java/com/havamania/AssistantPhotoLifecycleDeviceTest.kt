package com.havamania

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.havamania.ui.theme.*
import java.io.ByteArrayOutputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Streaming
import kotlin.concurrent.thread

class AssistantPhotoLifecycleDeviceTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    interface Api { @Streaming @GET("photo") fun read(): Call<ResponseBody> }
    internal class Download : AutoCloseable {
        private val server = ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))
        private val release = CountDownLatch(1)
        private val client = OkHttpClient.Builder().readTimeout(30, TimeUnit.SECONDS).build()
        val call = Retrofit.Builder().baseUrl("http://127.0.0.1:${server.localPort}/")
            .client(client).build().create(Api::class.java).read()
        val reading = AtomicBoolean(false)
        val finished = AtomicBoolean(false)
        val permits = Semaphore(1)
        private val worker = thread(isDaemon = true, name = "photo-device-local") {
            runCatching {
                server.accept().use { socket ->
                    socket.soTimeout = 5000
                    val reader = socket.getInputStream().bufferedReader()
                    while (!reader.readLine().isNullOrEmpty()) { }
                    socket.getOutputStream().apply {
                        write("HTTP/1.1 200 OK\r\nContent-Type: image/webp\r\nContent-Length: 100000\r\nConnection: close\r\n\r\n".toByteArray())
                        write(1); flush()
                    }
                    release.await(30, TimeUnit.SECONDS)
                }
            }
        }
        suspend fun read(): ByteArray = permits.withPermit {
            var checks = 0
            try {
                readCancellableAssistantPhoto(call, "preview") {
                    currentCoroutineContext().ensureActive()
                    if (++checks == 4) reading.set(true)
                }.body() ?: error("missing fixture")
            } finally { finished.set(true) }
        }
        override fun close() {
            call.cancel(); release.countDown(); server.close(); worker.join(2000)
            client.dispatcher.executorService.shutdownNow(); client.connectionPool.evictAll()
        }
    }
    private fun image(): ByteArray {
        val bitmap = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
        return ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it); bitmap.recycle() }.toByteArray()
    }
    private fun show(content: @Composable () -> Unit) {
        compose.setContent {
            val colors = ThemeFactory.createColors(AppTheme.DARK)
            CompositionLocalProvider(LocalHavamaniaColors provides colors,
                LocalHavamaniaTypography provides ThemeFactory.createTypography(colors)) { content() }
        }
    }
    private fun waiting(download: Download) {
        compose.waitUntil(10_000) { download.reading.get() }
        assertFalse(download.finished.get())
    }
    private fun cancelled(download: Download) {
        compose.waitUntil(5_000) { download.finished.get() && download.permits.availablePermits == 1 }
        assertTrue(download.call.isCanceled)
        compose.onAllNodesWithText("Tekrar dene").assertCountEquals(0)
    }
    @Test fun removingPhotoScreenCancelsStalledDownload() {
        Download().use { download ->
            val visible = mutableStateOf(true)
            val id = UUID.randomUUID().toString()
            show { if (visible.value) AssistantHistoricalMessagePhotos(listOf(id), 1,
                AssistantPhotoAccess("A:chat:1", { _, _ -> download.read() }, HistoryPhotoRecovery.DONE, {}, {})) }
            waiting(download)
            compose.runOnIdle { visible.value = false }
            cancelled(download)
        }
    }
    @Test fun changingAccessKeyCancelsOldDownloadAndLoadsNewPhoto() {
        Download().use { download ->
            val key = mutableStateOf("A:chat:1")
            val id = UUID.randomUUID().toString()
            val loaded = AtomicInteger(0)
            val bytes = image()
            show {
                val current = key.value
                AssistantHistoricalMessagePhotos(listOf(id), 1, AssistantPhotoAccess(current,
                    { _, _ -> if (current == "A:chat:1") download.read() else { loaded.incrementAndGet(); bytes } },
                    HistoryPhotoRecovery.DONE, {}, {}))
            }
            waiting(download)
            compose.runOnIdle { key.value = "B:other-chat:2" }
            cancelled(download)
            compose.waitUntil(10_000) { compose.onAllNodesWithContentDescription("Fotoğraf 1, büyüt").fetchSemanticsNodes().isNotEmpty() }
            assertEquals(1, loaded.get())
        }
    }
    @Test fun closingFullPhotoCancelsItsDownloadButKeepsPreview() {
        Download().use { download ->
            val id = UUID.randomUUID().toString()
            val bytes = image()
            show { AssistantHistoricalMessagePhotos(listOf(id), 1, AssistantPhotoAccess("A:chat:1",
                { _, variant -> if (variant == "preview") bytes else download.read() }, HistoryPhotoRecovery.DONE, {}, {})) }
            compose.waitUntil(10_000) { compose.onAllNodesWithContentDescription("Fotoğraf 1, büyüt").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithContentDescription("Fotoğraf 1, büyüt").performClick()
            waiting(download)
            compose.onNodeWithText("Fotoğrafı kapat").performClick()
            cancelled(download)
            compose.onNodeWithContentDescription("Fotoğraf 1, büyüt").assertIsDisplayed()
        }
    }
    @Test fun backgroundStopsDownloadAndForegroundRestartsOnlyUnfinishedRead() {
        Download().use { download ->
            val calls = AtomicInteger(0)
            val id = UUID.randomUUID().toString()
            val bytes = image()
            show { AssistantHistoricalMessagePhotos(listOf(id), 1, AssistantPhotoAccess("A:chat:1",
                { _, _ -> if (calls.incrementAndGet() == 1) download.read() else bytes }, HistoryPhotoRecovery.DONE, {}, {})) }
            waiting(download)
            try {
                compose.activityRule.scenario.moveToState(androidx.lifecycle.Lifecycle.State.CREATED)
                compose.waitUntil(5_000) { download.finished.get() && download.permits.availablePermits == 1 }
                assertTrue(download.call.isCanceled)
                assertEquals(1, calls.get())
            } finally { compose.activityRule.scenario.moveToState(androidx.lifecycle.Lifecycle.State.RESUMED) }
            compose.waitUntil(10_000) { compose.onAllNodesWithContentDescription("Fotoğraf 1, büyüt").fetchSemanticsNodes().isNotEmpty() }
            assertEquals(2, calls.get())
            compose.onAllNodesWithText("Tekrar dene").assertCountEquals(0)
        }
    }
    @Test fun completedPhotoIsNotDownloadedAgainAfterBackgrounding() {
        val calls = AtomicInteger(0)
        val id = UUID.randomUUID().toString()
        val bytes = image()
        show { AssistantHistoricalMessagePhotos(listOf(id), 1, AssistantPhotoAccess("A:chat:1",
            { _, _ -> calls.incrementAndGet(); bytes }, HistoryPhotoRecovery.DONE, {}, {})) }
        compose.waitUntil(10_000) { compose.onAllNodesWithContentDescription("Fotoğraf 1, büyüt").fetchSemanticsNodes().isNotEmpty() }
        try { compose.activityRule.scenario.moveToState(androidx.lifecycle.Lifecycle.State.CREATED) }
        finally { compose.activityRule.scenario.moveToState(androidx.lifecycle.Lifecycle.State.RESUMED) }
        compose.waitForIdle()
        assertEquals(1, calls.get())
        compose.onNodeWithContentDescription("Fotoğraf 1, büyüt").assertIsDisplayed()
    }
    @Test fun backgroundDoesNotAutomaticallyRetryFailureOrTrapCooldown() {
        val calls = AtomicInteger(0)
        val id = UUID.randomUUID().toString()
        val bytes = image()
        show { AssistantHistoricalMessagePhotos(listOf(id), 1, AssistantPhotoAccess("A:chat:1",
            { _, _ -> if (calls.incrementAndGet() == 1) throw AssistantPhotoReadFailure(PhotoReadProblem.RETRY, "Test yoğunluk", 1) else bytes },
            HistoryPhotoRecovery.DONE, {}, {})) }
        compose.waitUntil(5000) { compose.onAllNodesWithText("Tekrar dene").fetchSemanticsNodes().isNotEmpty() }
        try { compose.activityRule.scenario.moveToState(androidx.lifecycle.Lifecycle.State.CREATED) }
        finally { compose.activityRule.scenario.moveToState(androidx.lifecycle.Lifecycle.State.RESUMED) }
        compose.waitUntil(5000) { compose.onAllNodesWithText("Tekrar dene").fetchSemanticsNodes().any {
            !it.config.contains(androidx.compose.ui.semantics.SemanticsProperties.Disabled)
        } }
        assertEquals(1, calls.get())
        compose.onNodeWithText("Tekrar dene").assertIsEnabled().performClick()
        compose.waitUntil(10_000) { compose.onAllNodesWithContentDescription("Fotoğraf 1, büyüt").fetchSemanticsNodes().isNotEmpty() }
        assertEquals(2, calls.get())
    }
}
