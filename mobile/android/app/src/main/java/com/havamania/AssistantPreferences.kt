package com.havamania

import com.havamania.ui.theme.AssistantTone

internal data class AssistantPreferences(val owner: String, val personalizationEnabled: Boolean,
    val interests: List<String>, val tone: AssistantTone)

internal fun assistantGreetingName(profile: UserProfile?, owner: String): String =
    profile?.takeIf { owner.isNotBlank() && owner != "legacy" && it.uid == owner }
        ?.name?.trim()?.split(Regex("\\s+"))?.firstOrNull().orEmpty()
