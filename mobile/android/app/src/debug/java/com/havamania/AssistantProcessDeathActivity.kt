package com.havamania

import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.os.Process
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import java.io.File
import java.security.MessageDigest
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

/** Shell-only process-death fixture. Parent enforces the separate demo guest QA package. */
class AssistantProcessDeathActivity : AssistantRecreationTestActivity() {
    private var restored = false
    private var staleRejected = false
    private fun status(saved: Boolean) {
        File(filesDir, "assistant-process-qa.json").writeText(JSONObject()
            .put("pid", Process.myPid()).put("restored", restored).put("saved", saved)
            .put("draftLength", model.draft.length).put("photoCount", model.selectedPhotos.size)
            .put("conversation", model.currentConversationId).put("requestState", model.requestState.value.name)
            .put("token", model.photoSelectionToken()).put("staleRejected", staleRejected).toString())
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        restored = savedInstanceState != null
        val previous = File(filesDir, "assistant-process-qa.json").takeIf { it.exists() }?.readText()
            ?.let { JSONObject(it).optString("token") }
        if (restored && !previous.isNullOrEmpty()) {
            model.addPhotos(listOf(Uri.parse("content://qa.invalid/must-not-be-read")), previous)
            staleRejected = !model.preparingPhotos && model.selectedPhotos.isEmpty() && model.photoError == null
        }
        if (!restored && intent.getBooleanExtra("qa_seed", false)) lifecycleScope.launch {
            model.updateDraft("QA private draft")
            val source = File(cacheDir, "assistant-qa/source.jpg").apply { parentFile!!.mkdirs() }
            val bitmap = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888)
            try { source.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) } }
            finally { bitmap.recycle() }
            try {
                model.addPhotos(listOf(FileProvider.getUriForFile(this@AssistantProcessDeathActivity,
                    "$packageName.assistant.qa.files", source)))
                withTimeout(10000) { while (model.preparingPhotos) delay(25) }
                check(model.selectedPhotos.size == 1)
            } finally { source.delete() }
            status(false)
        } else status(false)
    }
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        status(true)
    }
}
