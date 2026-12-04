package com.havamania

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal interface AssistantWithdrawalStore {
    suspend fun pending(owner: String): Boolean
    suspend fun setPending(owner: String, value: Boolean)
    suspend fun healthBlocked(owner: String): Boolean
    suspend fun beginHealthUpdate(owner: String, allow: Boolean): Long
    suspend fun confirmHealthUpdate(owner: String, revision: Long, allow: Boolean): Boolean
    suspend fun confirmAssistantUpdate(owner: String, revision: Long, allow: Boolean): Boolean =
        confirmHealthUpdate(owner, revision, allow)
}

internal class AndroidAssistantWithdrawalStore : AssistantWithdrawalStore {
    companion object { private val healthLock = Any() }
    private fun preferences() = com.google.firebase.FirebaseApp.getInstance().applicationContext
        .getSharedPreferences("assistant_local_privacy", Context.MODE_PRIVATE)
    override suspend fun pending(owner: String) = withContext(Dispatchers.IO) {
        preferences().getBoolean("withdraw_pending_$owner", false)
    }
    override suspend fun setPending(owner: String, value: Boolean) = withContext(Dispatchers.IO) {
        synchronized(healthLock) {
            val prefs = preferences()
            val revision = prefs.getLong("photo_revision_$owner", 0)
            if (value) check(revision < Long.MAX_VALUE)
            check(prefs.edit().apply {
                if (value) {
                    putBoolean("withdraw_pending_$owner", true)
                    putBoolean("photo_blocked_$owner", true)
                    putLong("photo_revision_$owner", revision + 1)
                } else remove("withdraw_pending_$owner")
            }.commit()) { "Privacy intent could not be persisted" }
        }
    }
    internal suspend fun photoBlocked(owner: String) = withContext(Dispatchers.IO) {
        val prefs = preferences()
        prefs.getBoolean("withdraw_pending_$owner", false) || prefs.getBoolean("photo_blocked_$owner", false)
    }
    override suspend fun healthBlocked(owner: String) = withContext(Dispatchers.IO) {
        preferences().getBoolean("health_blocked_$owner", false)
    }
    override suspend fun beginHealthUpdate(owner: String, allow: Boolean): Long = withContext(Dispatchers.IO) {
        synchronized(healthLock) {
            val prefs = preferences()
            val previous = prefs.getLong("health_revision_$owner", 0)
            check(previous < Long.MAX_VALUE)
            val next = previous + 1
            check(prefs.edit().putLong("health_revision_$owner", next).apply {
                if (!allow) putBoolean("health_blocked_$owner", true)
            }.commit()) { "Health privacy intent could not be persisted" }
            next
        }
    }
    override suspend fun confirmHealthUpdate(owner: String, revision: Long, allow: Boolean): Boolean =
        confirmUpdate(owner, revision, allow, restorePhotos = false)
    override suspend fun confirmAssistantUpdate(owner: String, revision: Long, allow: Boolean): Boolean =
        confirmUpdate(owner, revision, allow, restorePhotos = true)
    private suspend fun confirmUpdate(owner: String, revision: Long, allow: Boolean, restorePhotos: Boolean): Boolean = withContext(Dispatchers.IO) {
        synchronized(healthLock) {
            val prefs = preferences()
            if (prefs.getLong("health_revision_$owner", 0) != revision || prefs.getBoolean("withdraw_pending_$owner", false)) false
            else {
                check(prefs.edit().putBoolean("health_blocked_$owner", !allow).apply {
                    if (restorePhotos) remove("photo_blocked_$owner")
                }.commit())
                true
            }
        }
    }
}

internal class WithdrawalTrackingConsentGateway(private val delegate: AssistantConsentGateway,
    private val store: AssistantWithdrawalStore) : AssistantConsentGateway {
    private companion object {
        val withdrawalLocks = Array(32) { Mutex() }
    }

    override suspend fun load(owner: String): AssistantConsentDocument {
        if (store.pending(owner)) throw AssistantWithdrawalPendingException()
        return effective(owner, delegate.load(owner))
    }
    override suspend fun save(owner: String, document: AssistantConsentDocument, health: Boolean): AssistantConsentDocument {
        if (store.pending(owner)) throw AssistantWithdrawalPendingException()
        val revision = store.beginHealthUpdate(owner, health)
        val updated = delegate.save(owner, document, health)
        if (!updated.isValid() || !updated.accepted || updated.health_accepted != health) {
            throw AssistantConsentServiceException(ConsentFailure.INVALID)
        }
        store.confirmAssistantUpdate(owner, revision, health)
        return effective(owner, updated)
    }
    override suspend fun revoke(owner: String) {
        val lock = withdrawalLocks[(owner.hashCode() and Int.MAX_VALUE) % withdrawalLocks.size]
        lock.withLock {
            store.setPending(owner, true)
            store.beginHealthUpdate(owner, false)
            delegate.revoke(owner)
            store.setPending(owner, false)
        }
    }
    private suspend fun effective(owner: String, document: AssistantConsentDocument): AssistantConsentDocument {
        val healthBlocked = store.healthBlocked(owner)
        // Another consent screen may have started withdrawal while the request was in flight.
        if (store.pending(owner)) throw AssistantWithdrawalPendingException()
        return if (healthBlocked) document.copy(health_accepted = false,
            health_sync_required = document.health_accepted,
            health_review_required = document.health_review_required || document.health_accepted) else document
    }
}

/** Known structured health selections obey the same independent consent as health fields. */
internal fun assistantHealthInterest(value: String): Boolean =
    AiIntentParser.normalizeTurkish(value).filter { it.isLetterOrDigit() } in setOf(
        "migren", "migrenhassasiyeti", "uvhassasiyeti", "polen", "polenhassasiyeti", "basinchassasiyeti", "saglikhassasiyeti")

internal fun applyAssistantHealthPrivacy(request: BackendChatbotAskRequest, blocked: Boolean): BackendChatbotAskRequest {
    val allowed = !blocked && request.personalization_enabled && request.health_consent
    return request.copy(health_consent = allowed,
        health_consent_version = request.health_consent_version.takeIf { allowed },
        selected_interests = if (!request.personalization_enabled) null else
            request.selected_interests?.filter { allowed || !assistantHealthInterest(it) },
        context = if (request.personalization_enabled) request.context else request.context?.copy(trips = null))
}

internal fun defaultAssistantConsentGateway(): AssistantConsentGateway =
    WithdrawalTrackingConsentGateway(AssistantConsentRepository(), AndroidAssistantWithdrawalStore())
