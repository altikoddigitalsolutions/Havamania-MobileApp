package com.havamania

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState

// Preserve the existing owner/choosing saved-state format while sharing ownership validation.
internal fun encodeAssistantTripChooser(owner: String, choosing: Boolean): String =
    encodeOwnerFlag(owner, "choosing", choosing)

internal fun restoreAssistantTripChooser(owner: String, saved: Any?): Boolean =
    restoreOwnerFlag(owner, "choosing", saved)

@Composable
internal fun rememberAssistantTripChooser(owner: String): MutableState<Boolean> =
    rememberOwnerFlag(owner, "choosing")
