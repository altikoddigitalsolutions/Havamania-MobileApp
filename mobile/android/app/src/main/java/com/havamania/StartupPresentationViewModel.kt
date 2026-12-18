package com.havamania

import androidx.lifecycle.ViewModel

/** Retained for configuration changes only; a new process performs a normal cold start. */
internal class StartupPresentationViewModel : ViewModel() {
    var completed: Boolean = false
        private set
    val initialScreen: String get() = if (completed) "main" else "splash"
    fun finish() { completed = true }
}
