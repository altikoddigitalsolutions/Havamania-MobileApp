package com.havamania

import android.os.Bundle
import android.os.Process
import java.io.File
import java.util.UUID
import org.json.JSONObject

private val pickerProcessSession = UUID.randomUUID().toString()

/** Separate shell-only offline fixture: no Firebase, repository, account or image reads. */
class AssistantPickerProcessDeathActivity : AssistantPhotoPickerTestActivity() {
    private var restored = false
    private fun status(saved: Boolean) {
        File(filesDir, "picker-process-qa.json").writeText(JSONObject()
            .put("pid", Process.myPid()).put("restored", restored).put("saved", saved)
            .put("session", owner).put("returns", returns).put("photos", photos.size)
            .put("lastToken", lastToken ?: "").toString())
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        check(packageName == "com.havamania.qa.lifecycle")
        restored = savedInstanceState != null
        owner = pickerProcessSession
        super.onCreate(savedInstanceState)
        status(false)
    }
    override fun onPickerStateChanged() { status(false) }
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        status(true)
    }
}
