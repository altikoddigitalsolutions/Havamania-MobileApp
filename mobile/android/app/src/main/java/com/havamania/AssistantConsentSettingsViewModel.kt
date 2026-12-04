package com.havamania

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class AssistantConsentSettingsViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    internal val consent = AssistantConsentController(viewModelScope, { auth.currentUser?.uid ?: "legacy" })
    private var privacyJob: Job? = null
    private var privacyOwner: String? = null
    private val listener = FirebaseAuth.AuthStateListener {
        consent.onAuthChanged()
        val owner = auth.currentUser?.uid ?: "legacy"
        if (privacyOwner != owner) {
            privacyJob?.cancel()
            privacyOwner = owner
            if (owner != "legacy") privacyJob = viewModelScope.launch {
                assistantPhotoPrivacyChanges(com.google.firebase.FirebaseApp.getInstance().applicationContext, owner)
                    .collect { consent.onPhotoPrivacy(owner, it) }
            }
        }
    }
    init { auth.addAuthStateListener(listener) }
    override fun onCleared() { auth.removeAuthStateListener(listener); privacyJob?.cancel(); consent.close(); super.onCleared() }
}
