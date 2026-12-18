package com.havamania

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
internal fun AssistantConsentForegroundCheck(consent: AssistantConsentController) {
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner, consent) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) consent.onForeground()
        }
        // LifecycleRegistry delivers the current state when this observer is attached.
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
}
