package com.havamania

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.serialization.json.*

internal fun encodeOwnerFlag(owner: String, flag: String, enabled: Boolean): String =
    buildJsonObject { put("owner", owner); put(flag, enabled) }.toString()

internal fun restoreOwnerFlag(owner: String, flag: String, saved: Any?): Boolean {
    if (owner.isBlank() || flag.isBlank() || flag == "owner" || saved !is String) return false
    val value = runCatching { Json.parseToJsonElement(saved) }.getOrNull() as? JsonObject ?: return false
    if (value.keys != setOf("owner", flag)) return false
    val savedOwner = value["owner"] as? JsonPrimitive ?: return false
    val enabled = value[flag] as? JsonPrimitive ?: return false
    if (!savedOwner.isString || savedOwner.content != owner || enabled.isString) return false
    return enabled.booleanOrNull ?: false
}

/** Restore only into the same account and logical UI scope; unowned legacy values reset to false. */
@Composable
internal fun rememberOwnerFlag(owner: String, flag: String): MutableState<Boolean> {
    val saver = remember(owner, flag) {
        Saver<Boolean, Any>(save = { encodeOwnerFlag(owner, flag, it) },
            restore = { restoreOwnerFlag(owner, flag, it) })
    }
    return rememberSaveable(owner, flag, stateSaver = saver) { mutableStateOf(false) }
}
