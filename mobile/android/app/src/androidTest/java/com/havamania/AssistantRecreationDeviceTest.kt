package com.havamania

import android.content.ContentValues
import android.net.Uri
import android.provider.MediaStore
import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import kotlinx.coroutines.runBlocking
import java.io.ByteArrayOutputStream
import java.util.UUID
import org.junit.Assert.*
import org.junit.After
import org.junit.Rule
import org.junit.Test

/** Actual Activity, screen and production ViewModels. Separate guest demo package is mandatory. */
class AssistantRecreationDeviceTest {
    @get:Rule val compose = createAndroidComposeRule<AssistantRecreationTestActivity>()
    private val createdPhotos = mutableListOf<Uri>()
    @After fun cleanupSyntheticPhotos() {
        val resolver = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext.contentResolver
        createdPhotos.forEach { resolver.delete(it, null, null) }
    }
    private fun attach(model: AiChatViewModel): AssistantPhoto {
        val resolver = compose.activity.contentResolver
        val uri = checkNotNull(resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "Havamania-QA-${UUID.randomUUID()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Havamania-QA")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }))
        createdPhotos += uri
        resolver.openOutputStream(uri)!!.use { it.write(photo().bytes) }
        resolver.update(uri, ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }, null, null)
        compose.runOnIdle { model.addPhotos(listOf(uri)) }
        compose.waitUntil(10000) { !model.preparingPhotos && model.selectedPhotos.size == 1 }
        return model.selectedPhotos.single()
    }
    private fun photo(): AssistantPhoto {
        val bitmap = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888)
        return try {
            val bytes = ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }.toByteArray()
            AssistantPhoto(bytes = bytes)
        } finally { bitmap.recycle() }
    }
    private fun saved(text: String): String {
        val id = UUID.randomUUID().toString()
        runBlocking {
            WeatherDatabase.getDatabase(compose.activity).weatherDao().insertAiHistory(AiHistoryEntity(
                id = id, userId = "legacy", title = "QA fixture", updatedAt = 100,
                messages = listOf(AltikodChatMessage(id = UUID.randomUUID().toString(), text = text))))
        }
        return id
    }
    private fun load(id: String) {
        compose.runOnIdle { compose.activity.route = id }
        compose.waitUntil(10000) { compose.activity.model.currentConversationId == id }
    }
    @Test fun firstOpenAndActualActivityRecreationPreserveDraftPhotoAndConversation() {
        val model = compose.activity.model
        val id = model.currentConversationId
        compose.onNode(hasSetTextAction()).performTextInput("QA unsent question")
        val attachment = attach(model)
        compose.onNodeWithContentDescription("Eklenen fotoğraf 1").assertIsDisplayed()
        compose.activityRule.scenario.recreate()
        compose.runOnIdle {
            assertSame(model, compose.activity.model)
            assertEquals(id, model.currentConversationId)
            assertEquals("QA unsent question", model.draft)
            assertSame(attachment, model.selectedPhotos.single())
        }
        compose.onNode(hasSetTextAction()).assertTextContains("QA unsent question")
        compose.onNodeWithContentDescription("Eklenen fotoğraf 1").assertIsDisplayed()
    }
    @Test fun savedConversationRouteDoesNotReloadOrClearWorkOnRecreation() {
        val id = saved("QA saved message")
        load(id)
        val model = compose.activity.model
        compose.runOnIdle { model.updateDraft("QA reply draft") }
        val attachment = attach(model)
        compose.activityRule.scenario.recreate()
        compose.runOnIdle {
            assertSame(model, compose.activity.model)
            assertEquals(id, compose.activity.route)
            assertEquals(id, model.currentConversationId)
            assertEquals("QA reply draft", model.draft)
            assertSame(attachment, model.selectedPhotos.single())
            assertEquals("QA saved message", model.messages.value.single().text)
        }
        compose.onNode(hasSetTextAction()).assertTextContains("QA reply draft")
        compose.onNodeWithContentDescription("Eklenen fotoğraf 1").assertIsDisplayed()
    }
    @Test fun switchingToDifferentConversationClearsPreviousUnsentDraftAndPhoto() {
        val first = saved("QA first message")
        val second = saved("QA second message")
        load(first)
        compose.runOnIdle {
            compose.activity.model.updateDraft("must not follow the next chat")
        }
        attach(compose.activity.model)
        load(second)
        compose.runOnIdle {
            assertEquals("", compose.activity.model.draft)
            assertTrue(compose.activity.model.selectedPhotos.isEmpty())
            assertEquals("QA second message", compose.activity.model.messages.value.single().text)
        }
        compose.onNodeWithContentDescription("Eklenen fotoğraf 1").assertDoesNotExist()
    }
}
