package com.havamania

/** Seeded with the active owner: Firebase's initial notification is not an account change. */
internal class AssistantSessionChanges(initialOwner: String, private val onChange: (String) -> Unit) {
    private var owner = initialOwner
    fun update(nextOwner: String) {
        if (owner == nextOwner) return
        owner = nextOwner
        onChange(nextOwner)
    }
}
